package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.unit.dp
import com.example.data.local.MembershipPlanEntity
import com.example.ui.CineSutraUiState
import com.example.ui.components.ChipTone
import com.example.ui.components.CineFormat
import com.example.ui.components.GoldProgressBar
import com.example.ui.components.MetricTile
import com.example.ui.components.StatusChip
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CrimsonRestricted
import com.example.ui.theme.EmeraldVerified
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.SoftGold
import com.example.ui.theme.StoneGray
import com.example.ui.theme.SubtleGoldBorder
import com.example.ui.theme.VelvetSurface
import com.example.ui.theme.WarmIvory

@Composable
fun AdminPortalSection(
    state: CineSutraUiState,
    onApproveMovie: (String, String, String) -> Unit,
    onCampaignStatus: (String, String, String) -> Unit,
    onUpdatePlan: (MembershipPlanEntity) -> Unit,
) {
    var editingPlan by remember { mutableStateOf<MembershipPlanEntity?>(null) }

    val pendingMovies = state.movies.filter { it.approvalStatus != "APPROVED" }
    val demoRevenue = state.transactions
        .filter { it.accountLedger == "MEMBERSHIP" }
        .sumOf { it.totalAmountInr }
    val refundsRequested = state.transactions.count { it.status == "REFUND_REQUESTED" }

    Column(
        modifier = Modifier.padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text("SUPER ADMIN CONTROL CENTER", style = MaterialTheme.typography.labelSmall, color = CrimsonRestricted)
        Text("Platform Governance & Analytics", style = MaterialTheme.typography.headlineSmall, color = WarmIvory)

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            MetricTile("Demo Members", "14,280", ChampagneGold, Modifier.weight(1f))
            MetricTile("Pending", pendingMovies.size.toString(), AmberWarning, Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            MetricTile("Ledger Rev", CineFormat.inr(demoRevenue), EmeraldVerified, Modifier.weight(1f))
            MetricTile("Refunds", refundsRequested.toString(), CrimsonRestricted, Modifier.weight(1f))
        }

        // Regulated Financing Lock Banner
        Surface(
            color = VelvetSurface,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, CrimsonRestricted.copy(alpha = 0.55f)),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Outlined.Shield, contentDescription = null, tint = CrimsonRestricted)
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text("Financing Module: LOCKED", style = MaterialTheme.typography.titleSmall, color = WarmIvory)
                    Text(
                        "Cannot activate public investment offers without specialist legal sign-off and compliance officer clearance.",
                        style = MaterialTheme.typography.labelSmall,
                        color = StoneGray,
                    )
                }
            }
        }

        // Membership Distribution Chart
        Surface(
            color = VelvetSurface,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(0.75.dp, HairlineBorder),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("MEMBERSHIP DISTRIBUTION (DEMO)", style = MaterialTheme.typography.labelSmall, color = ChampagneGold)
                val dist = listOf(
                    "Basic (₹99)" to 0.42f,
                    "Silver (₹499)" to 0.24f,
                    "Gold (₹1,999)" to 0.16f,
                    "Platinum (₹4,999)" to 0.09f,
                    "Premium–Elite" to 0.09f,
                )
                dist.forEach { (label, frac) ->
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(label, style = MaterialTheme.typography.bodySmall, color = WarmIvory)
                            Text("${(frac * 100).toInt()}%", style = MaterialTheme.typography.labelSmall, color = SoftGold)
                        }
                        GoldProgressBar(progress = frac, color = ChampagneGold)
                    }
                }
            }
        }

        // Pending Movie Approval Queue
        Text("MOVIE APPROVAL QUEUE (${pendingMovies.size})", style = MaterialTheme.typography.labelSmall, color = StoneGray)
        if (pendingMovies.isEmpty()) {
            Text("All submitted movie projects are currently approved.", style = MaterialTheme.typography.bodySmall, color = EmeraldVerified)
        } else {
            pendingMovies.forEach { movie ->
                Surface(
                    color = VelvetSurface,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(0.75.dp, AmberWarning.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            StatusChip(label = movie.approvalStatus, tone = ChipTone.AMBER)
                            Text(movie.language, style = MaterialTheme.typography.labelSmall, color = SoftGold)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(movie.title, style = MaterialTheme.typography.titleMedium, color = WarmIvory)
                        Text("${movie.producer} · ${movie.productionCompany}", style = MaterialTheme.typography.bodySmall, color = StoneGray)
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { onApproveMovie(movie.id, movie.title, "APPROVED") },
                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldVerified, contentColor = ObsidianBlack),
                                modifier = Modifier.weight(1f),
                            ) { Text("Approve") }
                            OutlinedButton(
                                onClick = { onApproveMovie(movie.id, movie.title, "REJECTED") },
                                border = BorderStroke(1.dp, CrimsonRestricted),
                                modifier = Modifier.weight(1f),
                            ) { Text("Reject", color = CrimsonRestricted) }
                        }
                    }
                }
            }
        }

        // Campaign Approvals
        Text("PROMOTIONAL CAMPAIGN CONTROLS", style = MaterialTheme.typography.labelSmall, color = StoneGray)
        state.campaigns.forEach { cmp ->
            Surface(
                color = VelvetSurface,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(0.75.dp, HairlineBorder),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(cmp.title, style = MaterialTheme.typography.titleSmall, color = WarmIvory)
                        Text("${cmp.movieTitle} · ${cmp.status}", style = MaterialTheme.typography.labelSmall, color = StoneGray)
                    }
                    TextButton(
                        onClick = {
                            val next = if (cmp.status == "ACTIVE") "PAUSED" else "ACTIVE"
                            onCampaignStatus(cmp.id, cmp.title, next)
                        }
                    ) {
                        Text(if (cmp.status == "ACTIVE") "Pause" else "Activate", color = ChampagneGold)
                    }
                }
            }
        }

        // Editable Membership Plans (no code change required!)
        Text("EDITABLE MEMBERSHIP PLANS (LIVE)", style = MaterialTheme.typography.labelSmall, color = ChampagneGold)
        state.plans.forEach { plan ->
            Surface(
                color = VelvetSurface,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(0.75.dp, HairlineBorder),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${plan.name} · ${CineFormat.inr(plan.priceInr)}", style = MaterialTheme.typography.titleSmall, color = WarmIvory)
                        Text(
                            "GST ${plan.gstPercent}% · Cap ${CineFormat.compact(plan.maxMembers.toLong())} · ${if (plan.isAvailable) "Open" else "Paused"}",
                            style = MaterialTheme.typography.labelSmall,
                            color = StoneGray,
                        )
                    }
                    OutlinedButton(
                        onClick = { editingPlan = plan },
                        border = BorderStroke(1.dp, SubtleGoldBorder),
                        modifier = Modifier.testTag("admin_edit_plan_${plan.id}"),
                    ) {
                        Icon(Icons.Outlined.Edit, contentDescription = null, tint = SoftGold, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Edit", color = SoftGold)
                    }
                }
            }
        }

        // Audit Logs
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Outlined.History, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("AUDIT LOG TIMELINE", style = MaterialTheme.typography.labelSmall, color = ChampagneGold)
        }
        state.auditLogs.take(8).forEach { log ->
            Surface(
                color = VelvetSurface,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(0.5.dp, HairlineBorder),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        StatusChip(label = log.actorRole, tone = ChipTone.NEUTRAL)
                        Text(CineFormat.date(log.createdAt), style = MaterialTheme.typography.labelSmall, color = StoneGray)
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(log.action, style = MaterialTheme.typography.bodySmall, color = WarmIvory)
                    Text("Ref: ${log.entityRef}", style = MaterialTheme.typography.labelSmall, color = StoneGray)
                }
            }
        }
    }

    editingPlan?.let { plan ->
        var price by remember { mutableStateOf(plan.priceInr.toString()) }
        var gst by remember { mutableStateOf(plan.gstPercent.toString()) }
        var cap by remember { mutableStateOf(plan.maxMembers.toString()) }
        var available by remember { mutableStateOf(plan.isAvailable) }

        AlertDialog(
            onDismissRequest = { editingPlan = null },
            containerColor = VelvetSurface,
            title = { Text("Edit ${plan.name} Plan", color = WarmIvory) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = price, onValueChange = { price = it.filter(Char::isDigit) }, label = { Text("Price (₹ INR)") }, singleLine = true, colors = dialogFieldColors())
                    OutlinedTextField(value = gst, onValueChange = { gst = it.filter(Char::isDigit) }, label = { Text("GST %") }, singleLine = true, colors = dialogFieldColors())
                    OutlinedTextField(value = cap, onValueChange = { cap = it.filter(Char::isDigit) }, label = { Text("Member Cap") }, singleLine = true, colors = dialogFieldColors())
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("Available for purchase", color = WarmIvory, style = MaterialTheme.typography.bodySmall)
                        Switch(
                            checked = available,
                            onCheckedChange = { available = it },
                            colors = SwitchDefaults.colors(checkedThumbColor = ObsidianBlack, checkedTrackColor = ChampagneGold),
                        )
                    }
                }
            },
            dismissButton = { TextButton(onClick = { editingPlan = null }) { Text("Cancel", color = StoneGray) } },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdatePlan(
                            plan.copy(
                                priceInr = price.toIntOrNull()?.coerceAtLeast(1) ?: plan.priceInr,
                                gstPercent = gst.toIntOrNull()?.coerceIn(0, 28) ?: plan.gstPercent,
                                maxMembers = cap.toIntOrNull()?.coerceAtLeast(10) ?: plan.maxMembers,
                                isAvailable = available,
                            )
                        )
                        editingPlan = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = ObsidianBlack),
                ) { Text("Save Live") }
            },
        )
    }
}
