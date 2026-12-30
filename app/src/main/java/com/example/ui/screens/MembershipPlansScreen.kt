package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.CompareArrows
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.MembershipPlanEntity
import com.example.data.local.TransactionEntity
import com.example.ui.CineSutraUiState
import com.example.ui.components.ChipTone
import com.example.ui.components.CineFormat
import com.example.ui.components.CineSutraTopBar
import com.example.ui.components.DemoModeBanner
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
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Composable
fun MembershipPlansScreen(
    state: CineSutraUiState,
    onToggleComparison: () -> Unit,
    onPurchasePlan: (MembershipPlanEntity, String, (TransactionEntity) -> Unit) -> Unit,
    onNotificationsClick: () -> Unit,
    onOpenTermsSheet: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var selectedCheckoutPlan by remember { mutableStateOf<MembershipPlanEntity?>(null) }
    var receiptTx by remember { mutableStateOf<TransactionEntity?>(null) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBlack),
        contentPadding = PaddingValues(bottom = 32.dp),
    ) {
        item {
            CineSutraTopBar(
                subtitle = "Annual Cinema Memberships",
                unreadCount = state.unreadNotificationCount,
                roleBadge = state.userProfile?.activeRole ?: "MEMBER",
                onNotificationsClick = onNotificationsClick,
            )
        }

        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                Text(
                    text = "MEMBERSHIP TIERS",
                    style = MaterialTheme.typography.labelSmall,
                    color = ChampagneGold,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Seven Ways to Join the Journey",
                    style = MaterialTheme.typography.displaySmall,
                    color = WarmIvory,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Pricing, GST, caps, and perks are admin-configurable. Events and tickets are never guaranteed until explicitly confirmed.",
                    style = MaterialTheme.typography.bodySmall,
                    color = StoneGray,
                )
                Spacer(modifier = Modifier.height(12.dp))
                DemoModeBanner()
                Spacer(modifier = Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = onToggleComparison,
                        border = BorderStroke(1.dp, SubtleGoldBorder),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.testTag("toggle_plan_comparison"),
                    ) {
                        Icon(Icons.Outlined.CompareArrows, contentDescription = null, tint = SoftGold, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (state.showComparisonTable) "Hide Matrix" else "Compare All 7",
                            color = SoftGold,
                        )
                    }
                    TextButton(onClick = onOpenTermsSheet) {
                        Icon(Icons.Outlined.Info, contentDescription = null, tint = StoneGray, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Terms & Refunds", color = StoneGray)
                    }
                }
            }
        }

        if (state.showComparisonTable) {
            item {
                Spacer(modifier = Modifier.height(12.dp))
                PlanComparisonMatrix(plans = state.plans, modifier = Modifier.padding(horizontal = 16.dp))
            }
        }

        item { Spacer(modifier = Modifier.height(14.dp)) }

        items(state.plans, key = { it.id }) { plan ->
            val isCurrent = state.userProfile?.activePlanId == plan.id
            PlanDetailCard(
                plan = plan,
                isCurrent = isCurrent,
                onSelect = { selectedCheckoutPlan = plan },
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 7.dp),
            )
        }
    }

    selectedCheckoutPlan?.let { plan ->
        DemoCheckoutDialog(
            plan = plan,
            onDismiss = { selectedCheckoutPlan = null },
            onConfirmPurchase = { method, complete ->
                onPurchasePlan(plan, method) { tx ->
                    selectedCheckoutPlan = null
                    receiptTx = tx
                    complete()
                }
            },
        )
    }

    receiptTx?.let { tx ->
        AlertDialog(
            onDismissRequest = { receiptTx = null },
            containerColor = VelvetSurface,
            icon = { Icon(Icons.Outlined.VerifiedUser, contentDescription = null, tint = EmeraldVerified) },
            title = { Text("Membership Activated", color = WarmIvory) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Demo order verified with segregated Membership Ledger invoice.", style = MaterialTheme.typography.bodySmall, color = StoneGray)
                    ReceiptLine("Plan", tx.title)
                    ReceiptLine("Invoice", tx.invoiceNo)
                    ReceiptLine("Base + GST", "${CineFormat.inr(tx.baseAmountInr)} + ${CineFormat.inr(tx.gstInr)}")
                    ReceiptLine("Total (Demo)", CineFormat.inr(tx.totalAmountInr))
                    ReceiptLine("Idempotency", tx.idempotencyKey)
                }
            },
            confirmButton = {
                Button(
                    onClick = { receiptTx = null },
                    colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = ObsidianBlack),
                ) {
                    Text("View My Card")
                }
            },
        )
    }
}

