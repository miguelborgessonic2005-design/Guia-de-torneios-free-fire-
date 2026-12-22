package com.example.ai

import android.graphics.Bitmap
import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "TournamentAiVerifier"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

enum class AiVerdict(val label: String) {
    TRUSTED("CONFIÁVEL"),
    SUSPICIOUS("SUSPEITO"),
    SCAM_PROVEN("GOLPE COMPROVADO"),
    PENDING("EM ANÁLISE");

    companion object {
        fun fromRaw(raw: String): AiVerdict =
            entries.firstOrNull { it.name == raw.uppercase() } ?: SUSPICIOUS
    }
}

data class AiVerificationResult(
    val verdict: AiVerdict,
    val riskScore: Int,
    val summary: String,
    val positiveSignals: List<String>,
    val scamSignals: List<String>,
    val recommendation: String
)

class TournamentAiVerifier {

    private val verificationSchema = Schema.obj(
        properties = mapOf(
            "verdict" to Schema.enumeration(
                values = listOf("TRUSTED", "SUSPICIOUS", "SCAM_PROVEN"),
                description = "Classificação final do campeonato ou denúncia."
            ),
            "riskScore" to Schema.integer(
                description = "Pontuação de risco de golpe de 0 (totalmente seguro) a 100 (golpe comprovado)."
            ),
            "summary" to Schema.string(
                description = "Resumo objetivo em português (1 a 2 frases, máximo 320 caracteres)."
            ),
            "positiveSignals" to Schema.array(
                items = Schema.string(),
                description = "Lista curta de sinais positivos encontrados."
            ),
            "scamSignals" to Schema.array(
                items = Schema.string(),
                description = "Lista curta de sinais de golpe encontrados."
            ),
            "recommendation" to Schema.string(
                description = "Orientação prática curta em português para a comunidade ou organizador."
            )
        )
    )

    private val verifierSystemInstruction = content {
        text(
            """
            Você é o sistema oficial de verificação antifraude do app GUIA FF CAMPEONATOS (Free Fire).
            Sua missão é proteger a comunidade contra golpes e responder SEMPRE em português do Brasil no formato JSON exigido.

            AVALIE ESTES 5 SINAIS POSITIVOS (CONFIÁVEL):
            1. Prints ou provas de resultados antigos e pagamentos reais de edições anteriores.
            2. Comentários/depoimentos de jogadores confirmando que receberam o prêmio.
            3. Organizador com histórico de vários torneios anteriores.
            4. Valor do prêmio realista e compatível com o formato/inscrição.
            5. Nunca pede senha da conta Free Fire nem dados pessoais sensíveis (CPF, login social).

            AVALIE ESTES 5 SINAIS DE GOLPE:
            1. Promete prêmio gigante/irreal sem nenhum histórico comprovado.
            2. Pede a senha da conta do Free Fire, código SMS ou login de Facebook/Google/VK.
            3. Pede pagamento antecipado muito caro/abusivo para participar.
            4. Organizador totalmente novo sem nenhum torneio anterior verificável.
            5. Relato ou prova de que sumiu após torneio anterior sem pagar os vencedores.

            CRITÉRIOS DE VEREDITO:
            - TRUSTED (riskScore 0 a 34): Sem sinais graves de golpe, prêmio realista, link seguro e transparência.
            - SUSPICIOUS (riskScore 35 a 74): Sinais incompletos ou alerta moderado (ex: organizador novo ou prêmio alto sem provas).
            - SCAM_PROVEN (riskScore 75 a 100): Evidência clara de golpe (ex: pede senha/login da conta, golpe comprovado sem pagamento, taxa abusiva + prêmio gigante falso, ou print evidente de fraude/phishing).
            Se houver imagem anexada (print), inspecione visualmente pedidos de senha, valores falsos, comprovantes PIX, conversas de cobrança ou bloqueios.
            """.trimIndent()
        )
    }

