package com.example.ui.screens

import android.graphics.Bitmap
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ReportProblem
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ScamReport
import com.example.data.UiState
import com.example.ui.AiCheckUiState
import com.example.ui.BitmapUtils
import com.example.ui.components.AiCheckStatusCard
import com.example.ui.theme.AlertCrimson
import com.example.ui.theme.AlertCrimsonContainer
import com.example.ui.theme.ArenaBorder
import com.example.ui.theme.ArenaSurface
import com.example.ui.theme.ArenaSurfaceHigh
import com.example.ui.theme.GoldPrize
import com.example.ui.theme.InfoCyan
import com.example.ui.theme.InfoCyanContainer
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VerifiedEmerald
import kotlinx.coroutines.launch

@Composable
fun ReportScamScreen(
    reportsState: UiState<List<ScamReport>>,
    aiState: AiCheckUiState,
    isSubmitting: Boolean,
    onAnalyzeAndSubmit: (
        tournamentName: String,
        organizerName: String,
        suspiciousUrl: String,
        reason: String,
        proofBitmap: Bitmap?,
        onSuccess: () -> Unit
    ) -> Unit,
    onResetAiState: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var tournamentName by remember { mutableStateOf("") }
    var organizerName by remember { mutableStateOf("") }
    var suspiciousUrl by remember { mutableStateOf("") }
    var reason by remember { mutableStateOf("") }
    var proofBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var validationError by remember { mutableStateOf<String?>(null) }

    // Zero-permission Android Photo Picker
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                val decoded = BitmapUtils.decodeScaledBitmap(context, uri)
                proofBitmap = decoded
            }
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier.fillMaxSize()
    ) {
        item(key = "header") {
            Surface(
                color = AlertCrimsonContainer.copy(alpha = 0.7f),
                border = BorderStroke(1.dp, AlertCrimson.copy(alpha = 0.55f)),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.ReportProblem,
                            contentDescription = null,
                            tint = AlertCrimson,
                            modifier = Modifier.size(26.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = "DENUNCIAR GOLPE",
                            style = MaterialTheme.typography.headlineLarge,
                            color = AlertCrimson
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Envie o relato, o link e até um print da conversa/comprovante. Nossa Inteligência Artificial analisa na hora para proteger toda a comunidade.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextPrimary.copy(alpha = 0.92f)
                    )
                }
            }
        }

        // AI Result / Progress Card
        if (aiState !is AiCheckUiState.Idle) {
            item(key = "ai_status") {
                AiCheckStatusCard(state = aiState)
            }
        }

        // Form Card
        item(key = "report_form") {
            Surface(
                color = ArenaSurface,
                border = BorderStroke(1.dp, ArenaBorder),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.padding(16.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.AutoAwesome, null, tint = InfoCyan, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "ENVIE PROVAS PARA ANÁLISE DA IA",
                            style = MaterialTheme.typography.labelLarge,
                            color = InfoCyan
                        )
                    }

                    OutlinedTextField(
                        value = tournamentName,
                        onValueChange = { tournamentName = it; validationError = null; onResetAiState() },
                        label = { Text("Nome do campeonato suspeito") },
                        placeholder = { Text("Ex: Mega Copa 50K PIX") },
                        singleLine = true,
                        colors = reportFieldColors(),
                        modifier = Modifier.fillMaxWidth().testTag("report_name_input")
                    )

                    OutlinedTextField(
                        value = organizerName,
                        onValueChange = { organizerName = it; validationError = null },
                        label = { Text("Organizador / Guilda / @canal") },
                        placeholder = { Text("Ex: @TorneiosFake") },
                        singleLine = true,
                        colors = reportFieldColors(),
                        modifier = Modifier.fillMaxWidth().testTag("report_org_input")
                    )

                    OutlinedTextField(
                        value = suspiciousUrl,
                        onValueChange = { suspiciousUrl = it; validationError = null },
                        label = { Text("Link ou contato suspeito") },
                        placeholder = { Text("https://... ou WhatsApp/Discord") },
                        singleLine = true,
                        colors = reportFieldColors(),
                        modifier = Modifier.fillMaxWidth().testTag("report_url_input")
                    )

                    OutlinedTextField(
                        value = reason,
                        onValueChange = { if (it.length <= 500) reason = it; validationError = null },
                        label = { Text("Relato e provas do golpe") },
                        placeholder = { Text("Conte o que aconteceu: pediu senha, cobrou taxa cara, não pagou...") },
                        minLines = 3,
                        maxLines = 5,
                        colors = reportFieldColors(),
                        modifier = Modifier.fillMaxWidth().testTag("report_reason_input")
                    )

                    // Photo Picker Screenshot Attachment
                    val activeBitmap = proofBitmap
                    if (activeBitmap != null) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(180.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(ArenaSurfaceHigh)
                        ) {
                            Image(
                                bitmap = activeBitmap.asImageBitmap(),
                                contentDescription = "Print anexado como prova",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            IconButton(
                                onClick = { proofBitmap = null },
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(6.dp)
                                    .background(ArenaSurface.copy(alpha = 0.8f), RoundedCornerShape(50))
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = stringResource(R.string.cd_close_dialog),
                                    tint = AlertCrimson
                                )
                            }
                        }
                    } else {
                        OutlinedButton(
                            onClick = {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            border = BorderStroke(1.dp, InfoCyan.copy(alpha = 0.6f)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("attach_proof_image_button")
                        ) {
                            Icon(Icons.Rounded.AddPhotoAlternate, null, tint = InfoCyan, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "Anexar print / prova (opcional)",
                                color = InfoCyan,
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }

                    if (validationError != null) {
                        Text(
                            text = validationError ?: "",
                            style = MaterialTheme.typography.bodySmall,
                            color = AlertCrimson
                        )
                    }

                    Spacer(Modifier.height(2.dp))

                    Button(
                        onClick = {
                            when {
                                tournamentName.trim().length < 3 ->
                                    validationError = "Informe o nome do torneio (mín. 3 letras)."
                                suspiciousUrl.trim().length < 4 ->
                                    validationError = "Informe o link ou contato suspeito."
                                reason.trim().length < 10 ->
                                    validationError = "Descreva o relato com pelo menos 10 caracteres."
                                else -> onAnalyzeAndSubmit(
                                    tournamentName,
                                    organizerName,
                                    suspiciousUrl,
                                    reason,
                                    proofBitmap
                                ) {
                                    tournamentName = ""
                                    organizerName = ""
                                    suspiciousUrl = ""
                                    reason = ""
                                    proofBitmap = null
                                }
                            }
                        },
                        enabled = !isSubmitting,
                        colors = ButtonDefaults.buttonColors(containerColor = AlertCrimson),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("submit_scam_report_button")
                    ) {
                        if (isSubmitting) {
                            CircularProgressIndicator(
                                color = TextPrimary,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(20.dp)
                            )
                        } else {
                            Icon(Icons.Rounded.Send, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "DENUNCIAR CAMPEONATO SUSPEITO!",
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }
            }
        }

        // User's Previous Reports
        val myReports = (reportsState as? UiState.Success)?.data ?: emptyList()
        if (myReports.isNotEmpty()) {
            item(key = "my_reports_header") {
                Text(
                    text = "SUAS DENÚNCIAS ANALISADAS",
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextPrimary,
                    modifier = Modifier.padding(top = 6.dp)
                )
            }
            items(myReports, key = { it.id }) { report ->
                val isBanned = report.status == "BANNED_CONFIRMED"
                val accent = if (isBanned) AlertCrimson else if (report.aiRiskScore >= 35) GoldPrize else VerifiedEmerald
                Surface(
                    color = ArenaSurface,
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.5f)),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.padding(14.dp)) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = report.tournamentName,
                                style = MaterialTheme.typography.titleSmall,
                                color = TextPrimary
                            )
                            Surface(color = ArenaSurfaceHigh, shape = RoundedCornerShape(6.dp)) {
                                Text(
                                    text = if (isBanned) "BANIDO (${report.aiRiskScore}%)" else "RISCO ${report.aiRiskScore}%",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = accent,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                        if (report.aiSummary.isNotBlank()) {
                            Surface(color = InfoCyanContainer.copy(alpha = 0.5f), shape = RoundedCornerShape(8.dp)) {
                                Text(
                                    text = "IA: ${report.aiSummary}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = InfoCyan,
                                    modifier = Modifier.padding(8.dp)
                                )
                            }
                        }
                        Text(report.reason, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    }
                }
            }
        }
    }
}

@Composable
private fun reportFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = AlertCrimson,
    unfocusedBorderColor = ArenaBorder,
    focusedTextColor = TextPrimary,
    unfocusedTextColor = TextPrimary,
    focusedLabelColor = AlertCrimson,
    unfocusedLabelColor = TextSecondary
)
