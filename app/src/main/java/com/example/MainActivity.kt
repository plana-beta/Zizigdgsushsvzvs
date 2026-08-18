package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.health.connect.client.PermissionController
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.DirectionsBike
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Landscape
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.ActivityRecord
import com.example.ui.screens.activities.ActivitiesScreen
import com.example.ui.screens.activities.ActivityDetailScreen
import com.example.ui.screens.garage.GarageScreen
import com.example.ui.screens.health.HealthBiometricsScreen
import com.example.ui.screens.load.TrainingLoadScreen
import com.example.ui.screens.onboarding.OnboardingScreen
import com.example.ui.screens.today.TodayCoachScreen
import com.example.ui.screens.wrapped.WrappedScreen
import com.example.ui.theme.BackgroundDark
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.NeonLime
import com.example.ui.theme.PowerPurple
import com.example.ui.theme.SunsetOrange
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceCardBorder
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.PlanAViewModel

enum class PlanANavDestination(
    val route: String,
    val title: String,
    val icon: ImageVector
) {
    TODAY("today", "Aujourd'hui", Icons.Default.Home),
    LOAD("load", "Charge", Icons.Default.TrendingUp),
    ACTIVITIES("activities", "Activités", Icons.Default.DirectionsBike),
    HEALTH("health", "Santé", Icons.Default.Favorite),
    GARAGE("garage", "Garage", Icons.Default.Build),
    WRAPPED("wrapped", "Saison", Icons.Default.AutoAwesome)
}

class MainActivity : ComponentActivity() {

