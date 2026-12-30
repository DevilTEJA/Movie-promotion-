package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.outlined.MovieFilter
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.BurnishedGold
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CrimsonContainer
import com.example.ui.theme.CrimsonRestricted
import com.example.ui.theme.DeepGoldContainer
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldVerified
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.MidnightCharcoal
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.SlateContainer
import com.example.ui.theme.SlateInfo
import com.example.ui.theme.SoftGold
import com.example.ui.theme.StoneGray
import com.example.ui.theme.SubtleGoldBorder
import com.example.ui.theme.VelvetSurface
import com.example.ui.theme.WarmIvory
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs

object CineFormat {
    private val inrFormatter = NumberFormat.getNumberInstance(Locale.Builder().setLanguage("en").setRegion("IN").build())
    private val dateFormatter = SimpleDateFormat("dd MMM yyyy", Locale.ENGLISH)

    fun inr(amount: Long): String = "₹${inrFormatter.format(amount)}"
    fun inr(amount: Int): String = "₹${inrFormatter.format(amount)}"
    fun date(millis: Long): String = dateFormatter.format(Date(millis))

    fun compact(count: Long): String = when {
        count >= 1_000_000 -> String.format(Locale.ENGLISH, "%.1fM", count / 1_000_000.0)
        count >= 1_000 -> String.format(Locale.ENGLISH, "%.0fK", count / 1_000.0)
        else -> count.toString()
    }
}

fun drawableForPosterKey(key: String): Int = when (key) {
    "deccan_noir" -> R.drawable.img_poster_deccan_noir
    "monsoon_echoes" -> R.drawable.img_poster_monsoon_echoes
    "imperial_ashes" -> R.drawable.img_poster_imperial_ashes
    "hero_premiere" -> R.drawable.img_hero_premiere
    else -> R.drawable.img_poster_deccan_noir
}

@Composable
fun CinemaArtwork(
    posterKey: String,
    contentDescription: String,
    modifier: Modifier = Modifier,
    moodOverlayHex: String? = null,
) {
    val resId = drawableForPosterKey(posterKey)
    val previewPainter = if (LocalInspectionMode.current) painterResource(resId) else null
    val overlayColor = moodOverlayHex?.let {
        runCatching { Color(android.graphics.Color.parseColor(it)) }.getOrNull()
    }

    Box(modifier = modifier.background(VelvetSurface)) {
        AsyncImage(
            model = resId,
            contentDescription = contentDescription,
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
        if (overlayColor != null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(overlayColor.copy(alpha = 0.22f))
            )
        }
    }
}

@Composable
fun CineSutraTopBar(
    subtitle: String? = null,
    unreadCount: Int,
    roleBadge: String,
    onNotificationsClick: () -> Unit,
    onLogoClick: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .clip(RoundedCornerShape(10.dp))
                .clickable(onClick = onLogoClick)
                .padding(end = 8.dp, top = 4.dp, bottom = 4.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(DeepGoldContainer)
                    .border(1.dp, ChampagneGold.copy(alpha = 0.7f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Outlined.MovieFilter,
                    contentDescription = "CineSutra emblem",
                    tint = ChampagneGold,
                    modifier = Modifier.size(18.dp),
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "CINESUTRA",
                        style = MaterialTheme.typography.titleMedium.copy(
                            letterSpacing = 2.4.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = WarmIvory,
                    )
                    if (roleBadge != "MEMBER") {
                        Spacer(modifier = Modifier.width(8.dp))
                        StatusChip(
                            label = roleBadge,
                            tone = if (roleBadge == "ADMIN") ChipTone.CRIMSON else ChipTone.GOLD,
                        )
                    }
                }
                if (subtitle != null) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = StoneGray,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }

        IconButton(
            onClick = onNotificationsClick,
            modifier = Modifier.testTag("notifications_button"),
        ) {
            BadgedBox(
                badge = {
                    if (unreadCount > 0) {
                        Badge(containerColor = ChampagneGold, contentColor = ObsidianBlack) {
                            Text(
                                text = if (unreadCount > 9) "9+" else unreadCount.toString(),
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                            )
                        }
                    }
                }
            ) {
                Icon(
                    imageVector = Icons.Outlined.Notifications,
                    contentDescription = "Notifications",
                    tint = WarmIvory,
                )
            }
        }
    }
}

enum class ChipTone { GOLD, EMERALD, CRIMSON, AMBER, SLATE, NEUTRAL }

@Composable
fun StatusChip(
    label: String,
    tone: ChipTone = ChipTone.GOLD,
    modifier: Modifier = Modifier,
) {
    val (bg, fg, stroke) = when (tone) {
        ChipTone.GOLD -> Triple(DeepGoldContainer, SoftGold, SubtleGoldBorder)
        ChipTone.EMERALD -> Triple(EmeraldContainer, EmeraldVerified, EmeraldVerified.copy(alpha = 0.4f))
        ChipTone.CRIMSON -> Triple(CrimsonContainer, CrimsonRestricted, CrimsonRestricted.copy(alpha = 0.45f))
        ChipTone.AMBER -> Triple(AmberContainer, AmberWarning, AmberWarning.copy(alpha = 0.4f))
        ChipTone.SLATE -> Triple(SlateContainer, SlateInfo, SlateInfo.copy(alpha = 0.4f))
        ChipTone.NEUTRAL -> Triple(VelvetSurface, StoneGray, HairlineBorder)
    }

    Surface(
        modifier = modifier,
        color = bg,
        shape = RoundedCornerShape(6.dp),
        border = BorderStroke(0.75.dp, stroke),
    ) {
        Text(
            text = label.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = fg,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
        )
    }
}

