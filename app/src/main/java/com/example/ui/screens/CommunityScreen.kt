package com.example.ui.screens

import android.graphics.Bitmap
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
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.Bookmark
import com.example.data.CommunityDerby
import com.example.data.GameMode
import com.example.data.OrganizerBan
import com.example.data.PlatformType
import com.example.data.RegionCode
import com.example.data.UiState
import com.example.ui.AiCheckUiState
import com.example.ui.UiActions
import com.example.ui.components.MetaTagPill
import com.example.ui.components.PermanentBanBanner
import com.example.ui.theme.AlertCrimson
import com.example.ui.theme.ArenaBorder
import com.example.ui.theme.ArenaSurface
import com.example.ui.theme.ArenaSurfaceHigh
import com.example.ui.theme.FireOrange
import com.example.ui.theme.FireOrangeContainer
import com.example.ui.theme.GoldPrize
import com.example.ui.theme.GoldPrizeContainer
import com.example.ui.theme.InfoCyan
import com.example.ui.theme.InfoCyanContainer
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VerifiedEmerald
import com.example.ui.theme.VerifiedEmeraldContainer

@Composable
fun CommunityScreen(
    currentUserId: String,
    myOrganizerBan: OrganizerBan?,
    publicDerbysState: UiState<List<CommunityDerby>>,
    myDerbysState: UiState<List<CommunityDerby>>,
    bookmarks: List<Bookmark>,
    derbyAiState: AiCheckUiState,
    isSubmitting: Boolean,
    onReadBanDetails: () -> Unit,
    onResetAiState: () -> Unit,
    onBookmarkToggle: (CommunityDerby, Boolean) -> Unit,
    onPublishDerby: (
        String, String, String, Long, String, GameMode, RegionCode, String, String, PlatformType, String, String, Bitmap?, () -> Unit
    ) -> Unit,
    onEditDerby: (
        String, String, String, String, Long, String, GameMode, RegionCode, String, String, PlatformType, String, String, Bitmap?, () -> Unit
    ) -> Unit,
    onCloseDerby: (String) -> Unit,
    onDeleteDerby: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var selectedTab by remember { mutableIntStateOf(0) }
    var showFormSheet by remember { mutableStateOf(false) }
    var editingDerby by remember { mutableStateOf<CommunityDerby?>(null) }
    var pendingDeleteDerby by remember { mutableStateOf<CommunityDerby?>(null) }
    val savedIds = remember(bookmarks) { bookmarks.map { it.tournamentId }.toSet() }

    val activeState = if (selectedTab == 0) publicDerbysState else myDerbysState
    val isBanned = myOrganizerBan != null

    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier.fillMaxSize()
    ) {
        // Community Banner
        item(key = "community_hero") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(178.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(ArenaSurface)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_community_squad),
                    contentDescription = stringResource(R.string.cd_community_banner),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    ObsidianBg.copy(alpha = 0.3f),
                                    ObsidianBg.copy(alpha = 0.92f)
                                )
                            )
                        )
                )
                Column(
                    verticalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(18.dp)
                ) {
                    Surface(
                        color = InfoCyanContainer,
                        border = BorderStroke(1.dp, InfoCyan.copy(alpha = 0.55f)),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, null, tint = InfoCyan, modifier = Modifier.size(13.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = "PROTEGIDO POR IA",
                                style = MaterialTheme.typography.labelSmall,
                                color = InfoCyan
                            )
                        }
                    }
                    Column {
                        Text(
                            text = stringResource(R.string.community_title),
                            style = MaterialTheme.typography.headlineLarge,
                            color = TextPrimary
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Todo derby passa pela IA antes de aparecer. Jogue e divulgue com segurança!",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextPrimary.copy(alpha = 0.9f)
                        )
                    }
                }
            }
        }

        // Permanent Ban Banner OR Publish CTA
        if (myOrganizerBan != null) {
            item(key = "ban_banner") {
                PermanentBanBanner(
                    ban = myOrganizerBan,
                    onReadDetails = onReadBanDetails
                )
            }
            item(key = "publish_locked_btn") {
                Button(
                    onClick = onReadBanDetails,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ArenaSurfaceHigh,
                        contentColor = AlertCrimson
                    ),
                    border = BorderStroke(1.dp, AlertCrimson.copy(alpha = 0.6f)),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("publish_derby_banned_button")
                ) {
                    Icon(Icons.Rounded.Block, null, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("CRIAÇÃO BLOQUEADA (BANIMENTO PERMANENTE)", style = MaterialTheme.typography.labelMedium)
                }
            }
        } else {
            item(key = "publish_cta") {
                Button(
                    onClick = {
                        editingDerby = null
                        onResetAiState()
                        showFormSheet = true
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = FireOrange),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("publish_derby_button")
                ) {
                    Icon(imageVector = Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.action_publish_derby).uppercase(),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }

        // Tab Switcher
        item(key = "tabs") {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                val tabs = listOf("Mural Geral", "Meus Derbys")
                tabs.forEachIndexed { index, label ->
                    val active = selectedTab == index
                    Surface(
                        onClick = { selectedTab = index },
                        color = if (active) GoldPrize else ArenaSurface,
                        border = BorderStroke(1.dp, if (active) GoldPrize else ArenaBorder),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("community_tab_$index")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (active) ObsidianBg else TextSecondary
                            )
                        }
                    }
                }
            }
        }

        when (activeState) {
            is UiState.Loading -> {
                item(key = "loading") {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.fillMaxWidth().padding(vertical = 36.dp)
                    ) {
                        CircularProgressIndicator(color = InfoCyan)
                    }
                }
            }
            is UiState.Error -> {
                item(key = "error") {
                    Surface(
                        color = ArenaSurface,
                        border = BorderStroke(1.dp, AlertCrimson.copy(alpha = 0.5f)),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(activeState.message, color = AlertCrimson, modifier = Modifier.padding(16.dp))
                    }
                }
            }
            is UiState.Success -> {
                val list = activeState.data
                if (list.isEmpty()) {
                    item(key = "empty_community") {
                        Surface(
                            color = ArenaSurface,
                            border = BorderStroke(1.dp, ArenaBorder),
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.padding(24.dp)
                            ) {
                                Icon(Icons.Rounded.SportsEsports, null, tint = InfoCyan, modifier = Modifier.size(44.dp))
                                Spacer(Modifier.height(10.dp))
                                Text(
                                    text = if (selectedTab == 0) "Seja o primeiro a divulgar um derby!"
                                    else "Você ainda não divulgou nenhum derby.",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimary,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = "Torneios verificados pela IA aparecem aqui para toda a comunidade.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                } else {
                    items(list, key = { it.id }) { derby ->
                        val isOwner = derby.ownerId == currentUserId
                        val isSaved = savedIds.contains(derby.id)
                        CommunityDerbyCard(
                            derby = derby,
                            isOwner = isOwner && !isBanned,
                            isSaved = isSaved,
                            onRegisterClick = { UiActions.openSafeLink(context, derby.registrationUrl) },
                            onShareClick = {
                                UiActions.shareTournament(
                                    context = context,
                                    title = "${derby.title} (${derby.guildName})",
                                    prizeLabel = derby.prizeLabel,
                                    dateLabel = "${derby.scheduleDate} às ${derby.scheduleTime}",
                                    url = derby.registrationUrl
                                )
                            },
                            onBookmarkClick = { onBookmarkToggle(derby, isSaved) },
                            onEditClick = {
                                editingDerby = derby
                                onResetAiState()
                                showFormSheet = true
                            },
                            onCloseClick = { onCloseDerby(derby.id) },
                            onDeleteClick = { pendingDeleteDerby = derby }
                        )
                    }
                }
            }
        }
    }

    if (showFormSheet && !isBanned) {
        DerbyFormSheet(
            existingDerby = editingDerby,
            aiState = derbyAiState,
            isSubmitting = isSubmitting,
            onDismiss = {
                showFormSheet = false
                editingDerby = null
                onResetAiState()
            },
            onResetAiState = onResetAiState,
            onSave = { guildName, title, prizeLabel, prizeCents, fee, mode, region, date, time, platform, url, desc, proofBitmap ->
                val activeEdit = editingDerby
                if (activeEdit == null) {
                    onPublishDerby(guildName, title, prizeLabel, prizeCents, fee, mode, region, date, time, platform, url, desc, proofBitmap) {
                        showFormSheet = false
                    }
                } else {
                    onEditDerby(activeEdit.id, guildName, title, prizeLabel, prizeCents, fee, mode, region, date, time, platform, url, desc, proofBitmap) {
                        showFormSheet = false
                        editingDerby = null
                    }
                }
            }
        )
    }

    val toDelete = pendingDeleteDerby
    if (toDelete != null) {
        AlertDialog(
            onDismissRequest = { pendingDeleteDerby = null },
            containerColor = ArenaSurface,
            title = { Text("Excluir derby?", style = MaterialTheme.typography.headlineMedium, color = TextPrimary) },
            text = {
                Text("Tem certeza que deseja remover \"${toDelete.title}\"?", color = TextSecondary)
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteDerby(toDelete.id)
                        pendingDeleteDerby = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AlertCrimson)
                ) {
                    Text("Excluir")
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeleteDerby = null }) {
                    Text("Cancelar", color = TextSecondary)
                }
            }
        )
    }
}

