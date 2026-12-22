package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.Bookmark
import com.example.data.DateBucket
import com.example.data.GameMode
import com.example.data.UiState
import com.example.data.VerifiedTournament
import com.example.ui.UiActions
import com.example.ui.components.VerifiedBadgePill
import com.example.ui.components.VerifiedTournamentCard
import com.example.ui.theme.ArenaBorder
import com.example.ui.theme.ArenaSurface
import com.example.ui.theme.ArenaSurfaceHigh
import com.example.ui.theme.FireOrange
import com.example.ui.theme.GoldPrize
import com.example.ui.theme.GoldPrizeContainer
import com.example.ui.theme.InfoCyan
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VerifiedEmerald
import com.example.ui.theme.VerifiedEmeraldContainer

private enum class HomeQuickFilter(val label: String) {
    ALL("Todos"),
    TODAY("Hoje"),
    SQUAD("Squad"),
    DUO("Duo"),
    SOLO("Solo")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    tournamentsState: UiState<List<VerifiedTournament>>,
    bookmarks: List<Bookmark>,
    communityCount: Int,
    onBookmarkToggle: (VerifiedTournament, Boolean) -> Unit,
    onOpenSearch: () -> Unit,
    onOpenSafety: () -> Unit,
    onOpenCommunity: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var selectedFilter by remember { mutableStateOf(HomeQuickFilter.ALL) }
    var detailTournament by remember { mutableStateOf<VerifiedTournament?>(null) }
    val savedIds = remember(bookmarks) { bookmarks.map { it.tournamentId }.toSet() }

