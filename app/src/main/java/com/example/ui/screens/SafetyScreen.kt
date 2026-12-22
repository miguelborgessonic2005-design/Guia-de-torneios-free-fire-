package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.FormatQuote
import androidx.compose.material.icons.rounded.GppBad
import androidx.compose.material.icons.rounded.ReportProblem
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.BannedAlert
import com.example.data.OrganizerBan
import com.example.data.UiState
import com.example.data.VerifiedCatalog
import com.example.ui.theme.AlertCrimson
import com.example.ui.theme.AlertCrimsonContainer
import com.example.ui.theme.ArenaBorder
import com.example.ui.theme.ArenaSurface
import com.example.ui.theme.ArenaSurfaceHigh
import com.example.ui.theme.GoldPrize
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VerifiedEmerald
import com.example.ui.theme.VerifiedEmeraldContainer

@Composable
fun SafetyScreen(
    bannedAlertsState: UiState<List<BannedAlert>>,
    bannedOrganizers: List<OrganizerBan>,
    checkedRuleIds: Set<String>,
    onToggleRule: (String) -> Unit,
    onOpenReportPage: () -> Unit,
    modifier: Modifier = Modifier
) {
    val checklist = VerifiedCatalog.verificationChecklist
    val progress = if (checklist.isEmpty()) 0f else checkedRuleIds.size.toFloat() / checklist.size.toFloat()

    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier.fillMaxSize()
    ) {
        // Hero Banner
        item(key = "safety_hero") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(172.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(ArenaSurface)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_safety_shield),
                    contentDescription = stringResource(R.string.cd_safety_banner),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    ObsidianBg.copy(alpha = 0.25f),
                                    ObsidianBg.copy(alpha = 0.92f)
                                )
                            )
                        )
                )
                Column(
                    verticalArrangement = Arrangement.Bottom,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(18.dp)
                ) {
                    Text(
                        text = "AVISOS DE GOLPES",
                        style = MaterialTheme.typography.headlineLarge,
                        color = AlertCrimson
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Lista de campeonatos e organizadores BANIDOS, relatos da comunidade e critérios da IA antifraude.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextPrimary.copy(alpha = 0.92f)
                    )
                }
            }
        }

        // Direct Shortcut to Denúncia Page
        item(key = "go_to_report") {
            Button(
                onClick = onOpenReportPage,
                colors = ButtonDefaults.buttonColors(containerColor = AlertCrimson),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("go_to_report_page_button")
            ) {
                Icon(Icons.Rounded.ReportProblem, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "DENUNCIAR CAMPEONATO SUSPEITO!",
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }

        // Banned Organizers Section (from live Firestore)
        if (bannedOrganizers.isNotEmpty()) {
            item(key = "banned_orgs_header") {
                Text(
                    text = "ORGANIZADORES BANIDOS PERMANENTEMENTE",
                    style = MaterialTheme.typography.headlineMedium,
                    color = AlertCrimson,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
            items(bannedOrganizers, key = { "org_${it.id}" }) { ban ->
                Surface(
                    color = AlertCrimsonContainer.copy(alpha = 0.8f),
                    border = BorderStroke(1.dp, AlertCrimson),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.Top,
                        modifier = Modifier.padding(14.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Block,
                            contentDescription = null,
                            tint = AlertCrimson,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "${ban.organizerName} — BANIDO PERMANENTEMENTE",
                                style = MaterialTheme.typography.titleSmall,
                                color = AlertCrimson
                            )
                            Text(
                                text = "Torneio: ${ban.bannedTournamentTitle} (Risco IA ${ban.aiRiskScore}%)",
                                style = MaterialTheme.typography.labelSmall,
                                color = GoldPrize
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = ban.reason,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextPrimary.copy(alpha = 0.9f)
                            )
                        }
                    }
                }
            }
        }

        // Banned / Removed Tournaments & Testimonials
        item(key = "banned_alerts_header") {
            Text(
                text = "GOLPES REMOVIDOS & RELATOS",
                style = MaterialTheme.typography.headlineMedium,
                color = TextPrimary,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        when (bannedAlertsState) {
            is UiState.Loading -> {
                item(key = "loading_alerts") {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxWidth().padding(24.dp)) {
                        CircularProgressIndicator(color = AlertCrimson)
                    }
                }
            }
            is UiState.Error -> {
                item(key = "error_alerts") {
                    Surface(color = ArenaSurface, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                        Text(bannedAlertsState.message, color = TextSecondary, modifier = Modifier.padding(14.dp))
                    }
                }
            }
            is UiState.Success -> {
                items(bannedAlertsState.data, key = { it.id }) { alert ->
                    BannedAlertCard(alert)
                }
            }
        }

        // AI Positive vs Scam Signals Comparison
        item(key = "ai_criteria_header") {
            Text(
                text = "COMO A IA ANALISA OS TORNEIOS",
                style = MaterialTheme.typography.headlineMedium,
                color = TextPrimary,
                modifier = Modifier.padding(top = 6.dp)
            )
        }

        item(key = "ai_criteria_positive") {
            Surface(
                color = VerifiedEmeraldContainer.copy(alpha = 0.65f),
                border = BorderStroke(1.dp, VerifiedEmerald.copy(alpha = 0.5f)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "✅ SINAIS POSITIVOS (CONFIÁVEL)",
                        style = MaterialTheme.typography.titleSmall,
                        color = VerifiedEmerald
                    )
                    VerifiedCatalog.positiveSignalsSummary.forEach { line ->
                        Row(verticalAlignment = Alignment.Top) {
                            Icon(Icons.Rounded.CheckCircle, null, tint = VerifiedEmerald, modifier = Modifier.padding(top = 2.dp).size(15.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(line, style = MaterialTheme.typography.bodySmall, color = TextPrimary)
                        }
                    }
                }
            }
        }

        item(key = "ai_criteria_scam") {
            Surface(
                color = AlertCrimsonContainer.copy(alpha = 0.65f),
                border = BorderStroke(1.dp, AlertCrimson.copy(alpha = 0.5f)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "❌ SINAIS DE GOLPE",
                        style = MaterialTheme.typography.titleSmall,
                        color = AlertCrimson
                    )
                    VerifiedCatalog.scamSignalsSummary.forEach { line ->
                        Row(verticalAlignment = Alignment.Top) {
                            Icon(Icons.Rounded.Cancel, null, tint = AlertCrimson, modifier = Modifier.padding(top = 2.dp).size(15.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(line, style = MaterialTheme.typography.bodySmall, color = TextPrimary)
                        }
                    }
                }
            }
        }

        // Interactive Checklist Synced with Firestore
        item(key = "checklist_card") {
            Surface(
                color = ArenaSurface,
                border = BorderStroke(1.dp, ArenaBorder),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.VerifiedUser, null, tint = VerifiedEmerald, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("CHECKLIST ANTI-GOLPE", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                        }
                        Text("${checkedRuleIds.size}/${checklist.size}", style = MaterialTheme.typography.labelSmall, color = VerifiedEmerald)
                    }
                    Spacer(Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { progress },
                        color = if (progress >= 1f) VerifiedEmerald else GoldPrize,
                        trackColor = ArenaSurfaceHigh,
                        modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp))
                    )
                    Spacer(Modifier.height(8.dp))
                    checklist.forEach { item ->
                        val checked = checkedRuleIds.contains(item.id)
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onToggleRule(item.id) }
                                .padding(vertical = 4.dp)
                                .testTag("safety_check_${item.id}")
                        ) {
                            Checkbox(
                                checked = checked,
                                onCheckedChange = { onToggleRule(item.id) },
                                colors = CheckboxDefaults.colors(
                                    checkedColor = VerifiedEmerald,
                                    uncheckedColor = TextSecondary,
                                    checkmarkColor = ObsidianBg
                                )
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(item.title, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                                Text(item.description, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BannedAlertCard(alert: BannedAlert) {
    Surface(
        color = ArenaSurface,
        border = BorderStroke(1.dp, AlertCrimson.copy(alpha = 0.55f)),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth()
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
                Surface(color = AlertCrimsonContainer, shape = RoundedCornerShape(8.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Icon(Icons.Rounded.GppBad, null, tint = AlertCrimson, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("BANIDO / REMOVIDO", style = MaterialTheme.typography.labelSmall, color = AlertCrimson)
                    }
                }
                Text("Risco IA ${alert.aiRiskScore}%", style = MaterialTheme.typography.labelSmall, color = GoldPrize)
            }

            Text(alert.tournamentName, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
            Text("Organizador: ${alert.organizerName}", style = MaterialTheme.typography.bodySmall, color = AlertCrimson.copy(alpha = 0.9f))
            Text(alert.reason, style = MaterialTheme.typography.bodySmall, color = TextSecondary)

            if (alert.testimonial.isNotBlank()) {
                Surface(
                    color = ArenaSurfaceHigh,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.Top) {
                        Icon(Icons.Rounded.FormatQuote, null, tint = GoldPrize, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = alert.testimonial,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextPrimary.copy(alpha = 0.9f)
                        )
                    }
                }
            }

            Surface(
                color = AlertCrimsonContainer.copy(alpha = 0.45f),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Análise IA: ${alert.aiSummary}",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextPrimary.copy(alpha = 0.85f),
                    modifier = Modifier.padding(8.dp)
                )
            }
        }
    }
}
