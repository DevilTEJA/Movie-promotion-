package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import com.example.data.local.ProjectSupportEntity
import com.example.data.local.TransactionEntity
import com.example.ui.CineSutraUiState
import com.example.ui.components.ChipTone
import com.example.ui.components.CineFormat
import com.example.ui.components.CineSutraTopBar
import com.example.ui.components.GoldProgressBar
import com.example.ui.components.StatusChip
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CrimsonContainer
import com.example.ui.theme.CrimsonRestricted
import com.example.ui.theme.DeepGoldContainer
import com.example.ui.theme.EmeraldVerified
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.SlateInfo
import com.example.ui.theme.SoftGold
import com.example.ui.theme.StoneGray
import com.example.ui.theme.SubtleGoldBorder
import com.example.ui.theme.VelvetSurface
import com.example.ui.theme.WarmIvory

private val SUPPORT_FILTERS = listOf(
    "ALL" to "All Categories",
    "DONATION" to "A. Donation",
    "REWARD" to "B. Reward",
    "SPONSORSHIP" to "C. Sponsorship",
    "REGULATED_FINANCING" to "D. Financing (Locked)",
)

@Composable
fun ProjectsFundingScreen(
    state: CineSutraUiState,
    onFilterSelect: (String) -> Unit,
    onPledgeSupport: (ProjectSupportEntity, Int, String, (TransactionEntity) -> Unit) -> Unit,
    onNotificationsClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var activeSupportOffer by remember { mutableStateOf<ProjectSupportEntity?>(null) }
    var restrictedDossierOffer by remember { mutableStateOf<ProjectSupportEntity?>(null) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBlack),
        contentPadding = PaddingValues(bottom = 32.dp),
    ) {
        item {
            CineSutraTopBar(
                subtitle = "Verified Film Projects & Compliance",
                unreadCount = state.unreadNotificationCount,
                roleBadge = state.userProfile?.activeRole ?: "MEMBER",
                onNotificationsClick = onNotificationsClick,
            )
        }

        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                Text("FILM SUPPORT & FUNDING", style = MaterialTheme.typography.labelSmall, color = ChampagneGold)
                Spacer(modifier = Modifier.height(4.dp))
                Text("Segregated Support Categories", style = MaterialTheme.typography.displaySmall, color = WarmIvory)
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    "Donations, rewards, sponsorships, and regulated financing use separate legal documents, ledgers, and accounting controls.",
                    style = MaterialTheme.typography.bodySmall,
                    color = StoneGray,
                )
                Spacer(modifier = Modifier.height(12.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(SUPPORT_FILTERS) { (key, label) ->
                        val selected = state.selectedSupportFilter == key
                        FilterChip(
                            selected = selected,
                            onClick = { onFilterSelect(key) },
                            label = { Text(label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = if (key == "REGULATED_FINANCING") CrimsonContainer else DeepGoldContainer,
                                selectedLabelColor = if (key == "REGULATED_FINANCING") CrimsonRestricted else SoftGold,
                                containerColor = VelvetSurface,
                                labelColor = StoneGray,
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selected,
                                borderColor = HairlineBorder,
                                selectedBorderColor = if (key == "REGULATED_FINANCING") CrimsonRestricted else SubtleGoldBorder,
                            ),
                        )
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }

        items(state.filteredSupportOffers, key = { it.id }) { offer ->
            SupportProjectCard(
                offer = offer,
                onSupportClick = { activeSupportOffer = offer },
                onViewComplianceClick = { restrictedDossierOffer = offer },
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 7.dp),
            )
        }
    }

    activeSupportOffer?.let { offer ->
        DemoSupportDialog(
            offer = offer,
            onDismiss = { activeSupportOffer = null },
            onConfirm = { amount ->
                onPledgeSupport(offer, amount, "UPI") {
                    activeSupportOffer = null
                }
            },
        )
    }

    restrictedDossierOffer?.let { offer ->
        AlertDialog(
            onDismissRequest = { restrictedDossierOffer = null },
            containerColor = VelvetSurface,
            icon = { Icon(Icons.Outlined.Shield, contentDescription = null, tint = CrimsonRestricted) },
            title = { Text("Restricted Compliance Dossier", color = WarmIvory) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatusChip(label = offer.legalApprovalStatus, tone = ChipTone.CRIMSON)
                    Text("Document Version: ${offer.documentVersion}", style = MaterialTheme.typography.labelSmall, color = SoftGold)
                    Text(offer.detailsText, style = MaterialTheme.typography.bodySmall, color = WarmIvory)
                    Text(offer.riskDisclaimer, style = MaterialTheme.typography.bodySmall, color = AmberWarning)
                    Text(
                        "Checkpoints required before activation:\n• Specialist legal counsel written approval\n• Issuer KYC & regulated entity onboarding\n• Dedicated escrow/payment separation\n• Explicit compliance admin unlock",
                        style = MaterialTheme.typography.labelSmall,
                        color = StoneGray,
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { restrictedDossierOffer = null }) {
                    Text("Understood", color = ChampagneGold)
                }
            },
        )
    }
}