    private val viewModel: PlanAViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                PlanAMainApp(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun PlanAMainApp(
    viewModel: PlanAViewModel,
    modifier: Modifier = Modifier
) {
    val userProfile by viewModel.userProfile.collectAsStateWithLifecycle()
    val activities by viewModel.activities.collectAsStateWithLifecycle()
    val selectedActivity by viewModel.selectedActivity.collectAsStateWithLifecycle()
    val latestHealthMetric by viewModel.latestHealthMetric.collectAsStateWithLifecycle()
    val allHealthMetrics by viewModel.allHealthMetrics.collectAsStateWithLifecycle()
    val gearList by viewModel.gearList.collectAsStateWithLifecycle()
    val workouts by viewModel.workouts.collectAsStateWithLifecycle()
    val loadMetrics by viewModel.loadMetrics.collectAsStateWithLifecycle()
    val powerZones by viewModel.powerZones.collectAsStateWithLifecycle()
    val heartRateZones by viewModel.heartRateZones.collectAsStateWithLifecycle()
    val coachAdvice by viewModel.coachAdvice.collectAsStateWithLifecycle()
    val isSyncing by viewModel.isSyncingHealth.collectAsStateWithLifecycle()
    val syncMessage by viewModel.syncMessage.collectAsStateWithLifecycle()
    val needPermissions by viewModel.needHealthPermissions.collectAsStateWithLifecycle()

    val healthPermissionsLauncher = rememberLauncherForActivityResult(
        contract = PermissionController.createRequestPermissionResultContract()
    ) { granted ->
        if (granted.isNotEmpty()) {
            viewModel.onPermissionsGranted()
        }
    }

    var currentTab by remember { mutableStateOf(PlanANavDestination.TODAY) }
    var isOnboardingMode by remember { mutableStateOf(false) }

    // If onboarding not completed, trigger onboarding flow
    if (!userProfile.isOnboardingCompleted || isOnboardingMode) {
        OnboardingScreen(
            currentProfile = userProfile,
            onComplete = { updated ->
                viewModel.saveUserProfile(updated)
                isOnboardingMode = false
            }
        )
        return
    }

    // Detail Screen overlay
    if (selectedActivity != null) {
        val currentAct = selectedActivity!!
        val attachedGear = gearList.find { it.id == currentAct.gearId }
        ActivityDetailScreen(
            activity = currentAct,
            gearItem = attachedGear,
            onBack = { viewModel.selectActivity(null) }
        )
        return
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = BackgroundDark,
        bottomBar = {
            NavigationBar(
                containerColor = SurfaceCard,
                contentColor = TextPrimary,
                tonalElevation = 8.dp
            ) {
                PlanANavDestination.entries.forEach { dest ->
                    val isSelected = currentTab == dest
                    val selectedColor = when (dest) {
                        PlanANavDestination.TODAY -> ElectricCyan
                        PlanANavDestination.LOAD -> EmeraldGreen
                        PlanANavDestination.ACTIVITIES -> NeonLime
                        PlanANavDestination.HEALTH -> ElectricCyan
                        PlanANavDestination.GARAGE -> SunsetOrange
                        PlanANavDestination.WRAPPED -> PowerPurple
                    }

                    NavigationBarItem(
                        selected = isSelected,
                        onClick = { currentTab = dest },
                        icon = {
                            Icon(
                                imageVector = dest.icon,
                                contentDescription = dest.title,
                                modifier = Modifier.size(20.dp),
                                tint = if (isSelected) selectedColor else TextMuted
                            )
                        },
                        label = {
                            Text(
                                text = dest.title,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 10.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isSelected) selectedColor else TextMuted
                                )
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            indicatorColor = selectedColor.copy(alpha = 0.15f)
                        ),
                        modifier = Modifier.testTag("nav_tab_${dest.route}")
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
            when (currentTab) {
                PlanANavDestination.TODAY -> {
                    TodayCoachScreen(
                        userProfile = userProfile,
                        latestHealthMetric = latestHealthMetric,
                        todayWorkout = workouts.firstOrNull { !it.completed } ?: workouts.firstOrNull(),
                        latestLoad = loadMetrics.lastOrNull(),
                        coachAdvice = coachAdvice,
                        isSyncing = isSyncing,
                        onSyncHealthConnect = {
                            viewModel.syncHealthConnect(
                                onNeedPermissions = {
                                    healthPermissionsLauncher.launch(viewModel.healthConnectManager.permissions)
                                }
                            )
                        },
                        onToggleWorkout = { viewModel.toggleWorkout(it) },
                        onSaveCheckIn = { r, f, m, s -> viewModel.logDailyCheckIn(r, f, m, s) },
                        onNavigateToActivities = { currentTab = PlanANavDestination.ACTIVITIES },
                        onNavigateToLoad = { currentTab = PlanANavDestination.LOAD },
                        onOpenProfileSettings = { isOnboardingMode = true }
                    )
                }
                PlanANavDestination.LOAD -> {
                    TrainingLoadScreen(
                        userProfile = userProfile,
                        loadMetrics = loadMetrics,
                        powerZones = powerZones,
                        heartRateZones = heartRateZones
                    )
                }
                PlanANavDestination.ACTIVITIES -> {
                    ActivitiesScreen(
                        activities = activities,
                        userFtp = userProfile.ftpWatts,
                        onSelectActivity = { viewModel.selectActivity(it) },
                        onManualAddActivity = { viewModel.addActivity(it) },
                        onImportFitOrGpx = { file, sport -> viewModel.importFitOrGpx(file, sport) }
                    )
                }
                PlanANavDestination.HEALTH -> {
                    HealthBiometricsScreen(
                        userProfile = userProfile,
                        latestMetric = latestHealthMetric,
                        recentMetrics = allHealthMetrics,
                        isSyncing = isSyncing,
                        syncMessage = syncMessage,
                        needPermissions = needPermissions,
                        onSyncHealth = {
                            viewModel.syncHealthConnect(
                                onNeedPermissions = {
                                    healthPermissionsLauncher.launch(viewModel.healthConnectManager.permissions)
                                }
                            )
                        },
                        onRequestPermissions = {
                            healthPermissionsLauncher.launch(viewModel.healthConnectManager.permissions)
                        },
                        onDismissMessage = { viewModel.clearSyncMessage() }
                    )
                }
                PlanANavDestination.GARAGE -> {
                    GarageScreen(
                        userProfile = userProfile,
                        gearList = gearList,
                        onAddGear = { viewModel.addGear(it) }
                    )
                }
                PlanANavDestination.WRAPPED -> {
                    WrappedScreen(
                        userProfile = userProfile,
                        wrapped = viewModel.wrappedReport
                    )
                }
            }
        }
    }
}