    val allItems = (tournamentsState as? UiState.Success)?.data ?: emptyList()
    val filteredItems = remember(allItems, selectedFilter) {
        when (selectedFilter) {
            HomeQuickFilter.ALL -> allItems
            HomeQuickFilter.TODAY -> allItems.filter { it.dateBucketEnum() == DateBucket.HOJE }
            HomeQuickFilter.SQUAD -> allItems.filter { it.modeEnum() == GameMode.SQUAD }
            HomeQuickFilter.DUO -> allItems.filter { it.modeEnum() == GameMode.DUO }
            HomeQuickFilter.SOLO -> allItems.filter { it.modeEnum() == GameMode.SOLO }
        }
    }
    val totalPrizeReais = remember(allItems) {
        allItems.sumOf { it.prizeValueCents } / 100L
    }

    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = modifier.fillMaxSize()
    ) {
        // Hero Banner
        item(key = "hero") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(212.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(ArenaSurface)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_hero_arena),
                    contentDescription = stringResource(R.string.cd_hero_banner),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    ObsidianBg.copy(alpha = 0.25f),
                                    ObsidianBg.copy(alpha = 0.72f),
                                    ObsidianBg.copy(alpha = 0.94f)
                                )
                            )
                        )
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    ObsidianBg.copy(alpha = 0.88f),
                                    ObsidianBg.copy(alpha = 0.4f),
                                    Color.Transparent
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
                    VerifiedBadgePill(text = "100% VERIFICADO")

                    Column {
                        Text(
                            text = stringResource(R.string.hero_title),
                            style = MaterialTheme.typography.displayMedium,
                            color = TextPrimary
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = stringResource(R.string.hero_subtitle),
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextPrimary.copy(alpha = 0.88f),
                            maxLines = 2
                        )
                        Spacer(Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Surface(
                                color = GoldPrizeContainer.copy(alpha = 0.9f),
                                border = BorderStroke(1.dp, GoldPrize.copy(alpha = 0.5f)),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = "R$ ${formatThousands(totalPrizeReais)} em prêmios",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = GoldPrize,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                            Surface(
                                color = ArenaSurfaceHigh.copy(alpha = 0.85f),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = "${allItems.size} abertos",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = InfoCyan,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Golden Rule Banner
        item(key = "golden_rule") {
            Surface(
                onClick = onOpenSafety,
                color = VerifiedEmeraldContainer.copy(alpha = 0.65f),
                border = BorderStroke(1.dp, VerifiedEmerald.copy(alpha = 0.45f)),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("home_safety_banner")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Shield,
                        contentDescription = null,
                        tint = VerifiedEmerald,
                        modifier = Modifier.size(26.dp)
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Só entra torneio que já pagou antes!",
                            style = MaterialTheme.typography.titleSmall,
                            color = VerifiedEmerald
                        )
                        Text(
                            text = "Não organizamos torneios: buscamos, conferimos e damos o atalho oficial seguro.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextPrimary.copy(alpha = 0.85f)
                        )
                    }
                }
            }
        }

        // Quick Action Row (Search + Community)
        item(key = "quick_actions") {
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Surface(
                    onClick = onOpenSearch,
                    color = ArenaSurface,
                    border = BorderStroke(1.dp, ArenaBorder),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("home_quick_search_card")
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "Filtrar prêmios",
                            style = MaterialTheme.typography.titleSmall,
                            color = GoldPrize
                        )
                        Text(
                            text = "Região, modo e data",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
                Surface(
                    onClick = onOpenCommunity,
                    color = ArenaSurface,
                    border = BorderStroke(1.dp, FireOrange.copy(alpha = 0.45f)),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("home_quick_community_card")
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "Derbys da guilda",
                            style = MaterialTheme.typography.titleSmall,
                            color = FireOrange
                        )
                        Text(
                            text = "$communityCount ativos na comunidade",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
            }
        }

        // Section Header + Filter Pills
        item(key = "section_header") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "ABERTOS PARA INSCRIÇÃO",
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextPrimary
                    )
                    Text(
                        text = "${filteredItems.size} itens",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                }

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(HomeQuickFilter.entries) { filter ->
                        val selected = selectedFilter == filter
                        FilterChip(
                            selected = selected,
                            onClick = { selectedFilter = filter },
                            label = {
                                Text(
                                    text = filter.label,
                                    style = MaterialTheme.typography.labelMedium
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = FireOrange,
                                selectedLabelColor = TextPrimary,
                                containerColor = ArenaSurface,
                                labelColor = TextSecondary
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selected,
                                borderColor = ArenaBorder,
                                selectedBorderColor = FireOrange
                            ),
                            modifier = Modifier.testTag("home_chip_${filter.name.lowercase()}")
                        )
                    }
                }
            }
        }

        when (tournamentsState) {
            is UiState.Loading -> {
                item(key = "loading") {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 36.dp)
                    ) {
                        CircularProgressIndicator(color = GoldPrize)
                    }
                }
            }
            is UiState.Error -> {
                item(key = "error") {
                    Surface(
                        color = ArenaSurface,
                        border = BorderStroke(1.dp, ArenaBorder),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = tournamentsState.message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            }
            is UiState.Success -> {
                if (filteredItems.isEmpty()) {
                    item(key = "empty_filter") {
                        Surface(
                            color = ArenaSurface,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.padding(24.dp)
                            ) {
                                Text(
                                    text = "Nenhum campeonato nesse filtro agora.",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = TextPrimary
                                )
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = "Toque em \"Todos\" para ver todos os torneios verificados.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                        }
                    }
                } else {
                    items(filteredItems, key = { it.id }) { tournament ->
                        val isSaved = savedIds.contains(tournament.id)
                        AnimatedVisibility(visible = true) {
                            VerifiedTournamentCard(
                                tournament = tournament,
                                isSaved = isSaved,
                                onRegisterClick = {
                                    UiActions.openSafeLink(context, tournament.registrationUrl)
                                },
                                onBookmarkClick = { onBookmarkToggle(tournament, isSaved) },
                                onCopyLinkClick = {
                                    UiActions.copyLink(context, tournament.registrationUrl)
                                },
                                onShareClick = {
                                    UiActions.shareTournament(
                                        context = context,
                                        title = tournament.title,
                                        prizeLabel = tournament.prizeLabel,
                                        dateLabel = "${tournament.scheduleDate} às ${tournament.scheduleTime}",
                                        url = tournament.registrationUrl
                                    )
                                },
                                onOpenDetailsClick = { detailTournament = tournament }
                            )
                        }
                    }
                }
            }
        }
    }

    // Detail Bottom Sheet
    val activeDetail = detailTournament
    if (activeDetail != null) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { detailTournament = null },
            sheetState = sheetState,
            containerColor = ArenaSurface,
            contentColor = TextPrimary
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    VerifiedBadgePill()
                    IconButton(onClick = { detailTournament = null }) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = stringResource(R.string.cd_close_dialog),
                            tint = TextSecondary
                        )
                    }
                }

                Text(
                    text = activeDetail.title,
                    style = MaterialTheme.typography.headlineLarge,
                    color = TextPrimary
                )
                Text(
                    text = "Organizado por ${activeDetail.organizer}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )

                DetailInfoRow(Icons.Rounded.AccountBalanceWallet, "Prêmio", activeDetail.prizeLabel, GoldPrize)
                DetailInfoRow(Icons.Rounded.CalendarMonth, "Data e hora", "${activeDetail.scheduleDate} às ${activeDetail.scheduleTime}", InfoCyan)
                DetailInfoRow(Icons.Rounded.Groups, "Modo e inscrição", "${activeDetail.modeEnum().label} • ${activeDetail.entryFeeLabel}", TextPrimary)
                DetailInfoRow(Icons.Rounded.Public, "Região e local", "${activeDetail.regionEnum().label} • ${activeDetail.platformEnum().label}", TextPrimary)
                DetailInfoRow(Icons.Rounded.VerifiedUser, "Histórico de pagamento", activeDetail.payoutHistory, VerifiedEmerald)

                Surface(
                    color = ArenaSurfaceHigh,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Link oficial: ${activeDetail.registrationUrl}",
                        style = MaterialTheme.typography.labelSmall,
                        color = InfoCyan,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(12.dp)
                    )
                }

                Button(
                    onClick = {
                        UiActions.openSafeLink(context, activeDetail.registrationUrl)
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = FireOrange),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                ) {
                    Text(
                        text = stringResource(R.string.cta_register),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.width(8.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun DetailInfoRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String,
    valueColor: Color
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = valueColor,
            modifier = Modifier.size(20.dp)
        )
        Spacer(Modifier.width(10.dp))
        Column {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodyLarge,
                color = valueColor
            )
        }
    }
}

private fun formatThousands(amount: Long): String {
    val digits = amount.toString()
    val sb = StringBuilder()
    var count = 0
    for (i in digits.length - 1 downTo 0) {
        sb.append(digits[i])
        count++
        if (count % 3 == 0 && i != 0) sb.append('.')
    }
    return sb.reverse().toString()
}
