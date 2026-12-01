package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BusinessCenter
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.BusinessCenter
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.People
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ui.components.SpeedSelectorPill
import com.example.ui.components.formatGameClock
import com.example.ui.components.formatNumberCompact
import com.example.ui.theme.DeepSpaceBg
import com.example.ui.theme.IdolMagenta
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.StarGold
import com.example.ui.theme.StudioCardBorder
import com.example.ui.theme.StudioCardElevated
import com.example.ui.theme.StudioSurface
import com.example.ui.viewmodel.GameUiState
import com.example.ui.viewmodel.GameViewModel

private data class NavDestinationItem(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val mainDestinations = listOf(
    NavDestinationItem("dashboard", "Beranda", Icons.Filled.Home, Icons.Outlined.Home),
    NavDestinationItem("talents", "Talent", Icons.Filled.People, Icons.Outlined.People),
    NavDestinationItem("schedule", "Jadwal", Icons.Filled.CalendarMonth, Icons.Outlined.CalendarMonth),
    NavDestinationItem("agency", "Agensi", Icons.Filled.BusinessCenter, Icons.Outlined.BusinessCenter),
    NavDestinationItem("social", "Sosial", Icons.Filled.Forum, Icons.Outlined.Forum)
)

@Composable
fun MainScreen(viewModel: GameViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: "dashboard"
    val snackbarHostState = remember { SnackbarHostState() }

    var agencySubTab by remember { mutableIntStateOf(0) }
    var socialSubTab by remember { mutableIntStateOf(0) }
    var showProfileDialog by remember { mutableStateOf(false) }
    var showNotificationsDialog by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.snackbarMessage) {
        val msg = uiState.snackbarMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearSnackbar()
        }
    }

    fun navigateTopTab(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    if (uiState.isLoading) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(DeepSpaceBg),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = NeonCyan)
        }
        return
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = DeepSpaceBg,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            AgencyTopHud(
                uiState = uiState,
                onSelectSpeed = viewModel::setSpeedMultiplier,
                onOpenNotifications = {
                    viewModel.markNotificationsRead()
                    showNotificationsDialog = true
                },
                onOpenProfile = { showProfileDialog = true }
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = StudioSurface,
                contentColor = NeonCyan
            ) {
                mainDestinations.forEach { dest ->
                    val selected = currentRoute == dest.route
                    NavigationBarItem(
                        selected = selected,
                        onClick = { navigateTopTab(dest.route) },
                        modifier = Modifier.testTag("nav_${dest.route}"),
                        icon = {
                            Icon(
                                imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                contentDescription = dest.label
                            )
                        },
                        label = {
                            Text(
                                text = dest.label,
                                style = MaterialTheme.typography.labelMedium,
                                maxLines = 1
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = NeonCyan,
                            selectedTextColor = NeonCyan,
                            indicatorColor = NeonCyan.copy(alpha = 0.16f),
                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            NavHost(
                navController = navController,
                startDestination = "dashboard"
            ) {
                composable("dashboard") {
                    DashboardScreen(
                        uiState = uiState,
                        onNavigateTab = ::navigateTopTab,
                        onNavigateAgencySubTab = { sub ->
                            agencySubTab = sub
                            navigateTopTab("agency")
                        },
                        onNavigateSocialSubTab = { sub ->
                            socialSubTab = sub
                            navigateTopTab("social")
                        },
                        onOpenProfile = { showProfileDialog = true },
                        onClaimEventReward = viewModel::claimSeasonalEventReward
                    )
                }
                composable("talents") {
                    TalentsScreen(
                        uiState = uiState,
                        onSelectTalent = viewModel::selectTalent,
                        onTrainTalent = viewModel::trainTalent,
                        onRestTalent = viewModel::restTalent,
                        onSendFanReply = viewModel::sendFanReply
                    )
                }
                composable("schedule") {
                    ScheduleScreen(
                        uiState = uiState,
                        onStartSchedule = viewModel::startScheduleTask,
                        onToggleNotifications = viewModel::toggleNotifications,
                        onSendTestReminder = { viewModel.triggerPushReminder("JADWAL") }
                    )
                }
                composable("agency") {
                    AgencyHubScreen(
                        uiState = uiState,
                        selectedSubTab = agencySubTab,
                        onSelectSubTab = { agencySubTab = it },
                        onGachaPull = viewModel::performGachaPull,
                        onDismissGacha = viewModel::dismissGachaOutcomes,
                        onStartCollab = viewModel::startBrandCollab,
                        onUpgradeFacility = viewModel::upgradeFacility
                    )
                }
                composable("social") {
                    SocialCrewScreen(
                        uiState = uiState,
                        selectedSubTab = socialSubTab,
                        onSelectSubTab = { socialSubTab = it },
                        onUpdateCrewStrategy = viewModel::updateCrewStrategy,
                        onClaimWeeklyChallenge = viewModel::claimWeeklyCrewChallenge,
                        onSendSocialChat = viewModel::sendSocialChat,
                        onTriggerCrewPushNotification = { viewModel.triggerPushReminder("KRU") }
                    )
                }
            }
        }
    }

    if (showProfileDialog) {
        PlayerProfileDialog(
            uiState = uiState,
            onUpdateNames = viewModel::updateProfileNames,
            onClaimAchievement = viewModel::claimAchievement,
            onDismiss = { showProfileDialog = false }
        )
    }

    if (showNotificationsDialog) {
        NotificationsDialog(
            uiState = uiState,
            hasPermission = viewModel.notificationHelper.hasNotificationPermission(),
            onToggleNotifications = viewModel::toggleNotifications,
            onTriggerPushReminder = viewModel::triggerPushReminder,
            onDismiss = { showNotificationsDialog = false }
        )
    }
}

@Composable
private fun AgencyTopHud(
    uiState: GameUiState,
    onSelectSpeed: (Int) -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenProfile: () -> Unit
) {
    val agency = uiState.agency
    Surface(
        color = StudioSurface,
        border = BorderStroke(1.dp, StudioCardBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(onClick = onOpenProfile)
                        .testTag("open_profile_hud_btn")
                        .padding(end = 6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(NeonCyan.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Filled.Person, contentDescription = "Profil Pemain", tint = NeonCyan, modifier = Modifier.size(20.dp))
                    }
                    Column {
                        Text(
                            text = agency.agencyName,
                            style = MaterialTheme.typography.titleSmall,
                            color = Color.White,
                            maxLines = 1
                        )
                        Text(
                            text = formatGameClock(agency.dayCount, agency.minuteOfDay),
                            style = MaterialTheme.typography.labelSmall,
                            color = NeonCyan
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    SpeedSelectorPill(
                        currentSpeed = agency.speedMultiplier,
                        onSelectSpeed = onSelectSpeed
                    )
                    IconButton(
                        onClick = onOpenNotifications,
                        modifier = Modifier.testTag("open_notifications_hud_btn")
                    ) {
                        BadgedBox(
                            badge = {
                                if (uiState.unreadNotificationsCount > 0) {
                                    Badge(containerColor = IdolMagenta) {
                                        Text(uiState.unreadNotificationsCount.toString(), color = Color.White)
                                    }
                                }
                            }
                        ) {
                            Icon(Icons.Filled.Notifications, contentDescription = "Notifikasi", tint = StarGold)
                        }
                    }
                }
            }

            // Currency Pill Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CurrencyPill(
                    icon = Icons.Filled.MonetizationOn,
                    value = "${formatNumberCompact(agency.coins)} Koin",
                    tint = StarGold,
                    modifier = Modifier.weight(1f)
                )
                CurrencyPill(
                    icon = Icons.Filled.Diamond,
                    value = "${agency.gems} Gems",
                    tint = NeonCyan,
                    modifier = Modifier.weight(1f)
                )
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = StudioCardElevated,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Token ${agency.eventTokens}",
                            style = MaterialTheme.typography.labelSmall,
                            color = IdolMagenta,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CurrencyPill(
    icon: ImageVector,
    value: String,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = StudioCardElevated
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(14.dp))
            Spacer(Modifier.width(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.labelSmall,
                color = tint,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
        }
    }
}
