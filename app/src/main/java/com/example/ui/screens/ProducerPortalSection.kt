package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.PostAdd
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.MovieEntity
import com.example.ui.CineSutraUiState
import com.example.ui.components.ChipTone
import com.example.ui.components.CineFormat
import com.example.ui.components.GoldProgressBar
import com.example.ui.components.MetricTile
import com.example.ui.components.StatusChip
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.EmeraldVerified
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.SoftGold
import com.example.ui.theme.StoneGray
import com.example.ui.theme.SubtleGoldBorder
import com.example.ui.theme.VelvetSurface
import com.example.ui.theme.WarmIvory

@Composable
fun ProducerPortalSection(
    state: CineSutraUiState,
    onCreateProject: (String, String, String, String, String, String, Double) -> Unit,
    onCreateCampaign: (MovieEntity, String, String, Long, String) -> Unit,
    onPublishUpdate: (MovieEntity, String, String) -> Unit,
    onOpenMovie: (MovieEntity) -> Unit,
) {
    var showCreateProject by remember { mutableStateOf(false) }
    var showCreateCampaign by remember { mutableStateOf(false) }
    var updateTargetMovie by remember { mutableStateOf<MovieEntity?>(null) }

    val totalReach = state.campaigns.sumOf { it.reachCount }
    val pendingCount = state.movies.count { it.approvalStatus == "SUBMITTED" || it.approvalStatus == "UNDER_REVIEW" }

    Column(
        modifier = Modifier.padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text("DIRECTOR & PRODUCER STUDIO", style = MaterialTheme.typography.labelSmall, color = ChampagneGold)
        Text("Project & Campaign Desk", style = MaterialTheme.typography.headlineSmall, color = WarmIvory)

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            MetricTile("Projects", state.movies.size.toString(), ChampagneGold, Modifier.weight(1f))
            MetricTile("In Review", pendingCount.toString(), SoftGold, Modifier.weight(1f))
            MetricTile("Reach", CineFormat.compact(totalReach), EmeraldVerified, Modifier.weight(1f))
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = { showCreateProject = true },
                colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = ObsidianBlack),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("producer_create_project_button"),
            ) {
                Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("New Project")
            }
            OutlinedButton(
                onClick = { showCreateCampaign = true },
                enabled = state.movies.isNotEmpty(),
                border = BorderStroke(1.dp, SubtleGoldBorder),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("producer_create_campaign_button"),
            ) {
                Icon(Icons.Outlined.Campaign, contentDescription = null, tint = SoftGold, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Promo Campaign", color = SoftGold)
            }
        }

        Text("SUBMITTED & APPROVED SLATE", style = MaterialTheme.typography.labelSmall, color = StoneGray)
        state.movies.forEach { movie ->
            val tone = when (movie.approvalStatus) {
                "APPROVED" -> ChipTone.EMERALD
                "REJECTED", "SUSPENDED" -> ChipTone.CRIMSON
                "UNDER_REVIEW" -> ChipTone.AMBER
                else -> ChipTone.SLATE
            }
            Surface(
                color = VelvetSurface,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(0.75.dp, HairlineBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenMovie(movie) },
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        StatusChip(label = movie.approvalStatus, tone = tone)
                        Text(movie.language, style = MaterialTheme.typography.labelSmall, color = SoftGold)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(movie.title, style = MaterialTheme.typography.titleMedium, color = WarmIvory)
                    Text("${movie.productionCompany} · Est. ₹${movie.budgetCrores} Cr", style = MaterialTheme.typography.bodySmall, color = StoneGray)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(movie.releaseStatus, style = MaterialTheme.typography.labelSmall, color = StoneGray)
                        TextButton(onClick = { updateTargetMovie = movie }) {
                            Icon(Icons.Outlined.PostAdd, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Publish Update", color = ChampagneGold)
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))
        Text("PROMOTIONAL CAMPAIGN ANALYTICS", style = MaterialTheme.typography.labelSmall, color = StoneGray)
        state.campaigns.forEach { cmp ->
            Surface(
                color = VelvetSurface,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(0.75.dp, HairlineBorder),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        StatusChip(label = cmp.campaignType, tone = ChipTone.GOLD)
                        StatusChip(
                            label = cmp.status,
                            tone = if (cmp.status == "ACTIVE") ChipTone.EMERALD else ChipTone.AMBER,
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(cmp.title, style = MaterialTheme.typography.titleSmall, color = WarmIvory)
                    Text("${cmp.movieTitle} · Budget ${CineFormat.inr(cmp.budgetInr)}", style = MaterialTheme.typography.labelSmall, color = StoneGray)
                    Spacer(modifier = Modifier.height(8.dp))
                    GoldProgressBar(
                        progress = (cmp.reachCount / 1_600_000f).coerceIn(0.05f, 1f),
                        color = if (cmp.status == "ACTIVE") EmeraldVerified else ChampagneGold,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "Reach: ${CineFormat.compact(cmp.reachCount)} · Engagement: ${cmp.engagementPercent}%",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                        color = SoftGold,
                    )
                }
            }
        }
    }

    if (showCreateProject) {
        var title by remember { mutableStateOf("") }
        var language by remember { mutableStateOf("Telugu") }
        var genre by remember { mutableStateOf("Thriller") }
        var director by remember { mutableStateOf("") }
        var company by remember { mutableStateOf("") }
        var synopsis by remember { mutableStateOf("") }
        var budget by remember { mutableStateOf("18") }

        AlertDialog(
            onDismissRequest = { showCreateProject = false },
            containerColor = VelvetSurface,
            title = { Text("Submit Movie Project", color = WarmIvory) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Projects start in SUBMITTED state. Only authorised admins can publish.", style = MaterialTheme.typography.labelSmall, color = StoneGray)
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Movie Title") }, singleLine = true, colors = dialogFieldColors())
                    OutlinedTextField(value = language, onValueChange = { language = it }, label = { Text("Language (Telugu/Hindi/Tamil…)") }, singleLine = true, colors = dialogFieldColors())
                    OutlinedTextField(value = genre, onValueChange = { genre = it }, label = { Text("Genre") }, singleLine = true, colors = dialogFieldColors())
                    OutlinedTextField(value = director, onValueChange = { director = it }, label = { Text("Director") }, singleLine = true, colors = dialogFieldColors())
                    OutlinedTextField(value = company, onValueChange = { company = it }, label = { Text("Production Company") }, singleLine = true, colors = dialogFieldColors())
                    OutlinedTextField(value = budget, onValueChange = { budget = it.filter { c -> c.isDigit() || c == '.' } }, label = { Text("Proposed Budget (₹ Cr)") }, singleLine = true, colors = dialogFieldColors())
                    OutlinedTextField(value = synopsis, onValueChange = { synopsis = it }, label = { Text("Synopsis") }, minLines = 2, colors = dialogFieldColors())
                }
            },
            dismissButton = { TextButton(onClick = { showCreateProject = false }) { Text("Cancel", color = StoneGray) } },
            confirmButton = {
                Button(
                    enabled = title.isNotBlank(),
                    onClick = {
                        onCreateProject(title, language, genre, director, company, synopsis, budget.toDoubleOrNull() ?: 10.0)
                        showCreateProject = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = ObsidianBlack),
                ) { Text("Submit Project") }
            },
        )
    }

    if (showCreateCampaign && state.movies.isNotEmpty()) {
        val targetMovie = state.movies.first()
        var title by remember { mutableStateOf("") }
        var type by remember { mutableStateOf("Trailer Launch") }
        var budget by remember { mutableStateOf("250000") }
        var audience by remember { mutableStateOf("${targetMovie.language} cinema fans, ages 18–45") }

        AlertDialog(
            onDismissRequest = { showCreateCampaign = false },
            containerColor = VelvetSurface,
            title = { Text("New Promo Campaign", color = WarmIvory) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Target film: ${targetMovie.title}", style = MaterialTheme.typography.labelSmall, color = SoftGold)
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Campaign Title") }, singleLine = true, colors = dialogFieldColors())
                    OutlinedTextField(value = type, onValueChange = { type = it }, label = { Text("Type (Trailer / Poster / Teaser / Premiere)") }, singleLine = true, colors = dialogFieldColors())
                    OutlinedTextField(value = budget, onValueChange = { budget = it.filter(Char::isDigit) }, label = { Text("Campaign Budget (₹ INR)") }, singleLine = true, colors = dialogFieldColors())
                    OutlinedTextField(value = audience, onValueChange = { audience = it }, label = { Text("Target Audience") }, singleLine = true, colors = dialogFieldColors())
                }
            },
            dismissButton = { TextButton(onClick = { showCreateCampaign = false }) { Text("Cancel", color = StoneGray) } },
            confirmButton = {
                Button(
                    enabled = title.isNotBlank(),
                    onClick = {
                        onCreateCampaign(targetMovie, title, type, budget.toLongOrNull() ?: 100_000L, audience)
                        showCreateCampaign = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = ObsidianBlack),
                ) { Text("Submit Campaign") }
            },
        )
    }

    updateTargetMovie?.let { movie ->
        var uTitle by remember { mutableStateOf("") }
        var uBody by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { updateTargetMovie = null },
            containerColor = VelvetSurface,
            title = { Text("Publish Update · ${movie.title}", color = WarmIvory) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = uTitle, onValueChange = { uTitle = it }, label = { Text("Headline") }, singleLine = true, colors = dialogFieldColors())
                    OutlinedTextField(value = uBody, onValueChange = { uBody = it }, label = { Text("Update details") }, minLines = 3, colors = dialogFieldColors())
                }
            },
            dismissButton = { TextButton(onClick = { updateTargetMovie = null }) { Text("Cancel", color = StoneGray) } },
            confirmButton = {
                Button(
                    enabled = uTitle.isNotBlank() && uBody.isNotBlank(),
                    onClick = {
                        onPublishUpdate(movie, uTitle, uBody)
                        updateTargetMovie = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = ObsidianBlack),
                ) { Text("Publish") }
            },
        )
    }
}