@Composable
private fun CommunityDerbyCard(
    derby: CommunityDerby,
    isOwner: Boolean,
    isSaved: Boolean,
    onRegisterClick: () -> Unit,
    onShareClick: () -> Unit,
    onBookmarkClick: () -> Unit,
    onEditClick: () -> Unit,
    onCloseClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    val closed = derby.isClosed()
    val banned = derby.isBanned()

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = ArenaSurface),
        border = BorderStroke(
            width = 1.dp,
            color = when {
                banned -> AlertCrimson
                closed -> ArenaBorder
                else -> InfoCyan.copy(alpha = 0.45f)
            }
        ),
        modifier = Modifier.fillMaxWidth().testTag("derby_card_${derby.id}")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        color = when {
                            banned -> com.example.ui.theme.AlertCrimsonContainer
                            closed -> ArenaSurfaceHigh
                            else -> InfoCyanContainer
                        },
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = when {
                                banned -> "BANIDO"
                                closed -> stringResource(R.string.badge_closed)
                                else -> stringResource(R.string.badge_community)
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = if (banned) AlertCrimson else if (closed) TextSecondary else InfoCyan,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    if (derby.aiVerdict == "TRUSTED" && !banned) {
                        Surface(color = VerifiedEmeraldContainer, shape = RoundedCornerShape(8.dp)) {
                            Text(
                                text = "IA OK",
                                style = MaterialTheme.typography.labelSmall,
                                color = VerifiedEmerald,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp)
                            )
                        }
                    }
                    if (isOwner) {
                        Surface(color = FireOrangeContainer, shape = RoundedCornerShape(8.dp)) {
                            Text("SEU", style = MaterialTheme.typography.labelSmall, color = FireOrange, modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp))
                        }
                    }
                }

                Row {
                    IconButton(onClick = onShareClick) {
                        Icon(Icons.Rounded.Share, stringResource(R.string.cd_share), tint = TextSecondary, modifier = Modifier.size(19.dp))
                    }
                    IconButton(onClick = onBookmarkClick) {
                        Icon(
                            if (isSaved) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                            stringResource(R.string.cd_bookmark),
                            tint = if (isSaved) GoldPrize else TextSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.height(6.dp))
            Text(derby.title, style = MaterialTheme.typography.titleLarge, color = TextPrimary, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Text("Guilda: ${derby.guildName} • por ${derby.authorName}", style = MaterialTheme.typography.bodySmall, color = TextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)

            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                Surface(color = GoldPrizeContainer, shape = RoundedCornerShape(10.dp), modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)) {
                        Icon(Icons.Rounded.MonetizationOn, null, tint = GoldPrize, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(derby.prizeLabel, style = MaterialTheme.typography.titleSmall, color = GoldPrize, maxLines = 1)
                    }
                }
                Surface(color = ArenaSurfaceHigh, shape = RoundedCornerShape(10.dp), modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)) {
                        Icon(Icons.Rounded.CalendarMonth, null, tint = InfoCyan, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("${derby.scheduleDate} ${derby.scheduleTime}", style = MaterialTheme.typography.labelSmall, color = TextPrimary, maxLines = 1)
                    }
                }
            }

            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MetaTagPill(Icons.Rounded.Groups, derby.modeEnum().label)
                MetaTagPill(Icons.Rounded.Public, derby.regionEnum().label)
                MetaTagPill(Icons.Rounded.SportsEsports, derby.entryFeeLabel)
            }

            if (derby.aiSummary.isNotBlank()) {
                Spacer(Modifier.height(8.dp))
                Surface(color = VerifiedEmeraldContainer.copy(alpha = 0.45f), shape = RoundedCornerShape(8.dp), modifier = Modifier.fillMaxWidth()) {
                    Text("Análise IA (${derby.aiRiskScore}% risco): ${derby.aiSummary}", style = MaterialTheme.typography.labelSmall, color = VerifiedEmerald, modifier = Modifier.padding(8.dp))
                }
            }

            if (derby.description.isNotBlank()) {
                Spacer(Modifier.height(6.dp))
                Text(derby.description, style = MaterialTheme.typography.bodySmall, color = TextSecondary, maxLines = 3, overflow = TextOverflow.Ellipsis)
            }

            Spacer(Modifier.height(12.dp))
            if (!closed && !banned) {
                Button(
                    onClick = onRegisterClick,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = FireOrange),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Text(stringResource(R.string.cta_register), style = MaterialTheme.typography.labelLarge)
                    Spacer(Modifier.width(8.dp))
                    Icon(Icons.AutoMirrored.Rounded.OpenInNew, null, modifier = Modifier.size(18.dp))
                }
            }

            if (isOwner && !banned) {
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    if (!closed) {
                        OutlinedButton(onClick = onEditClick, border = BorderStroke(1.dp, ArenaBorder), modifier = Modifier.weight(1f).height(48.dp)) {
                            Icon(Icons.Rounded.Edit, stringResource(R.string.cd_edit_derby), tint = InfoCyan, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Editar", color = InfoCyan, style = MaterialTheme.typography.labelMedium)
                        }
                        OutlinedButton(onClick = onCloseClick, border = BorderStroke(1.dp, ArenaBorder), modifier = Modifier.weight(1f).height(48.dp)) {
                            Icon(Icons.Rounded.Lock, stringResource(R.string.cd_close_derby), tint = GoldPrize, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Encerrar", color = GoldPrize, style = MaterialTheme.typography.labelMedium)
                        }
                    }
                    IconButton(onClick = onDeleteClick) {
                        Icon(Icons.Rounded.Delete, stringResource(R.string.cd_delete_derby), tint = AlertCrimson)
                    }
                }
            }
        }
    }
}
