package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.GppBad
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.ai.AiVerdict
import com.example.ai.AiVerificationResult
import com.example.data.OrganizerBan
import com.example.ui.AiCheckUiState
import com.example.ui.theme.AlertCrimson
import com.example.ui.theme.AlertCrimsonContainer
import com.example.ui.theme.ArenaBorder
import com.example.ui.theme.ArenaSurface
import com.example.ui.theme.ArenaSurfaceHigh
import com.example.ui.theme.GoldPrize
import com.example.ui.theme.GoldPrizeContainer
import com.example.ui.theme.InfoCyan
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VerifiedEmerald
import com.example.ui.theme.VerifiedEmeraldContainer

@Composable
fun AiCheckStatusCard(
    state: AiCheckUiState,
    modifier: Modifier = Modifier
) {
    when (state) {
        is AiCheckUiState.Idle -> Unit
        is AiCheckUiState.Analyzing -> {
            Surface(
                color = ArenaSurfaceHigh,
                border = BorderStroke(1.dp, InfoCyan.copy(alpha = 0.55f)),
                shape = RoundedCornerShape(14.dp),
                modifier = modifier.fillMaxWidth().testTag("ai_analyzing_card")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(14.dp)
                ) {
                    CircularProgressIndicator(
                        color = InfoCyan,
                        strokeWidth = 2.5.dp,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "VERIFICAÇÃO COM IA ATIVA",
                            style = MaterialTheme.typography.labelLarge,
                            color = InfoCyan
                        )
                        Text(
                            text = state.message,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
            }
        }
        is AiCheckUiState.Error -> {
            Surface(
                color = AlertCrimsonContainer.copy(alpha = 0.7f),
                border = BorderStroke(1.dp, AlertCrimson.copy(alpha = 0.6f)),
                shape = RoundedCornerShape(14.dp),
                modifier = modifier.fillMaxWidth().testTag("ai_error_card")
            ) {
                Row(
                    verticalAlignment = Alignment.Top,
                    modifier = Modifier.padding(14.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Warning,
                        contentDescription = null,
                        tint = AlertCrimson,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Erro na verificação da IA",
                            style = MaterialTheme.typography.titleSmall,
                            color = AlertCrimson
                        )
                        Text(
                            text = state.message,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextPrimary.copy(alpha = 0.9f)
                        )
                    }
                }
            }
        }
        is AiCheckUiState.Result -> {
            AiVerdictCard(
                result = state.result,
                bannedTriggered = state.bannedTriggered,
                modifier = modifier
            )
        }
    }
}

