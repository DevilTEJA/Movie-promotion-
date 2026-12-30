package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.MovieCreation
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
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
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.ui.components.ChipTone
import com.example.ui.components.DemoModeBanner
import com.example.ui.components.EditorialDivider
import com.example.ui.components.StatusChip
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CrimsonContainer
import com.example.ui.theme.CrimsonRestricted
import com.example.ui.theme.DeepGoldContainer
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.SoftGold
import com.example.ui.theme.StoneGray
import com.example.ui.theme.SubtleGoldBorder
import com.example.ui.theme.VelvetSurface
import com.example.ui.theme.WarmIvory

@Composable
fun AuthScreen(
    authError: String?,
    showAdminPortal: Boolean,
    onClearError: () -> Unit,
    onOpenAdminLogin: (Boolean) -> Unit,
    onSignInPassword: (String, String, Boolean) -> Unit,
    onSignUp: (String, String, String, String, String, String, String) -> Unit,
    onSignInOtp: (String, String) -> Unit,
    onOpenPrivacy: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (showAdminPortal) {
        AdminLoginScreen(
            authError = authError,
            onBack = { onOpenAdminLogin(false) },
            onClearError = onClearError,
            onSignInAdmin = { id, pw -> onSignInPassword(id, pw, true) },
            modifier = modifier,
        )
        return
    }

    var isSignUp by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBlack),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Column {
                StatusChip(label = "Member & Producer Access", tone = ChipTone.GOLD)
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = if (isSignUp) "Create Your Account" else "Sign In to CineSutra",
                    style = MaterialTheme.typography.displaySmall,
                    color = WarmIvory,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (isSignUp) {
                        "Join as a movie lover or register a filmmaker/producer profile."
                    } else {
                        "Access your digital patron card, event RSVPs, ledger, or producer studio."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = StoneGray,
                )
            }
        }

        item {
            val modes = listOf("Sign In", "Sign Up")
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                modes.forEachIndexed { idx, label ->
                    val selected = (idx == 1) == isSignUp
                    SegmentedButton(
                        selected = selected,
                        onClick = {
                            isSignUp = idx == 1
                            onClearError()
                        },
                        shape = SegmentedButtonDefaults.itemShape(idx, modes.size),
                        colors = SegmentedButtonDefaults.colors(
                            activeContainerColor = ChampagneGold,
                            activeContentColor = ObsidianBlack,
                            inactiveContainerColor = VelvetSurface,
                            inactiveContentColor = StoneGray,
                        ),
                        modifier = Modifier.testTag(if (idx == 0) "auth_tab_signin" else "auth_tab_signup"),
                    ) {
                        Text(label)
                    }
                }
            }
        }

        if (authError != null) {
            item { AuthErrorBanner(message = authError) }
        }

        item {
            if (isSignUp) {
                SignUpForm(
                    onSignUp = onSignUp,
                    onClearError = onClearError,
                    onOpenPrivacy = onOpenPrivacy,
                )
            } else {
                SignInForm(
                    onSignInPassword = { id, pw -> onSignInPassword(id, pw, false) },
                    onSignInOtp = onSignInOtp,
                    onClearError = onClearError,
                )
            }
        }

        item {
            Spacer(modifier = Modifier.height(4.dp))
            EditorialDivider(modifier = Modifier.padding(horizontal = 0.dp))
            Spacer(modifier = Modifier.height(10.dp))
            Surface(
                color = VelvetSurface,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(0.75.dp, HairlineBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenAdminLogin(true) }
                    .testTag("open_admin_login_button"),
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Outlined.AdminPanelSettings,
                            contentDescription = "Admin Staff Sign In",
                            tint = CrimsonRestricted,
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                "Admin Staff Sign In",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = WarmIvory,
                            )
                            Text(
                                "Restricted access for platform & compliance administrators",
                                style = MaterialTheme.typography.labelSmall,
                                color = StoneGray,
                            )
                        }
                    }
                    Icon(
                        imageVector = Icons.Outlined.Lock,
                        contentDescription = null,
                        tint = StoneGray,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun SignInForm(
    onSignInPassword: (String, String) -> Unit,
    onSignInOtp: (String, String) -> Unit,
    onClearError: () -> Unit,
) {
    var useOtp by remember { mutableStateOf(false) }
    var identifier by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var otpCode by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }

    Surface(
        color = VelvetSurface,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(0.85.dp, HairlineBorder),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = {
                        useOtp = false
                        onClearError()
                    },
                    border = BorderStroke(1.dp, if (!useOtp) ChampagneGold else HairlineBorder),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Text("Password", color = if (!useOtp) SoftGold else StoneGray)
                }
                OutlinedButton(
                    onClick = {
                        useOtp = true
                        onClearError()
                    },
                    border = BorderStroke(1.dp, if (useOtp) ChampagneGold else HairlineBorder),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Text("Demo OTP", color = if (useOtp) SoftGold else StoneGray)
                }
            }

            OutlinedTextField(
                value = identifier,
                onValueChange = {
                    identifier = it
                    onClearError()
                },
                label = { Text("Email or +91 Mobile") },
                singleLine = true,
                colors = dialogFieldColors(),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("signin_identifier_input"),
            )

            if (!useOtp) {
                OutlinedTextField(
                    value = password,
                    onValueChange = {
                        password = it
                        onClearError()
                    },
                    label = { Text("Password") },
                    singleLine = true,
                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        IconButton(onClick = { passwordVisible = !passwordVisible }) {
                            Icon(
                                imageVector = if (passwordVisible) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                                contentDescription = if (passwordVisible) "Hide password" else "Show password",
                                tint = StoneGray,
                            )
                        }
                    },
                    colors = dialogFieldColors(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("signin_password_input"),
                )
            } else {
                OutlinedTextField(
                    value = otpCode,
                    onValueChange = {
                        otpCode = it.filter(Char::isDigit).take(6)
                        onClearError()
                    },
                    label = { Text("6-Digit Demo OTP (e.g. 428910)") },
                    singleLine = true,
                    colors = dialogFieldColors(),
                    modifier = Modifier.fillMaxWidth(),
                )
                Text(
                    "Note: Admin accounts cannot sign in via OTP.",
                    style = MaterialTheme.typography.labelSmall,
                    color = StoneGray,
                )
            }

            Button(
                onClick = {
                    if (useOtp) onSignInOtp(identifier, otpCode) else onSignInPassword(identifier, password)
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = ChampagneGold,
                    contentColor = ObsidianBlack,
                ),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("signin_submit_button"),
            ) {
                Text(
                    text = if (useOtp) "Verify OTP & Sign In" else "Sign In",
                    fontWeight = FontWeight.Bold,
                )
            }

            DemoModeBanner(
                text = "Local Demo Accounts (tap to autofill credentials):",
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = {
                        useOtp = false
                        identifier = "aarav.reddy@example.in"
                        password = "Member@2026"
                        onClearError()
                    },
                    border = BorderStroke(1.dp, SubtleGoldBorder),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.weight(1f).testTag("autofill_member_demo"),
                ) {
                    Icon(Icons.Outlined.Person, contentDescription = null, tint = SoftGold, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Member", color = SoftGold)
                }
                OutlinedButton(
                    onClick = {
                        useOtp = false
                        identifier = "kavya@dakshinframes.in"
                        password = "Producer@2026"
                        onClearError()
                    },
                    border = BorderStroke(1.dp, SubtleGoldBorder),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.weight(1f).testTag("autofill_producer_demo"),
                ) {
                    Icon(Icons.Outlined.MovieCreation, contentDescription = null, tint = SoftGold, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Producer", color = SoftGold)
                }
            }
        }
    }
}

