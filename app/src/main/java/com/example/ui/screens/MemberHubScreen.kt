package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Event
import androidx.compose.material.icons.outlined.Gavel
import androidx.compose.material.icons.outlined.Login
import androidx.compose.material.icons.outlined.Logout
import androidx.compose.material.icons.outlined.MovieCreation
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.SupportAgent
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.EventEntity
import com.example.data.local.MembershipPlanEntity
import com.example.data.local.MovieEntity
import com.example.data.local.TransactionEntity
import com.example.ui.CineSutraUiState
import com.example.ui.components.ChipTone
import com.example.ui.components.CineFormat
import com.example.ui.components.CineSutraTopBar
import com.example.ui.components.CinemaArtwork
import com.example.ui.components.DigitalMemberCard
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
fun MemberHubScreen(
    state: CineSutraUiState,
    onClearAuthError: () -> Unit,
    onOpenAdminLogin: (Boolean) -> Unit,
    onSignInPassword: (String, String, Boolean) -> Unit,
    onSignUpAccount: (String, String, String, String, String, String, String) -> Unit,
    onSignInOtp: (String, String) -> Unit,
    onSignOut: () -> Unit,
    onUpgradePlanClick: () -> Unit,
    onMovieClick: (MovieEntity) -> Unit,
    onToggleEvent: (EventEntity) -> Unit,
    onRequestRefund: (TransactionEntity) -> Unit,
    onUpdateProfile: (String, String, String, String, List<String>) -> Unit,
    onUpdateNotifPrefs: (Boolean, Boolean, Boolean, Boolean) -> Unit,
    onSubmitTicket: (String, String, String) -> Unit,
    onCreateProducerProject: (String, String, String, String, String, String, Double) -> Unit,
    onCreatePromoCampaign: (MovieEntity, String, String, Long, String) -> Unit,
    onPublishMovieUpdate: (MovieEntity, String, String) -> Unit,
    onAdminApproveMovie: (String, String, String) -> Unit,
    onAdminCampaignStatus: (String, String, String) -> Unit,
    onAdminUpdatePlan: (MembershipPlanEntity) -> Unit,
    onNotificationsClick: () -> Unit,
    onOpenInfoSheet: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val profile = state.userProfile
    val isSignedIn = profile?.isSignedIn == true
    val activeRole = if (isSignedIn) profile.activeRole else "GUEST"

    if (!isSignedIn) {
        AuthScreen(
            authError = state.authError,
            showAdminPortal = state.showAdminLoginScreen,
            onClearError = onClearAuthError,
            onOpenAdminLogin = onOpenAdminLogin,
            onSignInPassword = onSignInPassword,
            onSignUp = onSignUpAccount,
            onSignInOtp = onSignInOtp,
            onOpenPrivacy = { onOpenInfoSheet("Privacy") },
            modifier = modifier,
        )
        return
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBlack),
        contentPadding = PaddingValues(bottom = 36.dp),
    ) {
        item {
            CineSutraTopBar(
                subtitle = when (activeRole) {
                    "PRODUCER" -> "Verified Producer Studio"
                    "ADMIN" -> "Super Admin Control Center"
                    else -> "Member Dashboard"
                },
                unreadCount = state.unreadNotificationCount,
                roleBadge = activeRole,
                onNotificationsClick = onNotificationsClick,
            )
        }

        // Authenticated session bar (role is locked to verified account)
        item {
            Surface(
                color = VelvetSurface,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(0.75.dp, HairlineBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = profile.name,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = WarmIvory,
                        )
                        Text(
                            text = "${profile.email} · ${activeRole.lowercase().replaceFirstChar { it.uppercase() }}",
                            style = MaterialTheme.typography.labelSmall,
                            color = SoftGold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    TextButton(
                        onClick = onSignOut,
                        modifier = Modifier.testTag("session_sign_out_button"),
                    ) {
                        Icon(Icons.Outlined.Logout, contentDescription = null, tint = StoneGray, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Sign Out", color = StoneGray)
                    }
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
        }

        when (activeRole) {
            "PRODUCER" -> item {
                ProducerPortalSection(
                    state = state,
                    onCreateProject = onCreateProducerProject,
                    onCreateCampaign = onCreatePromoCampaign,
                    onPublishUpdate = onPublishMovieUpdate,
                    onOpenMovie = onMovieClick,
                )
            }
            "ADMIN" -> item {
                AdminPortalSection(
                    state = state,
                    onApproveMovie = onAdminApproveMovie,
                    onCampaignStatus = onAdminCampaignStatus,
                    onUpdatePlan = onAdminUpdatePlan,
                )
            }
            else -> item {
                MemberDashboardSection(
                    state = state,
                    onUpgradePlanClick = onUpgradePlanClick,
                    onMovieClick = onMovieClick,
                    onToggleEvent = onToggleEvent,
                    onRequestRefund = onRequestRefund,
                    onUpdateProfile = onUpdateProfile,
                    onUpdateNotifPrefs = onUpdateNotifPrefs,
                    onSubmitTicket = onSubmitTicket,
                    onOpenInfoSheet = onOpenInfoSheet,
                )
            }
        }
    }
}

@Composable
private fun MemberDashboardSection(
    state: CineSutraUiState,
    onUpgradePlanClick: () -> Unit,
    onMovieClick: (MovieEntity) -> Unit,
    onToggleEvent: (EventEntity) -> Unit,
    onRequestRefund: (TransactionEntity) -> Unit,
    onUpdateProfile: (String, String, String, String, List<String>) -> Unit,
    onUpdateNotifPrefs: (Boolean, Boolean, Boolean, Boolean) -> Unit,
    onSubmitTicket: (String, String, String) -> Unit,
    onOpenInfoSheet: (String) -> Unit,
) {
    val profile = state.userProfile
    val plan = state.activePlan
    val sub = state.activeSubscription
    val savedMovies = state.movies.filter { it.isSaved }

    var showEditProfileDialog by remember { mutableStateOf(false) }
    var showTicketDialog by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
        // Digital Member Card & Actions
        Column(modifier = Modifier.padding(horizontal = 16.dp)) {

            Spacer(modifier = Modifier.height(12.dp))
            DigitalMemberCard(
                memberName = profile?.name ?: "CineSutra Member",
                planName = plan?.name ?: "Basic",
                memberCode = profile?.memberCardCode ?: "CS-IND-2026-00000",
                expiryLabel = sub?.let { CineFormat.date(it.expiresAt) } ?: "31 Dec 2027",
                city = profile?.city ?: "India",
            )

            Spacer(modifier = Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = onUpgradePlanClick,
                    colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = ObsidianBlack),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f).height(48.dp),
                ) {
                    Text("Upgrade Plan")
                }
                OutlinedButton(
                    onClick = { showEditProfileDialog = true },
                    border = BorderStroke(1.dp, SubtleGoldBorder),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f).height(48.dp),
                ) {
                    Icon(Icons.Outlined.Edit, contentDescription = null, tint = SoftGold, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Edit Profile", color = SoftGold)
                }
            }
        }

        // Saved Watchlist
        if (savedMovies.isNotEmpty()) {
            Column {
                SectionHeader(eyebrow = "Personal Watchlist", title = "Saved Movies (${savedMovies.size})")
                Spacer(modifier = Modifier.height(10.dp))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(savedMovies, key = { it.id }) { movie ->
                        Column(
                            modifier = Modifier
                                .width(116.dp)
                                .clickable { onMovieClick(movie) },
                        ) {
                            CinemaArtwork(
                                posterKey = movie.posterKey,
                                contentDescription = movie.title,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(152.dp)
                                    .clip(RoundedCornerShape(12.dp)),
                            )
                            Spacer(modifier = Modifier.height(5.dp))
                            Text(movie.title, style = MaterialTheme.typography.titleSmall, color = WarmIvory, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(movie.language, style = MaterialTheme.typography.labelSmall, color = StoneGray)
                        }
                    }
                }
            }
        }

        // Upcoming Events & RSVP
        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
            Text("EVENTS & SCREENINGS", style = MaterialTheme.typography.labelSmall, color = ChampagneGold)
            Spacer(modifier = Modifier.height(4.dp))
            Text("Upcoming Invitations", style = MaterialTheme.typography.headlineSmall, color = WarmIvory)
            Spacer(modifier = Modifier.height(8.dp))
            state.events.forEach { ev ->
                val eligible = (plan?.tierLevel ?: 1) >= ev.minTierLevel
                Surface(
                    color = VelvetSurface,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(0.75.dp, if (ev.isBooked) EmeraldVerified.copy(alpha = 0.5f) else HairlineBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            StatusChip(label = ev.category, tone = if (eligible) ChipTone.GOLD else ChipTone.NEUTRAL)
                            Icon(Icons.Outlined.Event, contentDescription = null, tint = StoneGray, modifier = Modifier.size(16.dp))
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(ev.title, style = MaterialTheme.typography.titleMedium, color = WarmIvory)
                        Text("${ev.city} · ${ev.dateLabel}", style = MaterialTheme.typography.bodySmall, color = SoftGold)
                        Text("${ev.venue} (${ev.seatsBooked}/${ev.seatsTotal} requested)", style = MaterialTheme.typography.labelSmall, color = StoneGray)
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                if (eligible) "Eligible for RSVP" else "Requires Tier ${ev.minTierLevel}+",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (eligible) EmeraldVerified else StoneGray,
                            )
                            OutlinedButton(
                                onClick = { if (eligible) onToggleEvent(ev) else onUpgradePlanClick() },
                                border = BorderStroke(1.dp, if (ev.isBooked) EmeraldVerified else SubtleGoldBorder),
                                shape = RoundedCornerShape(8.dp),
                            ) {
                                Text(
                                    when {
                                        !eligible -> "Upgrade"
                                        ev.isBooked -> "Cancel RSVP"
                                        else -> "Request RSVP"
                                    },
                                    color = if (ev.isBooked) EmeraldVerified else SoftGold,
                                )
                            }
                        }
                    }
                }
            }
        }

        // Payment & GST Invoice Ledger
        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.ReceiptLong, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Payment History & Invoices", style = MaterialTheme.typography.headlineSmall, color = WarmIvory)
            }
            Spacer(modifier = Modifier.height(8.dp))
            state.transactions.forEach { tx ->
                Surface(
                    color = VelvetSurface,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(0.75.dp, HairlineBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            StatusChip(label = "${tx.accountLedger} LEDGER", tone = ChipTone.SLATE)
                            StatusChip(
                                label = tx.status,
                                tone = if (tx.status == "REFUND_REQUESTED") ChipTone.AMBER else ChipTone.EMERALD,
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(tx.title, style = MaterialTheme.typography.titleSmall, color = WarmIvory)
                        Text("${tx.invoiceNo} · ${tx.method}", style = MaterialTheme.typography.labelSmall, color = StoneGray)
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                "${CineFormat.inr(tx.totalAmountInr)} (GST ${CineFormat.inr(tx.gstInr)})",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = SoftGold,
                            )
                            if (tx.status == "VERIFIED_DEMO") {
                                TextButton(onClick = { onRequestRefund(tx) }) {
                                    Text("Request Refund", color = StoneGray)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Notification Preferences
        if (profile != null) {
            Surface(
                color = VelvetSurface,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(0.75.dp, HairlineBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("NOTIFICATION PREFERENCES", style = MaterialTheme.typography.labelSmall, color = ChampagneGold)
                    Spacer(modifier = Modifier.height(8.dp))
                    NotifToggle("New movie & trailer alerts", profile.notifReleases) {
                        onUpdateNotifPrefs(it, profile.notifEvents, profile.notifPayments, profile.notifUpdates)
                    }
                    NotifToggle("Event invitations & RSVP updates", profile.notifEvents) {
                        onUpdateNotifPrefs(profile.notifReleases, it, profile.notifPayments, profile.notifUpdates)
                    }
                    NotifToggle("Payment, GST & refund alerts", profile.notifPayments) {
                        onUpdateNotifPrefs(profile.notifReleases, profile.notifEvents, it, profile.notifUpdates)
                    }
                    NotifToggle("Production & filmmaker updates", profile.notifUpdates) {
                        onUpdateNotifPrefs(profile.notifReleases, profile.notifEvents, profile.notifPayments, it)
                    }
                }
            }
        }

        // Support, Grievance & Legal
        Column(modifier = Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = { showTicketDialog = true },
                    border = BorderStroke(1.dp, SubtleGoldBorder),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f).height(48.dp),
                ) {
                    Icon(Icons.Outlined.SupportAgent, contentDescription = null, tint = SoftGold, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Support Desk", color = SoftGold)
                }
                OutlinedButton(
                    onClick = { onOpenInfoSheet("About") },
                    border = BorderStroke(1.dp, HairlineBorder),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f).height(48.dp),
                ) {
                    Icon(Icons.Outlined.Gavel, contentDescription = null, tint = WarmIvory, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Policies & FAQ", color = WarmIvory)
                }
            }
            if (state.tickets.isNotEmpty()) {
                EditorialDivider(modifier = Modifier.padding(horizontal = 0.dp))
                Text("Recent Tickets (${state.tickets.size})", style = MaterialTheme.typography.labelSmall, color = StoneGray)
                state.tickets.take(2).forEach { t ->
                    Text("• ${t.id}: ${t.subject} [${t.status}]", style = MaterialTheme.typography.bodySmall, color = WarmIvory)
                }
            }
        }
    }



    if (showEditProfileDialog && profile != null) {
        EditProfileDialog(
            initialName = profile.name,
            initialEmail = profile.email,
            initialMobile = profile.mobile,
            initialCity = profile.city,
            onDismiss = { showEditProfileDialog = false },
            onSave = { n, e, m, c ->
                onUpdateProfile(n, e, m, c, profile.preferredLanguagesPipe.split("|"))
                showEditProfileDialog = false
            },
        )
    }

    if (showTicketDialog) {
        SupportTicketDialog(
            onDismiss = { showTicketDialog = false },
            onSubmit = { subj, cat, msg ->
                onSubmitTicket(subj, cat, msg)
                showTicketDialog = false
            },
        )
    }
}

@Composable
private fun NotifToggle(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = WarmIvory, modifier = Modifier.weight(1f))
        Switch(
            checked = checked,
            onCheckedChange = onChange,
            colors = SwitchDefaults.colors(checkedThumbColor = ObsidianBlack, checkedTrackColor = ChampagneGold),
        )
    }
}