@Composable
private fun SupportProjectCard(
    offer: ProjectSupportEntity,
    onSupportClick: () -> Unit,
    onViewComplianceClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val progress = if (offer.targetInr > 0L) offer.raisedInr.toFloat() / offer.targetInr.toFloat() else 0f
    val (categoryLabel, tone, barColor) = when (offer.category) {
        "DONATION" -> Triple("A · Donation", ChipTone.SLATE, SlateInfo)
        "REWARD" -> Triple("B · Reward Support", ChipTone.GOLD, ChampagneGold)
        "SPONSORSHIP" -> Triple("C · Commercial Sponsor", ChipTone.EMERALD, EmeraldVerified)
        else -> Triple("D · Financing (Locked)", ChipTone.CRIMSON, CrimsonRestricted)
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = if (offer.isRestrictedMode) CrimsonContainer.copy(alpha = 0.25f) else VelvetSurface,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, if (offer.isRestrictedMode) CrimsonRestricted.copy(alpha = 0.55f) else HairlineBorder),
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                StatusChip(label = categoryLabel, tone = tone)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = if (offer.isRestrictedMode) Icons.Outlined.Lock else Icons.Outlined.Verified,
                        contentDescription = null,
                        tint = if (offer.isRestrictedMode) CrimsonRestricted else EmeraldVerified,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(offer.documentVersion, style = MaterialTheme.typography.labelSmall, color = StoneGray)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Text(offer.title, style = MaterialTheme.typography.headlineSmall, color = WarmIvory)
            Text(
                "${offer.producerName} · ${offer.companyName}",
                style = MaterialTheme.typography.bodySmall,
                color = SoftGold,
            )

            Spacer(modifier = Modifier.height(8.dp))
            Text(offer.detailsText, style = MaterialTheme.typography.bodySmall, color = WarmIvory.copy(alpha = 0.85f))

            Spacer(modifier = Modifier.height(10.dp))
            if (!offer.isRestrictedMode) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        "${CineFormat.inr(offer.raisedInr)} raised (demo)",
                        style = MaterialTheme.typography.labelSmall,
                        color = WarmIvory,
                    )
                    Text(
                        "Target ${CineFormat.inr(offer.targetInr)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = StoneGray,
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                GoldProgressBar(progress = progress, color = barColor)
            } else {
                Surface(
                    color = CrimsonContainer,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(0.75.dp, CrimsonRestricted.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        "PUBLIC CHECKOUT HARD-LOCKED · Restricted Development Mode Only. No returns advertised; no funds collected.",
                        style = MaterialTheme.typography.labelSmall,
                        color = WarmIvory,
                        modifier = Modifier.padding(10.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Text("DELIVERABLES / TERMS", style = MaterialTheme.typography.labelSmall, color = ChampagneGold)
            Text(offer.deliverablesText, style = MaterialTheme.typography.bodySmall, color = StoneGray)
            Spacer(modifier = Modifier.height(6.dp))
            Text("MILESTONE: ${offer.milestoneStatus}", style = MaterialTheme.typography.labelSmall, color = WarmIvory)
            Spacer(modifier = Modifier.height(6.dp))
            Text(offer.riskDisclaimer, style = MaterialTheme.typography.labelSmall, color = AmberWarning)

            Spacer(modifier = Modifier.height(14.dp))
            if (offer.isRestrictedMode) {
                OutlinedButton(
                    onClick = onViewComplianceClick,
                    border = BorderStroke(1.dp, CrimsonRestricted),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("view_restricted_dossier"),
                ) {
                    Icon(Icons.Outlined.Lock, contentDescription = null, tint = CrimsonRestricted, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("View Compliance Architecture", color = CrimsonRestricted)
                }
            } else {
                Button(
                    onClick = onSupportClick,
                    colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = ObsidianBlack),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("support_cta_${offer.id}"),
                ) {
                    Text(
                        when (offer.category) {
                            "DONATION" -> "Contribute (Demo Ledger)"
                            "REWARD" -> "Back Reward Tier (Demo)"
                            else -> "Request Sponsorship (Demo)"
                        },
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }
    }
}

@Composable
private fun DemoSupportDialog(
    offer: ProjectSupportEntity,
    onDismiss: () -> Unit,
    onConfirm: (Int) -> Unit,
) {
    val defaultAmount = when (offer.category) {
        "SPONSORSHIP" -> "50000"
        "REWARD" -> "1500"
        else -> "1000"
    }
    var amountText by remember { mutableStateOf(defaultAmount) }
    val parsedAmount = amountText.toIntOrNull()?.coerceAtLeast(100) ?: 1000

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = VelvetSurface,
        title = { Text("Segregated Demo Support", color = WarmIvory) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(offer.title, style = MaterialTheme.typography.titleSmall, color = SoftGold)
                Text(
                    "Recorded in separate ${offer.category} ledger. Not a financial investment; zero profit-share rights.",
                    style = MaterialTheme.typography.bodySmall,
                    color = StoneGray,
                )
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Amount (₹ INR)") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ChampagneGold,
                        unfocusedBorderColor = HairlineBorder,
                        focusedTextColor = WarmIvory,
                        unfocusedTextColor = WarmIvory,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = StoneGray) }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(parsedAmount) },
                colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = ObsidianBlack),
            ) {
                Text("Log ${CineFormat.inr(parsedAmount)}")
            }
        },
    )
}