@Composable
fun SectionHeader(
    eyebrow: String? = null,
    title: String,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            if (eyebrow != null) {
                Text(
                    text = eyebrow.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = ChampagneGold,
                )
                Spacer(modifier = Modifier.height(3.dp))
            }
            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium,
                color = WarmIvory,
            )
        }
        if (actionLabel != null && onActionClick != null) {
            TextButton(onClick = onActionClick) {
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = SoftGold,
                )
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    tint = SoftGold,
                    modifier = Modifier.size(16.dp),
                )
            }
        }
    }
}

@Composable
fun EditorialDivider(modifier: Modifier = Modifier) {
    HorizontalDivider(
        modifier = modifier.padding(horizontal = 16.dp),
        thickness = 0.75.dp,
        color = HairlineBorder,
    )
}

@Composable
fun DemoModeBanner(
    text: String = "Demo Mode Active — Simulated OTP, invoices & payments. No real charges.",
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = SlateContainer.copy(alpha = 0.85f),
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(0.75.dp, SlateInfo.copy(alpha = 0.4f)),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Outlined.VerifiedUser,
                contentDescription = null,
                tint = SlateInfo,
                modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.bodySmall,
                color = WarmIvory,
            )
        }
    }
}

@Composable
fun DigitalMemberCard(
    memberName: String,
    planName: String,
    memberCode: String,
    expiryLabel: String,
    city: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.2.dp, SubtleGoldBorder),
        color = MidnightCharcoal,
        shadowElevation = 6.dp,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            Color(0xFF1D180F),
                            Color(0xFF131319),
                            Color(0xFF282010),
                        )
                    )
                )
                .padding(20.dp)
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text(
                            text = "CINESUTRA PATRON CARD",
                            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.6.sp),
                            color = SoftGold,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "$planName Circle",
                            style = MaterialTheme.typography.headlineMedium,
                            color = WarmIvory,
                        )
                    }
                    Surface(
                        color = ChampagneGold,
                        shape = RoundedCornerShape(8.dp),
                    ) {
                        Text(
                            text = planName.uppercase(),
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = ObsidianBlack,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        )
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = memberName,
                            style = MaterialTheme.typography.titleLarge,
                            color = WarmIvory,
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = city,
                            style = MaterialTheme.typography.bodySmall,
                            color = StoneGray,
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "MEMBERSHIP ID",
                            style = MaterialTheme.typography.labelSmall,
                            color = BurnishedGold,
                        )
                        Text(
                            text = memberCode,
                            style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 1.1.sp),
                            color = SoftGold,
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "VALID THROUGH $expiryLabel",
                            style = MaterialTheme.typography.labelSmall,
                            color = StoneGray,
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Surface(
                        color = WarmIvory,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.size(80.dp),
                    ) {
                        QrMatrixCanvas(
                            seed = memberCode,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(6.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun QrMatrixCanvas(
    seed: String,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val grid = 15
        val cell = size.width / grid
        val hash = abs(seed.hashCode())

        fun drawFinder(startCol: Int, startRow: Int) {
            for (r in 0 until 5) {
                for (c in 0 until 5) {
                    val isEdge = r == 0 || r == 4 || c == 0 || c == 4
                    val isCenter = r == 2 && c == 2
                    if (isEdge || isCenter) {
                        drawRect(
                            color = ObsidianBlack,
                            topLeft = Offset((startCol + c) * cell, (startRow + r) * cell),
                            size = Size(cell * 0.94f, cell * 0.94f),
                        )
                    }
                }
            }
        }

        drawFinder(0, 0)
        drawFinder(grid - 5, 0)
        drawFinder(0, grid - 5)

        for (r in 0 until grid) {
            for (c in 0 until grid) {
                val inFinder = (r < 6 && c < 6) || (r < 6 && c >= grid - 6) || (r >= grid - 6 && c < 6)
                if (!inFinder) {
                    val bit = ((r * 31 + c * 17 + hash + seed.getOrElse((r + c) % seed.length) { 'A' }.code) % 5)
                    if (bit == 0 || bit == 2) {
                        drawRect(
                            color = ObsidianBlack,
                            topLeft = Offset(c * cell, r * cell),
                            size = Size(cell * 0.9f, cell * 0.9f),
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun EmptyCinemaState(
    title: String,
    message: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 36.dp, horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(CircleShape)
                .background(VelvetSurface)
                .border(1.dp, HairlineBorder, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Outlined.MovieFilter,
                contentDescription = null,
                tint = ChampagneGold,
                modifier = Modifier.size(26.dp),
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
        Text(text = title, style = MaterialTheme.typography.titleMedium, color = WarmIvory)
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = message,
            style = MaterialTheme.typography.bodySmall,
            color = StoneGray,
        )
        if (actionLabel != null && onAction != null) {
            Spacer(modifier = Modifier.height(12.dp))
            TextButton(onClick = onAction) {
                Text(actionLabel, color = ChampagneGold)
            }
        }
    }
}

@Composable
fun MetricTile(
    label: String,
    value: String,
    accentColor: Color = ChampagneGold,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        color = VelvetSurface,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(0.75.dp, HairlineBorder),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = label.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = StoneGray,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                color = accentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
fun GoldProgressBar(
    progress: Float,
    color: Color = ChampagneGold,
    height: Dp = 6.dp,
    modifier: Modifier = Modifier,
) {
    val clamped = progress.coerceIn(0f, 1f)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(height / 2))
            .background(HairlineBorder)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(clamped)
                .height(height)
                .clip(RoundedCornerShape(height / 2))
                .background(color)
        )
    }
}
