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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ConfirmationNumber
import androidx.compose.material.icons.outlined.Gavel
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Movie
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.MovieEntity
import com.example.data.local.PromoCampaignEntity
import com.example.ui.CineSutraUiState
import com.example.ui.components.ChipTone
import com.example.ui.components.CineFormat
import com.example.ui.components.CineSutraTopBar
import com.example.ui.components.CinemaArtwork
import com.example.ui.components.EditorialDivider
import com.example.ui.components.SectionHeader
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
fun HomeScreen(
    state: CineSutraUiState,
    onExploreClick: () -> Unit,
    onPlansClick: () -> Unit,
    onProjectsClick: () -> Unit,
    onMovieClick: (MovieEntity) -> Unit,
    onNotificationsClick: () -> Unit,
    onOpenInfoSheet: (String) -> Unit,
    onOpenAdminPortal: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val featuredMovies = state.approvedMovies.filter { it.isFeatured }
    val trendingMovies = state.approvedMovies.filter { it.isTrending }
    val upcomingMovies = state.approvedMovies.filter {
        it.releaseStatus == "Upcoming" || it.releaseStatus == "In Production" || it.releaseStatus == "Post-Production"
    }
    val activeCampaigns = state.campaigns.filter { it.status == "ACTIVE" }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBlack),
        contentPadding = PaddingValues(bottom = 28.dp),
    ) {
        item {
            CineSutraTopBar(
                subtitle = "Indian Cinema Patronage",
                unreadCount = state.unreadNotificationCount,
                roleBadge = state.userProfile?.activeRole ?: "MEMBER",
                onNotificationsClick = onNotificationsClick,
            )
        }

        // Full-bleed Hero Premiere Banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .height(410.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .border(1.dp, SubtleGoldBorder.copy(alpha = 0.7f), RoundedCornerShape(24.dp))
            ) {
                CinemaArtwork(
                    posterKey = "hero_premiere",
                    contentDescription = "CineSutra film festival premiere hero",
                    modifier = Modifier.fillMaxSize(),
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Black.copy(alpha = 0.18f),
                                    Color.Black.copy(alpha = 0.45f),
                                    ObsidianBlack.copy(alpha = 0.96f),
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(22.dp)
                ) {
                    StatusChip(label = "Premiere Season · 2026–27", tone = ChipTone.GOLD)
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Be Part of the\nMovie Journey.",
                        style = MaterialTheme.typography.displayLarge,
                        color = WarmIvory,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Discover curated Telugu, Hindi, Tamil, Malayalam & Kannada cinema. Unlock patronage tiers from ₹99 to ₹50,000.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = WarmIvory.copy(alpha = 0.85f),
                    )
                    Spacer(modifier = Modifier.height(18.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Button(
                            onClick = onPlansClick,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ChampagneGold,
                                contentColor = ObsidianBlack,
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("hero_join_now_button"),
                        ) {
                            Text(
                                text = "Join Now",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            )
                        }
                        OutlinedButton(
                            onClick = onExploreClick,
                            border = BorderStroke(1.dp, WarmIvory.copy(alpha = 0.55f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = WarmIvory),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("hero_explore_movies_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Explore",
                                style = MaterialTheme.typography.labelLarge,
                            )
                        }
                    }
                }
            }
        }

        // Featured Projects Shelf
        item {
            Spacer(modifier = Modifier.height(26.dp))
            SectionHeader(
                eyebrow = "Curated Selection",
                title = "Featured Movie Projects",
                actionLabel = "All",
                onActionClick = onExploreClick,
            )
            Spacer(modifier = Modifier.height(12.dp))
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                items(featuredMovies, key = { it.id }) { movie ->
                    FeaturedPosterCard(movie = movie, onClick = { onMovieClick(movie) })
                }
            }
        }

        // Trending Films Shelf
        item {
            Spacer(modifier = Modifier.height(26.dp))
            SectionHeader(
                eyebrow = "Festival Pulse",
                title = "Trending Across India",
            )
            Spacer(modifier = Modifier.height(12.dp))
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(trendingMovies, key = { "trend_${it.id}" }) { movie ->
                    CompactPosterCard(movie = movie, onClick = { onMovieClick(movie) })
                }
            }
        }

        // Membership Preview Strip
        item {
            Spacer(modifier = Modifier.height(28.dp))
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clickable(onClick = onPlansClick)
                    .testTag("home_membership_preview_card"),
                color = VelvetSurface,
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, SubtleGoldBorder),
            ) {
                Column(
                    modifier = Modifier
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0xFF211B0E), VelvetSurface)
                            )
                        )
                        .padding(20.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        StatusChip(label = "7 Patronage Tiers", tone = ChipTone.GOLD)
                        Text(
                            text = "₹99 – ₹50,000",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = SoftGold,
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Exclusive Membership Benefits",
                        style = MaterialTheme.typography.headlineMedium,
                        color = WarmIvory,
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Digital QR Patron Card, BTS archives, director conversations, and priority event invitations across India.",
                        style = MaterialTheme.typography.bodySmall,
                        color = StoneGray,
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                        BenefitMiniItem(Icons.Outlined.ConfirmationNumber, "Premiere Queue")
                        BenefitMiniItem(Icons.Outlined.Movie, "BTS Vault")
                        BenefitMiniItem(Icons.Outlined.Groups, "Director Salons")
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Compare all 7 plans",
                            style = MaterialTheme.typography.labelLarge,
                            color = ChampagneGold,
                        )
                    }
                }
            }
        }

        // Upcoming Releases Compact List
        item {
            Spacer(modifier = Modifier.height(26.dp))
            SectionHeader(
                eyebrow = "Slate 2026–2027",
                title = "Upcoming Releases",
                actionLabel = "Filter",
                onActionClick = onExploreClick,
            )
            Spacer(modifier = Modifier.height(10.dp))
        }
        items(upcomingMovies.take(4), key = { "upc_${it.id}" }) { movie ->
            UpcomingMovieRow(
                movie = movie,
                onClick = { onMovieClick(movie) },
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 5.dp),
            )
        }

        // Featured Filmmakers
        item {
            Spacer(modifier = Modifier.height(26.dp))
            SectionHeader(
                eyebrow = "Voices Behind The Lens",
                title = "Featured Directors & Producers",
            )
            Spacer(modifier = Modifier.height(12.dp))
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(state.approvedMovies.distinctBy { it.director }.take(5), key = { "dir_${it.id}" }) { movie ->
                    FilmmakerCard(
                        name = movie.director,
                        role = "Director · ${movie.language}",
                        company = movie.productionCompany,
                        onClick = { onMovieClick(movie) },
                    )
                }
            }
        }

        // Active Promotional Campaigns
        item {
            Spacer(modifier = Modifier.height(26.dp))
            SectionHeader(
                eyebrow = "Promotional Desk",
                title = "Active Movie Campaigns",
                actionLabel = "Projects",
                onActionClick = onProjectsClick,
            )
            Spacer(modifier = Modifier.height(12.dp))
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(activeCampaigns, key = { it.id }) { campaign ->
                    PromoPreviewCard(campaign = campaign)
                }
            }
        }

        // Latest Announcements
        item {
            Spacer(modifier = Modifier.height(26.dp))
            SectionHeader(
                eyebrow = "From The Studio Floor",
                title = "Latest Announcements",
            )
            Spacer(modifier = Modifier.height(10.dp))
        }
        items(state.movieUpdates.take(3), key = { it.id }) { update ->
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 5.dp),
                color = VelvetSurface,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(0.75.dp, HairlineBorder),
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        StatusChip(label = update.category, tone = ChipTone.SLATE)
                        Text(text = update.dateLabel, style = MaterialTheme.typography.labelSmall, color = StoneGray)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = update.title, style = MaterialTheme.typography.titleMedium, color = WarmIvory)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = update.body, style = MaterialTheme.typography.bodySmall, color = StoneGray)
                }
            }
        }

        // Trust, Governance & Legal Footer
        item {
            Spacer(modifier = Modifier.height(28.dp))
            EditorialDivider()
            Spacer(modifier = Modifier.height(16.dp))
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Outlined.Gavel,
                        contentDescription = null,
                        tint = ChampagneGold,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Platform Policies & Legal Disclosures",
                        style = MaterialTheme.typography.titleSmall,
                        color = WarmIvory,
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Memberships do not grant equity or guaranteed returns. Financing module remains locked in Restricted Development Mode pending specialist legal clearance.",
                    style = MaterialTheme.typography.bodySmall,
                    color = StoneGray,
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    listOf("About", "FAQ", "Privacy", "Terms", "Refund", "Grievance").forEach { topic ->
                        TextButton(
                            onClick = { onOpenInfoSheet(topic) },
                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp),
                        ) {
                            Text(
                                text = topic,
                                style = MaterialTheme.typography.labelSmall,
                                color = SoftGold,
                            )
                        }
                    }
                }
                if (state.userProfile?.isSignedIn != true) {
                    Spacer(modifier = Modifier.height(6.dp))
                    TextButton(
                        onClick = onOpenAdminPortal,
                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp),
                        modifier = Modifier.testTag("home_admin_portal_link"),
                    ) {
                        Text(
                            text = "Admin Staff Sign In →",
                            style = MaterialTheme.typography.labelSmall,
                            color = StoneGray,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FeaturedPosterCard(
    movie: MovieEntity,
    onClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .width(196.dp)
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag("featured_movie_${movie.id}"),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(3f / 4f)
                .clip(RoundedCornerShape(18.dp))
                .border(0.9.dp, HairlineBorder, RoundedCornerShape(18.dp)),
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
                            colors = listOf(Color.Transparent, Color.Transparent, ObsidianBlack.copy(alpha = 0.92f))
                        )
                    )
            )
            StatusChip(
                label = movie.language,
                tone = ChipTone.GOLD,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(10.dp),
            )
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(12.dp),
            ) {
                Text(
                    text = movie.title,
                    style = MaterialTheme.typography.headlineSmall,
                    color = WarmIvory,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = movie.director,
                    style = MaterialTheme.typography.bodySmall,
                    color = SoftGold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun CompactPosterCard(
    movie: MovieEntity,
    onClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .width(136.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(3f / 4f)
                .clip(RoundedCornerShape(14.dp))
                .border(0.75.dp, HairlineBorder, RoundedCornerShape(14.dp)),
        ) {
            CinemaArtwork(
                posterKey = movie.posterKey,
                contentDescription = "${movie.title} poster",
                moodOverlayHex = movie.moodHex,
                modifier = Modifier.fillMaxSize(),
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = movie.title,
            style = MaterialTheme.typography.titleSmall,
            color = WarmIvory,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = "${movie.language} · ${movie.releaseWindow}",
            style = MaterialTheme.typography.bodySmall,
            color = StoneGray,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun UpcomingMovieRow(
    movie: MovieEntity,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        color = VelvetSurface,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(0.75.dp, HairlineBorder),
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            CinemaArtwork(
                posterKey = movie.posterKey,
                contentDescription = movie.title,
                moodOverlayHex = movie.moodHex,
                modifier = Modifier
                    .width(56.dp)
                    .height(74.dp)
                    .clip(RoundedCornerShape(10.dp)),
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    StatusChip(label = movie.language, tone = ChipTone.NEUTRAL)
                    StatusChip(label = movie.releaseStatus, tone = ChipTone.SLATE)
                }
                Spacer(modifier = Modifier.height(5.dp))
                Text(
                    text = movie.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = WarmIvory,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "Dir. ${movie.director} · ${movie.releaseWindow}",
                    style = MaterialTheme.typography.bodySmall,
                    color = StoneGray,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun FilmmakerCard(
    name: String,
    role: String,
    company: String,
    onClick: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .width(184.dp)
            .clickable(onClick = onClick),
        color = VelvetSurface,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(0.75.dp, HairlineBorder),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(DeepGoldContainer)
                        .border(1.dp, ChampagneGold.copy(alpha = 0.6f), CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = name.split(" ").mapNotNull { it.firstOrNull() }.take(2).joinToString(""),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = SoftGold,
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.Outlined.CheckCircle,
                    contentDescription = "Verified filmmaker",
                    tint = EmeraldVerified,
                    modifier = Modifier.size(16.dp),
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = name,
                style = MaterialTheme.typography.titleMedium,
                color = WarmIvory,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(text = role, style = MaterialTheme.typography.bodySmall, color = ChampagneGold, maxLines = 1)
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = company,
                style = MaterialTheme.typography.bodySmall,
                color = StoneGray,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun PromoPreviewCard(campaign: PromoCampaignEntity) {
    Surface(
        modifier = Modifier.width(236.dp),
        color = VelvetSurface,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(0.75.dp, HairlineBorder),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                StatusChip(label = campaign.campaignType, tone = ChipTone.GOLD)
                Icon(
                    imageVector = Icons.Outlined.Campaign,
                    contentDescription = null,
                    tint = ChampagneGold,
                    modifier = Modifier.size(18.dp),
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = campaign.title,
                style = MaterialTheme.typography.titleMedium,
                color = WarmIvory,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = campaign.movieTitle,
                style = MaterialTheme.typography.bodySmall,
                color = SoftGold,
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column {
                    Text("REACH", style = MaterialTheme.typography.labelSmall, color = StoneGray)
                    Text(
                        CineFormat.compact(campaign.reachCount),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = WarmIvory,
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("ENGAGEMENT", style = MaterialTheme.typography.labelSmall, color = StoneGray)
                    Text(
                        "${campaign.engagementPercent}%",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = EmeraldVerified,
                    )
                }
            }
        }
    }
}

@Composable
private fun BenefitMiniItem(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(imageVector = icon, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(5.dp))
        Text(text = label, style = MaterialTheme.typography.labelMedium, color = WarmIvory)
    }
}