    private fun buildConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = verificationSchema
        maxOutputTokens = 4096
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val primaryModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = buildConfig(ThinkingLevel.LOW),
            systemInstruction = verifierSystemInstruction
        )
    }

    private val fallbackModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = buildConfig(ThinkingLevel.MINIMAL),
            systemInstruction = verifierSystemInstruction
        )
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    suspend fun analyzeTournamentSubmission(
        guildName: String,
        title: String,
        prizeLabel: String,
        prizeValueReais: Long,
        entryFeeLabel: String,
        registrationUrl: String,
        description: String,
        platform: String,
        proofBitmap: Bitmap? = null
    ): AiVerificationResult {
        val promptText = buildString {
            appendLine("Analise este cadastro de campeonato/derby da comunidade Free Fire:")
            appendLine("- Guilda/Organizador: $guildName")
            appendLine("- Nome do torneio: $title")
            appendLine("- Prêmio anunciado: $prizeLabel (valor numérico aproximado: R$ $prizeValueReais)")
            appendLine("- Inscrição: $entryFeeLabel")
            appendLine("- Plataforma: $platform")
            appendLine("- Link de inscrição: $registrationUrl")
            appendLine("- Descrição e regras: ${description.ifBlank { "(sem descrição informada)" }}")
            if (proofBitmap != null) {
                appendLine("- Print/prova anexado pelo organizador para análise visual.")
            } else {
                appendLine("- Nenhum print de pagamento anterior anexado.")
            }
        }
        return executeStructuredVerification(promptText, proofBitmap)
    }

    suspend fun analyzeScamReport(
        tournamentName: String,
        organizerName: String,
        suspiciousUrl: String,
        reason: String,
        proofBitmap: Bitmap? = null
    ): AiVerificationResult {
        val promptText = buildString {
            appendLine("Analise esta DENÚNCIA DE GOLPE enviada por um jogador de Free Fire:")
            appendLine("- Torneio denunciado: $tournamentName")
            appendLine("- Organizador/Guilda: ${organizerName.ifBlank { "Não informado" }}")
            appendLine("- Link/Contato suspeito: $suspiciousUrl")
            appendLine("- Relato e provas do jogador: $reason")
            if (proofBitmap != null) {
                appendLine("- O jogador anexou um PRINT/IMAGEM como prova. Examine a imagem cuidadosamente.")
            } else {
                appendLine("- Sem imagem anexada (avalie com base no relato e link).")
            }
            appendLine("Classifique como SCAM_PROVEN (riskScore >= 75) somente se houver fortes evidências de golpe comprovado.")
        }
        return executeStructuredVerification(promptText, proofBitmap)
    }

    private suspend fun executeStructuredVerification(
        promptText: String,
        proofBitmap: Bitmap?
    ): AiVerificationResult {
        val multimodalContent = content {
            if (proofBitmap != null) {
                image(proofBitmap)
            }
            text(promptText)
        }

        val jsonString = runWithFallback { model ->
            val buffer = StringBuilder()
            model.generateContentStream(multimodalContent).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                }
            }
            buffer.toString()
        }

        if (jsonString.isBlank()) {
            throw IllegalStateException("A IA retornou uma resposta vazia.")
        }

        val json = JSONObject(jsonString)
        val verdict = AiVerdict.fromRaw(json.optString("verdict", "SUSPICIOUS"))
        val riskScore = json.optInt("riskScore", 50).coerceIn(0, 100)
        val summary = json.optString("summary", "Análise concluída pela IA.").take(380)
        val recommendation = json.optString("recommendation", "Confira provas anteriores antes de jogar.")

        val positiveArray = json.optJSONArray("positiveSignals")
        val positiveSignals = if (positiveArray != null) {
            (0 until positiveArray.length()).map { positiveArray.getString(it) }.filter { it.isNotBlank() }
        } else emptyList()

        val scamArray = json.optJSONArray("scamSignals")
        val scamSignals = if (scamArray != null) {
            (0 until scamArray.length()).map { scamArray.getString(it) }.filter { it.isNotBlank() }
        } else emptyList()

        return AiVerificationResult(
            verdict = verdict,
            riskScore = riskScore,
            summary = summary,
            positiveSignals = positiveSignals,
            scamSignals = scamSignals,
            recommendation = recommendation
        )
    }
}