@Composable
fun AiVerdictCard(
    result: AiVerificationResult,
    bannedTriggered: Boolean,
    modifier: Modifier = Modifier
) {
    val accentColor = when (result.verdict) {
        AiVerdict.TRUSTED -> VerifiedEmerald
        AiVerdict.SUSPICIOUS -> GoldPrize
        AiVerdict.SCAM_PROVEN -> AlertCrimson
        AiVerdict.PENDING -> InfoCyan
    }
    val containerColor = when (result.verdict) {
        AiVerdict.TRUSTED -> VerifiedEmeraldContainer.copy(alpha = 0.75f)
        AiVerdict.SUSPICIOUS -> GoldPrizeContainer.copy(alpha = 0.75f)
        AiVerdict.SCAM_PROVEN -> AlertCrimsonContainer.copy(alpha = 0.85f)
        AiVerdict.PENDING -> ArenaSurfaceHigh
    }
    val icon = when (result.verdict) {
        AiVerdict.TRUSTED -> Icons.Rounded.CheckCircle
        AiVerdict.SUSPICIOUS -> Icons.Rounded.Warning
        AiVerdict.SCAM_PROVEN -> Icons.Rounded.GppBad
        AiVerdict.PENDING -> Icons.Rounded.AutoAwesome
    }

    Surface(
        color = containerColor,
        border = BorderStroke(1.5.dp, accentColor.copy(alpha = 0.65f)),
        shape = RoundedCornerShape(16.dp),
        modifier = modifier.fillMaxWidth().testTag("ai_verdict_card")
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "IA: ${result.verdict.label}",
                        style = MaterialTheme.typography.titleSmall,
                        color = accentColor
                    )
                }
                Surface(
                    color = ArenaSurface.copy(alpha = 0.8f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "RISCO ${result.riskScore}%",
                        style = MaterialTheme.typography.labelSmall,
                        color = accentColor,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            LinearProgressIndicator(
                progress = { (result.riskScore / 100f).coerceIn(0f, 1f) },
                color = accentColor,
                trackColor = ArenaSurface,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp))
            )

            Text(
                text = result.summary,
                style = MaterialTheme.typography.bodyMedium,
                color = TextPrimary
            )

            if (result.positiveSignals.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        text = "Sinais positivos:",
                        style = MaterialTheme.typography.labelSmall,
                        color = VerifiedEmerald
                    )
                    result.positiveSignals.forEach { sig ->
                        Row(verticalAlignment = Alignment.Top) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = VerifiedEmerald,
                                modifier = Modifier.padding(top = 2.dp).size(14.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(sig, style = MaterialTheme.typography.bodySmall, color = TextPrimary.copy(alpha = 0.9f))
                        }
                    }
                }
            }

            if (result.scamSignals.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        text = "Sinais de golpe:",
                        style = MaterialTheme.typography.labelSmall,
                        color = AlertCrimson
                    )
                    result.scamSignals.forEach { sig ->
                        Row(verticalAlignment = Alignment.Top) {
                            Icon(
                                imageVector = Icons.Rounded.Cancel,
                                contentDescription = null,
                                tint = AlertCrimson,
                                modifier = Modifier.padding(top = 2.dp).size(14.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(sig, style = MaterialTheme.typography.bodySmall, color = TextPrimary.copy(alpha = 0.9f))
                        }
                    }
                }
            }

            if (result.recommendation.isNotBlank()) {
                Surface(
                    color = ArenaSurface.copy(alpha = 0.65f),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Orientação: ${result.recommendation}",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }

            if (bannedTriggered) {
                Surface(
                    color = AlertCrimson,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "⛔ Ação aplicada: torneio removido e alerta registrado nos Avisos de Golpes.",
                        style = MaterialTheme.typography.labelMedium,
                        color = TextPrimary,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun PermanentBanBanner(
    ban: OrganizerBan,
    onReadDetails: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onReadDetails,
        color = AlertCrimsonContainer,
        border = BorderStroke(1.5.dp, AlertCrimson),
        shape = RoundedCornerShape(16.dp),
        modifier = modifier.fillMaxWidth().testTag("permanent_ban_banner")
    ) {
        Row(
            verticalAlignment = Alignment.Top,
            modifier = Modifier.padding(14.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Block,
                contentDescription = null,
                tint = AlertCrimson,
                modifier = Modifier.padding(top = 2.dp).size(24.dp)
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "⛔ AVISO IMPORTANTE — CONTA BANIDA DE CRIAR TORNEIOS",
                    style = MaterialTheme.typography.titleSmall,
                    color = AlertCrimson
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Você está banido permanentemente de criar e cadastrar campeonatos, mas ainda pode navegar e se inscrever normalmente como jogador.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextPrimary.copy(alpha = 0.92f)
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Toque para ler o aviso completo.",
                    style = MaterialTheme.typography.labelSmall,
                    color = GoldPrize
                )
            }
        }
    }
}

@Composable
fun PermanentBanNoticeDialog(
    ban: OrganizerBan,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ArenaSurface,
        titleContentColor = AlertCrimson,
        textContentColor = TextPrimary,
        icon = {
            Icon(
                imageVector = Icons.Rounded.GppBad,
                contentDescription = null,
                tint = AlertCrimson,
                modifier = Modifier.size(36.dp)
            )
        },
        title = {
            Text(
                text = "⛔ AVISO IMPORTANTE!",
                style = MaterialTheme.typography.headlineMedium,
                color = AlertCrimson
            )
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.verticalScroll(rememberScrollState())
            ) {
                Text(
                    text = "Você não cumpriu com a sua responsabilidade ao criar o campeonato!",
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary
                )
                Text(
                    text = "Foi detectado e comprovado que você enganou o público, criando um torneio que virou golpe, não pagando os prêmios para os jogadores! Foi dada a sua chance de organizar um campeonato para a comunidade, mas infelizmente não foi honesto e não foi justo com os outros!",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
                Surface(
                    color = AlertCrimsonContainer,
                    border = BorderStroke(1.dp, AlertCrimson.copy(alpha = 0.6f)),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "🚫 VOCÊ ESTÁ BANIDO PERMANENTEMENTE DA FUNÇÃO DE CRIAR E CADASTRAR CAMPEONATOS AQUI NO APP!",
                        style = MaterialTheme.typography.labelMedium,
                        color = AlertCrimson,
                        modifier = Modifier.padding(10.dp)
                    )
                }
                Surface(
                    color = VerifiedEmeraldContainer,
                    border = BorderStroke(1.dp, VerifiedEmerald.copy(alpha = 0.5f)),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.Top,
                        modifier = Modifier.padding(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Shield,
                            contentDescription = null,
                            tint = VerifiedEmerald,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "✅ PORÉM, VOCÊ AINDA PODE USAR O APP NORMALMENTE COMO JOGADOR! Você pode visualizar os campeonatos confiáveis e se inscrever nos torneios criados por outras pessoas.",
                            style = MaterialTheme.typography.bodySmall,
                            color = VerifiedEmerald
                        )
                    }
                }
                if (ban.bannedTournamentTitle.isNotBlank()) {
                    Surface(
                        color = ArenaSurfaceHigh,
                        border = BorderStroke(1.dp, ArenaBorder),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text(
                                text = "Registro: ${ban.bannedTournamentTitle} (Risco IA: ${ban.aiRiskScore}%)",
                                style = MaterialTheme.typography.labelSmall,
                                color = GoldPrize
                            )
                            Text(
                                text = ban.reason,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = VerifiedEmerald),
                modifier = Modifier.testTag("dismiss_ban_dialog_button")
            ) {
                Text(
                    text = "Continuar como jogador",
                    color = com.example.ui.theme.ObsidianBg,
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    )
}
