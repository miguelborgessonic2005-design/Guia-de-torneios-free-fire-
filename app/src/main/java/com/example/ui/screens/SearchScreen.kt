package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FilterAltOff
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.Bookmark
import com.example.data.DateBucket
import com.example.data.GameMode
import com.example.data.PrizeRangeFilter
import com.example.data.RegionCode
import com.example.data.SearchFilterState
import com.example.data.VerifiedTournament
import com.example.ui.UiActions
import com.example.ui.components.VerifiedTournamentCard
import com.example.ui.theme.ArenaBorder
import com.example.ui.theme.ArenaSurface
import com.example.ui.theme.FireOrange
import com.example.ui.theme.GoldPrize
import com.example.ui.theme.InfoCyan
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun SearchScreen(
    filterState: SearchFilterState,
    results: List<VerifiedTournament>,
    bookmarks: List<Bookmark>,
    onQueryChange: (String) -> Unit,
    onSelectMode: (GameMode?) -> Unit,
    onSelectRegion: (RegionCode?) -> Unit,
    onSelectDateBucket: (DateBucket?) -> Unit,
    onSelectPrizeRange: (PrizeRangeFilter) -> Unit,
    onToggleSavedOnly: () -> Unit,
    onClearFilters: () -> Unit,
    onBookmarkToggle: (VerifiedTournament, Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val savedIds = remember(bookmarks) { bookmarks.map { it.tournamentId }.toSet() }
    val activeFilterCount = filterState.activeCount()

    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier.fillMaxSize()
    ) {
        item(key = "header") {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    Text(
                        text = "BUSCA E FILTROS",
                        style = MaterialTheme.typography.headlineLarge,
                        color = TextPrimary
                    )
                    Text(
                        text = "Filtre por prêmio, data, região e modo.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
                if (activeFilterCount > 0 || filterState.query.isNotBlank()) {
                    TextButton(
                        onClick = onClearFilters,
                        modifier = Modifier.testTag("clear_filters_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.FilterAltOff,
                            contentDescription = null,
                            tint = GoldPrize,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "Limpar",
                            color = GoldPrize,
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }
            }
        }

        item(key = "search_input") {
            OutlinedTextField(
                value = filterState.query,
                onValueChange = onQueryChange,
                placeholder = {
                    Text(
                        text = "Procurar torneio, guilda ou plataforma...",
                        color = TextSecondary,
                        style = MaterialTheme.typography.bodyMedium
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        tint = FireOrange
                    )
                },
                trailingIcon = {
                    if (filterState.query.isNotEmpty()) {
                        IconButton(onClick = { onQueryChange("") }) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = stringResource(R.string.cd_close_dialog),
                                tint = TextSecondary
                            )
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = ArenaSurface,
                    unfocusedContainerColor = ArenaSurface,
                    focusedBorderColor = FireOrange,
                    unfocusedBorderColor = ArenaBorder,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("search_tournaments_input")
            )
        }

        // Filter Panel
        item(key = "filters_panel") {
            Surface(
                color = ArenaSurface,
                border = BorderStroke(1.dp, ArenaBorder),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.padding(vertical = 12.dp)
                ) {
                    FilterGroupTitle("MODALIDADE")
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(GameMode.entries) { mode ->
                            val selected = filterState.mode == mode
                            FilterChip(
                                selected = selected,
                                onClick = { onSelectMode(mode) },
                                label = { Text(mode.label, style = MaterialTheme.typography.labelMedium) },
                                colors = chipColors(selectedColor = InfoCyan, onSelectedColor = com.example.ui.theme.ObsidianBg),
                                border = chipBorder(selected, InfoCyan),
                                modifier = Modifier.testTag("filter_mode_${mode.name.lowercase()}")
                            )
                        }
                    }

                    FilterGroupTitle("VALOR DO PRÊMIO")
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(PrizeRangeFilter.entries) { range ->
                            val selected = filterState.prizeRange == range
                            FilterChip(
                                selected = selected,
                                onClick = { onSelectPrizeRange(range) },
                                label = { Text(range.label, style = MaterialTheme.typography.labelMedium) },
                                colors = chipColors(selectedColor = GoldPrize, onSelectedColor = com.example.ui.theme.ObsidianBg),
                                border = chipBorder(selected, GoldPrize),
                                modifier = Modifier.testTag("filter_prize_${range.name.lowercase()}")
                            )
                        }
                    }

                    FilterGroupTitle("DATA")
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(DateBucket.entries) { bucket ->
                            val selected = filterState.dateBucket == bucket
                            FilterChip(
                                selected = selected,
                                onClick = { onSelectDateBucket(bucket) },
                                label = { Text(bucket.label, style = MaterialTheme.typography.labelMedium) },
                                colors = chipColors(selectedColor = FireOrange, onSelectedColor = TextPrimary),
                                border = chipBorder(selected, FireOrange),
                                modifier = Modifier.testTag("filter_date_${bucket.name.lowercase()}")
                            )
                        }
                    }

                    FilterGroupTitle("REGIÃO E FAVORITOS")
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        item(key = "saved_only") {
                            FilterChip(
                                selected = filterState.savedOnly,
                                onClick = onToggleSavedOnly,
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Rounded.Bookmark,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                label = { Text("Salvos", style = MaterialTheme.typography.labelMedium) },
                                colors = chipColors(selectedColor = GoldPrize, onSelectedColor = com.example.ui.theme.ObsidianBg),
                                border = chipBorder(filterState.savedOnly, GoldPrize),
                                modifier = Modifier.testTag("filter_saved_only")
                            )
                        }
                        items(RegionCode.entries) { region ->
                            val selected = filterState.region == region
                            FilterChip(
                                selected = selected,
                                onClick = { onSelectRegion(region) },
                                label = { Text(region.label, style = MaterialTheme.typography.labelMedium) },
                                colors = chipColors(selectedColor = InfoCyan, onSelectedColor = com.example.ui.theme.ObsidianBg),
                                border = chipBorder(selected, InfoCyan),
                                modifier = Modifier.testTag("filter_region_${region.name.lowercase()}")
                            )
                        }
                    }
                }
            }
        }

        item(key = "results_count") {
            Text(
                text = if (results.size == 1) "1 torneio encontrado" else "${results.size} torneios encontrados",
                style = MaterialTheme.typography.labelLarge,
                color = GoldPrize
            )
        }

        if (results.isEmpty()) {
            item(key = "empty_search") {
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
                        Image(
                            painter = painterResource(id = R.drawable.img_empty_search),
                            contentDescription = stringResource(R.string.cd_empty_search),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth(0.75f)
                                .height(150.dp)
                                .clip(RoundedCornerShape(14.dp))
                        )
                        Spacer(Modifier.height(14.dp))
                        Text(
                            text = "Nenhum torneio corresponde à sua busca",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Tente ampliar o valor do prêmio ou limpar alguns filtros.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(14.dp))
                        Button(
                            onClick = onClearFilters,
                            colors = ButtonDefaults.buttonColors(containerColor = FireOrange),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Limpar todos os filtros", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        } else {
            items(results, key = { it.id }) { tournament ->
                val isSaved = savedIds.contains(tournament.id)
                VerifiedTournamentCard(
                    tournament = tournament,
                    isSaved = isSaved,
                    onRegisterClick = { UiActions.openSafeLink(context, tournament.registrationUrl) },
                    onBookmarkClick = { onBookmarkToggle(tournament, isSaved) },
                    onCopyLinkClick = { UiActions.copyLink(context, tournament.registrationUrl) },
                    onShareClick = {
                        UiActions.shareTournament(
                            context = context,
                            title = tournament.title,
                            prizeLabel = tournament.prizeLabel,
                            dateLabel = "${tournament.scheduleDate} às ${tournament.scheduleTime}",
                            url = tournament.registrationUrl
                        )
                    },
                    onOpenDetailsClick = { UiActions.openSafeLink(context, tournament.registrationUrl) }
                )
            }
        }
    }
}

@Composable
private fun FilterGroupTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall,
        color = TextSecondary,
        modifier = Modifier.padding(horizontal = 14.dp)
    )
}

@Composable
private fun chipColors(selectedColor: androidx.compose.ui.graphics.Color, onSelectedColor: androidx.compose.ui.graphics.Color) =
    FilterChipDefaults.filterChipColors(
        selectedContainerColor = selectedColor,
        selectedLabelColor = onSelectedColor,
        selectedLeadingIconColor = onSelectedColor,
        containerColor = com.example.ui.theme.ArenaSurfaceHigh,
        labelColor = TextSecondary
    )

@Composable
private fun chipBorder(selected: Boolean, selectedColor: androidx.compose.ui.graphics.Color) =
    FilterChipDefaults.filterChipBorder(
        enabled = true,
        selected = selected,
        borderColor = ArenaBorder,
        selectedBorderColor = selectedColor
    )
