package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Bookmark
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.MovieEntity
import com.example.ui.CineSutraUiState
import com.example.ui.components.ChipTone
import com.example.ui.components.CineSutraTopBar
import com.example.ui.components.CinemaArtwork
import com.example.ui.components.EmptyCinemaState
import com.example.ui.components.StatusChip
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.DeepGoldContainer
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.SoftGold
import com.example.ui.theme.StoneGray
import com.example.ui.theme.SubtleGoldBorder
import com.example.ui.theme.VelvetSurface
import com.example.ui.theme.WarmIvory

private val LANGUAGES = listOf("All", "Telugu", "Hindi", "Tamil", "Malayalam", "Kannada")
private val STATUSES = listOf("All", "Featured", "Upcoming", "In Production", "Post-Production", "Released")

@Composable
fun ExploreScreen(
    state: CineSutraUiState,
    onSearchChange: (String) -> Unit,
    onLanguageSelect: (String) -> Unit,
    onStatusSelect: (String) -> Unit,
    onClearFilters: () -> Unit,
    onMovieClick: (MovieEntity) -> Unit,
    onToggleSave: (MovieEntity) -> Unit,
    onNotificationsClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val movies = state.filteredExploreMovies

    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 156.dp),
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBlack),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 28.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            CineSutraTopBar(
                subtitle = "Discover Verified Indian Cinema",
                unreadCount = state.unreadNotificationCount,
                roleBadge = state.userProfile?.activeRole ?: "MEMBER",
                onNotificationsClick = onNotificationsClick,
                modifier = Modifier.padding(horizontal = 0.dp),
            )
        }

        item(span = { GridItemSpan(maxLineSpan) }) {
            Column {
                OutlinedTextField(
                    value = state.searchQuery,
                    onValueChange = onSearchChange,
                    placeholder = { Text("Search film, director, language…", color = StoneGray) },
                    leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null, tint = ChampagneGold) },
                    trailingIcon = {
                        if (state.searchQuery.isNotEmpty()) {
                            IconButton(onClick = { onSearchChange("") }) {
                                Icon(Icons.Outlined.Close, contentDescription = "Clear search", tint = StoneGray)
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ChampagneGold,
                        unfocusedBorderColor = HairlineBorder,
                        focusedContainerColor = VelvetSurface,
                        unfocusedContainerColor = VelvetSurface,
                        focusedTextColor = WarmIvory,
                        unfocusedTextColor = WarmIvory,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("explore_search_input"),
                )

                Spacer(modifier = Modifier.height(10.dp))

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(LANGUAGES) { lang ->
                        val selected = state.selectedLanguage == lang
                        FilterChip(
                            selected = selected,
                            onClick = { onLanguageSelect(lang) },
                            label = { Text(lang) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = DeepGoldContainer,
                                selectedLabelColor = SoftGold,
                                containerColor = VelvetSurface,
                                labelColor = StoneGray,
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selected,
                                borderColor = HairlineBorder,
                                selectedBorderColor = SubtleGoldBorder,
                            ),
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(STATUSES) { status ->
                        val selected = state.selectedStatus == status
                        FilterChip(
                            selected = selected,
                            onClick = { onStatusSelect(status) },
                            label = { Text(status) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ChampagneGold,
                                selectedLabelColor = ObsidianBlack,
                                containerColor = VelvetSurface,
                                labelColor = StoneGray,
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selected,
                                borderColor = HairlineBorder,
                                selectedBorderColor = ChampagneGold,
                            ),
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "${movies.size} verified films",
                    style = MaterialTheme.typography.labelSmall,
                    color = StoneGray,
                )
            }
        }

        if (movies.isEmpty()) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                EmptyCinemaState(
                    title = "No matching films found",
                    message = "Try clearing filters or searching another Indian cinema category.",
                    actionLabel = "Clear Filters",
                    onAction = onClearFilters,
                )
            }
        } else {
            items(movies, key = { it.id }) { movie ->
                ExploreMovieCard(
                    movie = movie,
                    onClick = { onMovieClick(movie) },
                    onSaveClick = { onToggleSave(movie) },
                )
            }
        }
    }
}

@Composable
private fun ExploreMovieCard(
    movie: MovieEntity,
    onClick: () -> Unit,
    onSaveClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("explore_card_${movie.id}"),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(3f / 4f)
                .clip(RoundedCornerShape(16.dp))
                .border(0.75.dp, HairlineBorder, RoundedCornerShape(16.dp)),
        ) {
            CinemaArtwork(
                posterKey = movie.posterKey,
                contentDescription = "${movie.title} poster",
                moodOverlayHex = movie.moodHex,
                modifier = Modifier.fillMaxSize(),
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Transparent, Color.Transparent, ObsidianBlack.copy(alpha = 0.85f))
                        )
                    )
            )
            StatusChip(
                label = movie.language,
                tone = ChipTone.GOLD,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(8.dp),
            )
            IconButton(
                onClick = onSaveClick,
                modifier = Modifier.align(Alignment.TopEnd),
            ) {
                Icon(
                    imageVector = if (movie.isSaved) Icons.Outlined.Bookmark else Icons.Outlined.BookmarkBorder,
                    contentDescription = if (movie.isSaved) "Remove bookmark" else "Save movie",
                    tint = if (movie.isSaved) ChampagneGold else WarmIvory,
                    modifier = Modifier.size(20.dp),
                )
            }
            StatusChip(
                label = movie.releaseStatus,
                tone = ChipTone.SLATE,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(8.dp),
            )
        }
        Spacer(modifier = Modifier.height(7.dp))
        Text(
            text = movie.title,
            style = MaterialTheme.typography.titleMedium,
            color = WarmIvory,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = "${movie.genre} · ${movie.releaseWindow}",
            style = MaterialTheme.typography.bodySmall,
            color = StoneGray,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = "Dir. ${movie.director}",
            style = MaterialTheme.typography.labelSmall,
            color = SoftGold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
