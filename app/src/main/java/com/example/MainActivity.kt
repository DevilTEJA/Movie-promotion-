package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CardMembership
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Workspaces
import androidx.compose.material.icons.outlined.CardMembership
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Workspaces
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.CineSutraRepository
import com.example.data.local.CineSutraDatabase
import com.example.data.local.MovieEntity
import com.example.ui.CineSutraViewModel
import com.example.ui.screens.ExploreScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MemberHubScreen
import com.example.ui.screens.MembershipPlansScreen
import com.example.ui.screens.MovieDetailScreen
import com.example.ui.screens.NotificationsDialog
import com.example.ui.screens.PlatformInfoDialog
import com.example.ui.screens.ProjectsFundingScreen
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CineSutraTheme
import com.example.ui.theme.DeepGoldContainer
import com.example.ui.theme.MidnightCharcoal
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.SoftGold
import com.example.ui.theme.StoneGray
import com.example.ui.theme.WarmIvory

enum class CineTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
) {
    HOME("home", "Home", Icons.Filled.Home, Icons.Outlined.Home),
    EXPLORE("explore", "Movies", Icons.Filled.Explore, Icons.Outlined.Explore),
    PROJECTS("projects", "Projects", Icons.Filled.Workspaces, Icons.Outlined.Workspaces),
    PLANS("plans", "Plans", Icons.Filled.CardMembership, Icons.Outlined.CardMembership),
    HUB("hub", "My Hub", Icons.Filled.Person, Icons.Outlined.Person),
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
        )

        val db = CineSutraDatabase.getInstance(applicationContext)
        val repository = CineSutraRepository(db.cineSutraDao())

        setContent {
            CineSutraTheme {
                val viewModel: CineSutraViewModel = viewModel(
                    factory = CineSutraViewModel.Factory(repository)
                )
                CineSutraApp(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun CineSutraApp(viewModel: CineSutraViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    var activeTab by remember { mutableStateOf(CineTab.HOME) }
    var selectedMovieId by remember { mutableStateOf<String?>(null) }
    var showNotifications by remember { mutableStateOf(false) }
    var infoSheetTopic by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        viewModel.toastMessage.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    val selectedMovie: MovieEntity? = selectedMovieId?.let { id ->
        state.movies.firstOrNull { it.id == id }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack)
    ) {
        val useRail = maxWidth >= 840.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = ObsidianBlack,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                if (!useRail && selectedMovie == null) {
                    NavigationBar(
                        containerColor = MidnightCharcoal,
                        tonalElevation = 0.dp,
                        windowInsets = WindowInsets.navigationBars,
                    ) {
                        CineTab.entries.forEach { tab ->
                            val selected = activeTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { activeTab = tab },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label,
                                    )
                                },
                                label = { Text(tab.label, maxLines = 1) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = SoftGold,
                                    selectedTextColor = ChampagneGold,
                                    indicatorColor = DeepGoldContainer,
                                    unselectedIconColor = StoneGray,
                                    unselectedTextColor = StoneGray,
                                ),
                                modifier = Modifier.testTag("nav_${tab.route}"),
                            )
                        }
                    }
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail && selectedMovie == null) {
                    NavigationRail(
                        containerColor = MidnightCharcoal,
                        modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars),
                    ) {
                        CineTab.entries.forEach { tab ->
                            val selected = activeTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { activeTab = tab },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label,
                                    )
                                },
                                label = { Text(tab.label) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = SoftGold,
                                    selectedTextColor = ChampagneGold,
                                    indicatorColor = DeepGoldContainer,
                                    unselectedIconColor = StoneGray,
                                    unselectedTextColor = StoneGray,
                                ),
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize(),
                    contentAlignment = Alignment.TopCenter,
                ) {
                    val contentModifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 980.dp)

                    if (selectedMovie != null) {
                        MovieDetailScreen(
                            movie = selectedMovie,
                            updates = state.movieUpdates.filter { it.movieId == selectedMovie.id },
                            relatedMovies = state.approvedMovies.filter { it.id != selectedMovie.id }.take(5),
                            onBack = { selectedMovieId = null },
                            onToggleSave = { viewModel.toggleSaveMovie(selectedMovie) },
                            onOpenPlans = {
                                selectedMovieId = null
                                activeTab = CineTab.PLANS
                            },
                            onOpenMovie = { selectedMovieId = it.id },
                            modifier = contentModifier,
                        )
                    } else {
                        when (activeTab) {
                            CineTab.HOME -> HomeScreen(
                                state = state,
                                onExploreClick = { activeTab = CineTab.EXPLORE },
                                onPlansClick = { activeTab = CineTab.PLANS },
                                onProjectsClick = { activeTab = CineTab.PROJECTS },
                                onMovieClick = { selectedMovieId = it.id },
                                onNotificationsClick = { showNotifications = true },
                                onOpenInfoSheet = { infoSheetTopic = it },
                                onOpenAdminPortal = {
                                    viewModel.openAdminLogin(true)
                                    activeTab = CineTab.HUB
                                },
                                modifier = contentModifier,
                            )
                            CineTab.EXPLORE -> ExploreScreen(
                                state = state,
                                onSearchChange = viewModel::setSearchQuery,
                                onLanguageSelect = viewModel::setLanguageFilter,
                                onStatusSelect = viewModel::setStatusFilter,
                                onClearFilters = viewModel::clearExploreFilters,
                                onMovieClick = { selectedMovieId = it.id },
                                onToggleSave = viewModel::toggleSaveMovie,
                                onNotificationsClick = { showNotifications = true },
                                modifier = contentModifier,
                            )
                            CineTab.PROJECTS -> ProjectsFundingScreen(
                                state = state,
                                onFilterSelect = viewModel::setSupportFilter,
                                onPledgeSupport = viewModel::pledgeSupport,
                                onNotificationsClick = { showNotifications = true },
                                modifier = contentModifier,
                            )
                            CineTab.PLANS -> MembershipPlansScreen(
                                state = state,
                                onToggleComparison = viewModel::toggleComparisonTable,
                                onPurchasePlan = viewModel::purchaseMembership,
                                onNotificationsClick = { showNotifications = true },
                                onOpenTermsSheet = { infoSheetTopic = "Refund" },
                                modifier = contentModifier,
                            )
                            CineTab.HUB -> MemberHubScreen(
                                state = state,
                                onClearAuthError = viewModel::clearAuthError,
                                onOpenAdminLogin = viewModel::openAdminLogin,
                                onSignInPassword = viewModel::signInWithPassword,
                                onSignUpAccount = viewModel::signUpAccount,
                                onSignInOtp = viewModel::signInDemoOtp,
                                onSignOut = viewModel::signOut,
                                onUpgradePlanClick = { activeTab = CineTab.PLANS },
                                onMovieClick = { selectedMovieId = it.id },
                                onToggleEvent = viewModel::toggleEventBooking,
                                onRequestRefund = viewModel::requestRefund,
                                onUpdateProfile = viewModel::updateProfile,
                                onUpdateNotifPrefs = viewModel::updateNotificationPrefs,
                                onSubmitTicket = viewModel::submitTicket,
                                onCreateProducerProject = viewModel::createProducerProject,
                                onCreatePromoCampaign = viewModel::createPromoCampaign,
                                onPublishMovieUpdate = viewModel::publishMovieUpdate,
                                onAdminApproveMovie = viewModel::updateMovieApproval,
                                onAdminCampaignStatus = viewModel::updateCampaignStatus,
                                onAdminUpdatePlan = viewModel::updatePlan,
                                onNotificationsClick = { showNotifications = true },
                                onOpenInfoSheet = { infoSheetTopic = it },
                                modifier = contentModifier,
                            )
                        }
                    }
                }
            }
        }
    }

    if (showNotifications) {
        NotificationsDialog(
            notifications = state.notifications,
            onMarkAllRead = viewModel::markAllNotificationsRead,
            onDismiss = { showNotifications = false },
        )
    }

    infoSheetTopic?.let { topic ->
        PlatformInfoDialog(
            topic = topic,
            onDismiss = { infoSheetTopic = null },
        )
    }
}