@Composable
private fun PlanDetailCard(
    plan: MembershipPlanEntity,
    isCurrent: Boolean,
    onSelect: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val benefits = remember(plan.benefitsPipe) { plan.benefitsPipe.split("|").filter { it.isNotBlank() } }
    val exclusions = remember(plan.exclusionsPipe) { plan.exclusionsPipe.split("|").filter { it.isNotBlank() } }

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = VelvetSurface,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(if (isCurrent) 1.5.dp else 0.85.dp, if (isCurrent) ChampagneGold else HairlineBorder),
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        StatusChip(label = plan.badge, tone = if (isCurrent) ChipTone.EMERALD else ChipTone.GOLD)
                        if (isCurrent) {
                            StatusChip(label = "Active Plan", tone = ChipTone.EMERALD)
                        }
                        if (!plan.isAvailable) {
                            StatusChip(label = "Paused", tone = ChipTone.CRIMSON)
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(plan.name, style = MaterialTheme.typography.headlineMedium, color = WarmIvory)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = CineFormat.inr(plan.priceInr),
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                        color = SoftGold,
                    )
                    Text(
                        text = "/ ${plan.durationDays} days + ${plan.gstPercent}% GST",
                        style = MaterialTheme.typography.labelSmall,
                        color = StoneGray,
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(plan.summary, style = MaterialTheme.typography.bodySmall, color = StoneGray)
            Spacer(modifier = Modifier.height(12.dp))

            benefits.forEach { b ->
                Row(modifier = Modifier.padding(vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.Check, contentDescription = null, tint = EmeraldVerified, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(b, style = MaterialTheme.typography.bodySmall, color = WarmIvory)
                }
            }

            if (exclusions.isNotEmpty()) {
                Spacer(modifier = Modifier.height(6.dp))
                exclusions.take(2).forEach { ex ->
                    Row(modifier = Modifier.padding(vertical = 1.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.Close, contentDescription = null, tint = StoneGray, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(ex, style = MaterialTheme.typography.labelSmall, color = StoneGray)
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            EditorialDivider(modifier = Modifier.padding(horizontal = 0.dp))
            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Cap: ${CineFormat.compact(plan.maxMembers.toLong())} members",
                    style = MaterialTheme.typography.labelSmall,
                    color = StoneGray,
                )
                Button(
                    onClick = onSelect,
                    enabled = plan.isAvailable,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isCurrent) DeepGoldContainer else ChampagneGold,
                        contentColor = if (isCurrent) SoftGold else ObsidianBlack,
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.testTag("select_plan_${plan.id}"),
                ) {
                    Text(
                        when {
                            !plan.isAvailable -> "Unavailable"
                            isCurrent -> "Renew (Demo)"
                            else -> "Choose ${plan.name}"
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun PlanComparisonMatrix(
    plans: List<MembershipPlanEntity>,
    modifier: Modifier = Modifier,
) {
    val rows = listOf(
        "Digital Card & QR" to 1,
        "Exclusive Posters & Trailers" to 2,
        "BTS Vault & Virtual Events" to 3,
        "Selected Screenings" to 4,
        "Premiere Invitations" to 5,
        "Private Director Meets" to 6,
        "Dedicated Desk" to 7,
    )

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = VelvetSurface,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(0.75.dp, SubtleGoldBorder),
    ) {
        Column(
            modifier = Modifier
                .horizontalScroll(rememberScrollState())
                .padding(14.dp),
        ) {
            Row {
                Text("Benefit", style = MaterialTheme.typography.labelSmall, color = SoftGold, modifier = Modifier.width(156.dp))
                plans.forEach { p ->
                    Text(
                        "${p.name}\n${CineFormat.inr(p.priceInr)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = WarmIvory,
                        modifier = Modifier.width(74.dp),
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            rows.forEach { (feature, minTier) ->
                Row(
                    modifier = Modifier.padding(vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(feature, style = MaterialTheme.typography.bodySmall, color = WarmIvory, modifier = Modifier.width(156.dp))
                    plans.forEach { p ->
                        Box(modifier = Modifier.width(74.dp), contentAlignment = Alignment.CenterStart) {
                            if (p.tierLevel >= minTier) {
                                Icon(Icons.Outlined.Check, contentDescription = "Included", tint = EmeraldVerified, modifier = Modifier.size(16.dp))
                            } else {
                                Text("—", color = StoneGray, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DemoCheckoutDialog(
    plan: MembershipPlanEntity,
    onDismiss: () -> Unit,
    onConfirmPurchase: (String, () -> Unit) -> Unit,
) {
    val methods = listOf("UPI (Razorpay / Cashfree Sim)", "Debit Card", "Credit Card", "Net Banking")
    var selectedMethod by remember { mutableStateOf(methods.first()) }
    var isProcessing by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val gst = (plan.priceInr * plan.gstPercent / 100.0).roundToInt()
    val total = plan.priceInr + gst

    AlertDialog(
        onDismissRequest = { if (!isProcessing) onDismiss() },
        containerColor = VelvetSurface,
        title = { Text("Demo Checkout · ${plan.name}", color = WarmIvory) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    "Simulated Razorpay/Cashfree workflow: order creation → idempotency check → server-side signature check → GST invoice.",
                    style = MaterialTheme.typography.bodySmall,
                    color = StoneGray,
                )
                Surface(
                    color = ObsidianBlack,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(0.75.dp, HairlineBorder),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        ReceiptLine("Base Fee", CineFormat.inr(plan.priceInr))
                        ReceiptLine("GST (${plan.gstPercent}%)", CineFormat.inr(gst))
                        EditorialDivider(modifier = Modifier.padding(horizontal = 0.dp, vertical = 4.dp))
                        ReceiptLine("Demo Total", CineFormat.inr(total))
                    }
                }

                Text("Payment Method", style = MaterialTheme.typography.labelSmall, color = ChampagneGold)
                methods.forEach { method ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        RadioButton(
                            selected = selectedMethod == method,
                            onClick = { selectedMethod = method },
                            colors = RadioButtonDefaults.colors(selectedColor = ChampagneGold),
                        )
                        Text(method, style = MaterialTheme.typography.bodySmall, color = WarmIvory)
                    }
                }

                if (isProcessing) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), color = ChampagneGold, strokeWidth = 2.dp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Verifying demo signature & issuing invoice…", style = MaterialTheme.typography.labelSmall, color = SoftGold)
                    }
                }
            }
        },
        dismissButton = {
            TextButton(enabled = !isProcessing, onClick = onDismiss) {
                Text("Cancel", color = StoneGray)
            }
        },
        confirmButton = {
            Button(
                enabled = !isProcessing,
                onClick = {
                    isProcessing = true
                    scope.launch {
                        delay(700)
                        onConfirmPurchase(selectedMethod.substringBefore(" (")) {
                            isProcessing = false
                        }
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = ObsidianBlack),
                modifier = Modifier.testTag("confirm_demo_checkout_button"),
            ) {
                Text("Verify & Activate")
            }
        },
    )
}

@Composable
private fun ReceiptLine(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = StoneGray)
        Text(value, style = MaterialTheme.typography.labelSmall, color = WarmIvory)
    }
}