@Composable
private fun EditProfileDialog(
    initialName: String,
    initialEmail: String,
    initialMobile: String,
    initialCity: String,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String) -> Unit,
) {
    var name by remember { mutableStateOf(initialName) }
    var email by remember { mutableStateOf(initialEmail) }
    var mobile by remember { mutableStateOf(initialMobile) }
    var city by remember { mutableStateOf(initialCity) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = VelvetSurface,
        title = { Text("Edit Member Profile", color = WarmIvory) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Name") }, singleLine = true, colors = dialogFieldColors())
                OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email") }, singleLine = true, colors = dialogFieldColors())
                OutlinedTextField(value = mobile, onValueChange = { mobile = it }, label = { Text("Mobile") }, singleLine = true, colors = dialogFieldColors())
                OutlinedTextField(value = city, onValueChange = { city = it }, label = { Text("City") }, singleLine = true, colors = dialogFieldColors())
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel", color = StoneGray) } },
        confirmButton = {
            Button(
                onClick = { onSave(name, email, mobile, city) },
                colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = ObsidianBlack),
            ) { Text("Save Profile") }
        },
    )
}

@Composable
private fun SupportTicketDialog(
    onDismiss: () -> Unit,
    onSubmit: (String, String, String) -> Unit,
) {
    var subject by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    val category = "Grievance / Billing"

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = VelvetSurface,
        title = { Text("Support & Grievance Desk", color = WarmIvory) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Escalations logged with reference number for resolution tracking.", style = MaterialTheme.typography.bodySmall, color = StoneGray)
                OutlinedTextField(value = subject, onValueChange = { subject = it }, label = { Text("Subject") }, singleLine = true, colors = dialogFieldColors())
                OutlinedTextField(value = message, onValueChange = { message = it }, label = { Text("Describe your request") }, minLines = 3, colors = dialogFieldColors())
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel", color = StoneGray) } },
        confirmButton = {
            Button(
                onClick = { onSubmit(subject, category, message) },
                enabled = subject.isNotBlank() && message.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = ObsidianBlack),
            ) { Text("Submit Ticket") }
        },
    )
}

@Composable
fun dialogFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = ChampagneGold,
    unfocusedBorderColor = HairlineBorder,
    focusedTextColor = WarmIvory,
    unfocusedTextColor = WarmIvory,
    focusedLabelColor = SoftGold,
    unfocusedLabelColor = StoneGray,
)
