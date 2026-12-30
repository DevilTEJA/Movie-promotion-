package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Bookmark
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.PlayCircleOutline
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.MovieEntity
import com.example.data.local.MovieUpdateEntity
import com.example.ui.components.ChipTone
import com.example.ui.components.CinemaArtwork
import com.example.ui.components.EditorialDivider
import com.example.ui.components.StatusChip
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.DeepGoldContainer
import com.example.ui.theme.EmeraldVerified
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.SoftGold
import com.example.ui.theme.StoneGray
import com.example.ui.theme.SubtleGoldBorder
import com.example.ui.theme.VelvetSurface
import com.example.ui.theme.WarmIvory

@Composable
fun MovieDetailScreen(
    movie: MovieEntity,
    updates: List<MovieUpdateEntity>,
    relatedMovies: List<MovieEntity>,
    onBack: () -> Unit,
    onToggleSave: () -> Unit,
    onOpenPlans: () -> Unit,
    onOpenMovie: (MovieEntity) -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)
    var showTrailerDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBlack),
        contentPadding = PaddingValues(bottom = 32.dp),
    ) {
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(340.dp)
            ) {
                CinemaArtwork(
                    posterKey = movie.heroKey,
                    contentDescription = movie.title,
                    moodOverlayHex = movie.moodHex,
                    modifier = Modifier.fillMaxSize(),
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color.Black.copy(alpha = 0.45f),
                                    Color.Transparent,
                                    ObsidianBlack,
                                )
                            )
                        )
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("movie_detail_back"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = WarmIvory,
                        )
                    }
                    IconButton(
                        onClick = onToggleSave,
                        modifier = Modifier.testTag("movie_detail_save"),
                    ) {
                        Icon(
                            imageVector = if (movie.isSaved) Icons.Outlined.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = "Save movie",
                            tint = if (movie.isSaved) ChampagneGold else WarmIvory,
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        StatusChip(label = movie.language, tone = ChipTone.GOLD)
                        StatusChip(label = movie.genre, tone = ChipTone.NEUTRAL)
                        StatusChip(label = movie.releaseStatus, tone = ChipTone.SLATE)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = movie.title,
                        style = MaterialTheme.typography.displayMedium,
                        color = WarmIvory,
                    )
                    Text(
                        text = movie.tagline,
                        style = MaterialTheme.typography.bodyMedium,
                        color = SoftGold,
                    )
                }
            }
        }

        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Button(
                        onClick = { showTrailerDialog = true },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ChampagneGold,
                            contentColor = ObsidianBlack,
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("watch_trailer_button"),
                    ) {
                        Icon(Icons.Outlined.PlayCircleOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Trailer (${movie.trailerDuration})")
                    }
                    OutlinedButton(
                        onClick = onOpenPlans,
                        border = BorderStroke(1.dp, SubtleGoldBorder),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                    ) {
                        Icon(Icons.Outlined.Lock, contentDescription = null, tint = SoftGold, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Member Vault", color = SoftGold)
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.Schedule, contentDescription = null, tint = StoneGray, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("${movie.runtimeMinutes} mins · ${movie.releaseWindow}", style = MaterialTheme.typography.bodySmall, color = StoneGray)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.Verified, contentDescription = null, tint = EmeraldVerified, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(movie.approvalStatus, style = MaterialTheme.typography.labelSmall, color = EmeraldVerified)
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))
                Text("Synopsis", style = MaterialTheme.typography.headlineSmall, color = WarmIvory)
                Spacer(modifier = Modifier.height(6.dp))
                Text(movie.synopsis, style = MaterialTheme.typography.bodyLarge, color = WarmIvory.copy(alpha = 0.88f))

                Spacer(modifier = Modifier.height(18.dp))
                Surface(
                    color = VelvetSurface,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(0.75.dp, HairlineBorder),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("PRODUCTION DOSSIER", style = MaterialTheme.typography.labelSmall, color = ChampagneGold)
                        Spacer(modifier = Modifier.height(10.dp))
                        DetailLine("Director", movie.director)
                        DetailLine("Director Profile", movie.directorBio)
                        DetailLine("Producer", movie.producer)
                        DetailLine("Production House", movie.productionCompany)
                        DetailLine("Estimated Budget", "₹${movie.budgetCrores} Cr (reported)")
                        DetailLine("Milestone", movie.milestoneNote)
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                Surface(
                    color = VelvetSurface,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(0.75.dp, HairlineBorder),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("CAST & CREW", style = MaterialTheme.typography.labelSmall, color = ChampagneGold)
                        Spacer(modifier = Modifier.height(8.dp))
                        DetailLine("Cast", movie.castSummary)
                        DetailLine("Key Crew", movie.crewSummary)
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                Surface(
                    color = DeepGoldContainer.copy(alpha = 0.55f),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, SubtleGoldBorder),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        StatusChip(label = "Member Exclusive · ${movie.exclusiveTierName}", tone = ChipTone.GOLD)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Behind-the-Scenes Access", style = MaterialTheme.typography.titleMedium, color = WarmIvory)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(movie.btsNote, style = MaterialTheme.typography.bodySmall, color = WarmIvory.copy(alpha = 0.85f))
                    }
                }
            }
        }

        if (updates.isNotEmpty()) {
            item {
                Spacer(modifier = Modifier.height(22.dp))
                EditorialDivider()
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    "Latest Updates",
                    style = MaterialTheme.typography.headlineSmall,
                    color = WarmIvory,
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
                Spacer(modifier = Modifier.height(8.dp))
            }
            items(updates, key = { it.id }) { u ->
                Surface(
                    color = VelvetSurface,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(0.75.dp, HairlineBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(u.dateLabel, style = MaterialTheme.typography.labelSmall, color = ChampagneGold)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(u.title, style = MaterialTheme.typography.titleMedium, color = WarmIvory)
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(u.body, style = MaterialTheme.typography.bodySmall, color = StoneGray)
                    }
                }
            }
        }

        if (relatedMovies.isNotEmpty()) {
            item {
                Spacer(modifier = Modifier.height(22.dp))
                Text(
                    "Related Cinema",
                    style = MaterialTheme.typography.headlineSmall,
                    color = WarmIvory,
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
                Spacer(modifier = Modifier.height(10.dp))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(relatedMovies, key = { it.id }) { rel ->
                        Column(
                            modifier = Modifier
                                .width(124.dp)
                                .clickable { onOpenMovie(rel) },
                        ) {
                            CinemaArtwork(
                                posterKey = rel.posterKey,
                                contentDescription = rel.title,
                                moodOverlayHex = rel.moodHex,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(166.dp)
                                    .clip(RoundedCornerShape(12.dp)),
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(rel.title, style = MaterialTheme.typography.titleSmall, color = WarmIvory, maxLines = 1)
                            Text(rel.language, style = MaterialTheme.typography.bodySmall, color = StoneGray)
                        }
                    }
                }
            }
        }
    }

    if (showTrailerDialog) {
        AlertDialog(
            onDismissRequest = { showTrailerDialog = false },
            containerColor = VelvetSurface,
            title = { Text(movie.trailerTitle, color = WarmIvory) },
            text = {
                Column {
                    CinemaArtwork(
                        posterKey = movie.heroKey,
                        contentDescription = "Trailer preview frame",
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(150.dp)
                            .clip(RoundedCornerShape(12.dp)),
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        "Preview player placeholder (${movie.trailerDuration}). In production builds, HLS/DASH adaptive streaming loads signed video URLs from private storage.",
                        style = MaterialTheme.typography.bodySmall,
                        color = StoneGray,
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showTrailerDialog = false }) {
                    Text("Close", color = ChampagneGold)
                }
            },
        )
    }
}

@Composable
private fun DetailLine(label: String, value: String) {
    Column(modifier = Modifier.padding(vertical = 4.dp)) {
        Text(
            text = label.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = StoneGray,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
            color = WarmIvory,
        )
    }
}
