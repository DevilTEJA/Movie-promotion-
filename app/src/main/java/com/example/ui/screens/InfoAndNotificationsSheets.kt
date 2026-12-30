package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.data.local.DemoSeedData
import com.example.data.local.NotificationEntity
import com.example.ui.components.ChipTone
import com.example.ui.components.StatusChip
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.SoftGold
import com.example.ui.theme.StoneGray
import com.example.ui.theme.VelvetSurface
import com.example.ui.theme.WarmIvory

@Composable
fun NotificationsDialog(
    notifications: List<NotificationEntity>,
    onMarkAllRead: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = VelvetSurface,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Notifications", color = WarmIvory)
                TextButton(onClick = onMarkAllRead) {
                    Text("Mark read", color = SoftGold)
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 360.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (notifications.isEmpty()) {
                    Text("You're all caught up.", color = StoneGray, style = MaterialTheme.typography.bodySmall)
                } else {
                    notifications.forEach { n ->
                        Surface(
                            color = ObsidianBlack,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(0.75.dp, if (n.isRead) HairlineBorder else ChampagneGold.copy(alpha = 0.5f)),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    StatusChip(label = n.category, tone = if (n.isRead) ChipTone.NEUTRAL else ChipTone.GOLD)
                                    Text(n.timeLabel, style = MaterialTheme.typography.labelSmall, color = StoneGray)
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(n.title, style = MaterialTheme.typography.titleSmall, color = WarmIvory)
                                Text(n.message, style = MaterialTheme.typography.bodySmall, color = StoneGray)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = ObsidianBlack),
            ) { Text("Close") }
        },
    )
}

@Composable
fun PlatformInfoDialog(
    topic: String,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = VelvetSurface,
        title = { Text("CineSutra · $topic", color = WarmIvory) },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 420.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                when (topic) {
                    "FAQ" -> DemoSeedData.faqItems.forEach { (q, a) ->
                        Text(q, style = MaterialTheme.typography.titleSmall, color = SoftGold)
                        Text(a, style = MaterialTheme.typography.bodySmall, color = WarmIvory)
                    }
                    "Privacy" -> {
                        Text(
                            "Data Protection & Privacy Summary",
                            style = MaterialTheme.typography.titleSmall,
                            color = SoftGold,
                        )
                        Text(
                            "CineSutra collects only profile details, preferred languages, and membership ledger records needed to provide services. Documents uploaded by producers belong in private storage buckets accessed via short-lived signed URLs. Users may request account deletion via the Grievance Redressal desk.",
                            style = MaterialTheme.typography.bodySmall,
                            color = WarmIvory,
                        )
                    }
                    "Refund" -> {
                        Text("Refund & Cancellation Policy", style = MaterialTheme.typography.titleSmall, color = SoftGold)
                        Text(
                            "Annual memberships include a 7-day cooling-off review window prior to redemption of event passes or downloadable exclusive assets. Segregated donation, reward, and sponsorship ledgers follow individual contract terms. All demo checkouts in this build carry zero monetary value.",
                            style = MaterialTheme.typography.bodySmall,
                            color = WarmIvory,
                        )
                    }
                    "Grievance" -> {
                        Text("Grievance Redressal Officer", style = MaterialTheme.typography.titleSmall, color = SoftGold)
                        Text(
                            "For billing disputes, content concerns, or data requests, submit a ticket in Member Hub → Support Desk. Sample escalation SLA: acknowledgment within 48 hours and resolution tracking within 15 business days under applicable Indian consumer protection standards.",
                            style = MaterialTheme.typography.bodySmall,
                            color = WarmIvory,
                        )
                    }
                    "Terms" -> {
                        Text("Terms & Conditions", style = MaterialTheme.typography.titleSmall, color = SoftGold)
                        Text(
                            "Memberships grant curated access privileges only and never constitute securities, equity, debt, or guaranteed returns. Screening invitations depend on city allocation and explicit confirmation. The regulated film financing architecture remains locked in Restricted Development Mode until formal legal approval.",
                            style = MaterialTheme.typography.bodySmall,
                            color = WarmIvory,
                        )
                    }
                    else -> {
                        Text("Be Part of the Movie Journey.", style = MaterialTheme.typography.headlineSmall, color = SoftGold)
                        Text(
                            "CineSutra is an independent Indian cinema patronage, discovery, and promotional ecosystem uniting audiences, directors, producers, and brand sponsors across Telugu, Hindi, Tamil, Malayalam, and Kannada cinema.",
                            style = MaterialTheme.typography.bodySmall,
                            color = WarmIvory,
                        )
                        Text(
                            "Architecture includes a complete Supabase PostgreSQL schema reference (docs/supabase_schema.sql) with Row Level Security and segregated ledgers.",
                            style = MaterialTheme.typography.labelSmall,
                            color = StoneGray,
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = ObsidianBlack),
            ) { Text("Done") }
        },
    )
}