@Composable
private fun SignUpForm(
    onSignUp: (String, String, String, String, String, String, String) -> Unit,
    onClearError: () -> Unit,
    onOpenPrivacy: () -> Unit,
) {
    var role by remember { mutableStateOf("MEMBER") }
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var mobile by remember { mutableStateOf("") }
    var city by remember { mutableStateOf("Hyderabad") }
    var studioName by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var consentChecked by remember { mutableStateOf(false) }
    var localError by remember { mutableStateOf<String?>(null) }

    Surface(
        color = VelvetSurface,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(0.85.dp, HairlineBorder),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text("ACCOUNT TYPE", style = MaterialTheme.typography.labelSmall, color = ChampagneGold)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = { role = "MEMBER" },
                    border = BorderStroke(1.dp, if (role == "MEMBER") ChampagneGold else HairlineBorder),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(Icons.Outlined.Person, contentDescription = null, tint = if (role == "MEMBER") SoftGold else StoneGray, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Member", color = if (role == "MEMBER") SoftGold else StoneGray)
                }
                OutlinedButton(
                    onClick = { role = "PRODUCER" },
                    border = BorderStroke(1.dp, if (role == "PRODUCER") ChampagneGold else HairlineBorder),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(Icons.Outlined.MovieCreation, contentDescription = null, tint = if (role == "PRODUCER") SoftGold else StoneGray, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Producer", color = if (role == "PRODUCER") SoftGold else StoneGray)
                }
            }

            if (localError != null) {
                AuthErrorBanner(message = localError!!)
            }

            OutlinedTextField(value = name, onValueChange = { name = it; localError = null; onClearError() }, label = { Text("Full Name") }, singleLine = true, colors = dialogFieldColors(), modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = email, onValueChange = { email = it; localError = null; onClearError() }, label = { Text("Email Address") }, singleLine = true, colors = dialogFieldColors(), modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = mobile, onValueChange = { mobile = it; localError = null; onClearError() }, label = { Text("Mobile (+91)") }, singleLine = true, colors = dialogFieldColors(), modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = city, onValueChange = { city = it }, label = { Text("City") }, singleLine = true, colors = dialogFieldColors(), modifier = Modifier.fillMaxWidth())

            if (role == "PRODUCER") {
                OutlinedTextField(
                    value = studioName,
                    onValueChange = { studioName = it },
                    label = { Text("Production House / Banner") },
                    singleLine = true,
                    colors = dialogFieldColors(),
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            OutlinedTextField(
                value = password,
                onValueChange = { password = it; localError = null; onClearError() },
                label = { Text("Password (min 6 chars)") },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                colors = dialogFieldColors(),
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = confirmPassword,
                onValueChange = { confirmPassword = it; localError = null; onClearError() },
                label = { Text("Confirm Password") },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                colors = dialogFieldColors(),
                modifier = Modifier.fillMaxWidth(),
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Checkbox(
                    checked = consentChecked,
                    onCheckedChange = { consentChecked = it; localError = null },
                    colors = CheckboxDefaults.colors(checkedColor = ChampagneGold, checkmarkColor = ObsidianBlack),
                )
                Text(
                    "I accept the Privacy Policy & Terms",
                    style = MaterialTheme.typography.bodySmall,
                    color = WarmIvory,
                    modifier = Modifier.weight(1f),
                )
                TextButton(onClick = onOpenPrivacy) {
                    Text("Read", color = SoftGold)
                }
            }

            Button(
                onClick = {
                    when {
                        password != confirmPassword -> localError = "Passwords do not match."
                        !consentChecked -> localError = "Please accept the Privacy Policy & Terms to continue."
                        else -> onSignUp(name, email, mobile, city, password, role, studioName)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = ObsidianBlack),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("signup_submit_button"),
            ) {
                Text("Create Account", fontWeight = FontWeight.Bold)
            }

            Text(
                "Note: Administrator accounts are provisioned internally and cannot be created via public sign-up.",
                style = MaterialTheme.typography.labelSmall,
                color = StoneGray,
            )
        }
    }
}

@Composable
private fun AdminLoginScreen(
    authError: String?,
    onBack: () -> Unit,
    onClearError: () -> Unit,
    onSignInAdmin: (String, String) -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBlack),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("admin_login_back")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = WarmIvory)
                }
                Text("Back to Member Sign In", style = MaterialTheme.typography.bodySmall, color = StoneGray)
            }
        }

        item {
            Surface(
                color = CrimsonContainer.copy(alpha = 0.35f),
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, CrimsonRestricted.copy(alpha = 0.6f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.Shield, contentDescription = null, tint = CrimsonRestricted, modifier = Modifier.size(22.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        StatusChip(label = "Restricted Admin Portal", tone = ChipTone.CRIMSON)
                    }
                    Text(
                        "Administrator Sign In",
                        style = MaterialTheme.typography.displaySmall,
                        color = WarmIvory,
                    )
                    Text(
                        "Authorized CineSutra administrators only. All login attempts and governance actions are recorded in the immutable audit log.",
                        style = MaterialTheme.typography.bodySmall,
                        color = WarmIvory.copy(alpha = 0.85f),
                    )
                }
            }
        }

        if (authError != null) {
            item { AuthErrorBanner(message = authError) }
        }

        item {
            Surface(
                color = VelvetSurface,
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(0.85.dp, HairlineBorder),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it; onClearError() },
                        label = { Text("Administrator Email") },
                        singleLine = true,
                        colors = dialogFieldColors(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_email_input"),
                    )
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it; onClearError() },
                        label = { Text("Administrator Password") },
                        singleLine = true,
                        visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        trailingIcon = {
                            IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                Icon(
                                    imageVector = if (passwordVisible) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                                    contentDescription = "Toggle password",
                                    tint = StoneGray,
                                )
                            }
                        },
                        colors = dialogFieldColors(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_password_input"),
                    )

                    Button(
                        onClick = { onSignInAdmin(email, password) },
                        colors = ButtonDefaults.buttonColors(containerColor = CrimsonRestricted, contentColor = WarmIvory),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("admin_signin_submit_button"),
                    ) {
                        Icon(Icons.Outlined.Lock, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Authenticate Admin", fontWeight = FontWeight.Bold)
                    }

                    OutlinedButton(
                        onClick = {
                            email = "admin@cinesutra.in"
                            password = "Admin@2026"
                            onClearError()
                        },
                        border = BorderStroke(1.dp, SubtleGoldBorder),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("autofill_admin_demo"),
                    ) {
                        Text("Fill Demo Admin Credentials", color = SoftGold)
                    }

                    Text(
                        "Demo only: admin@cinesutra.in / Admin@2026. In production, enforce MFA & SSO.",
                        style = MaterialTheme.typography.labelSmall,
                        color = StoneGray,
                    )
                }
            }
        }
    }
}

@Composable
private fun AuthErrorBanner(message: String) {
    Surface(
        color = CrimsonContainer,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(0.75.dp, CrimsonRestricted.copy(alpha = 0.6f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Icons.Outlined.ErrorOutline, contentDescription = null, tint = CrimsonRestricted, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(message, style = MaterialTheme.typography.bodySmall, color = WarmIvory)
        }
    }
}
