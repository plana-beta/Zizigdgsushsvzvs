package com.example.ui.screens.today

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DirectionsBike
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Nightlight
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.DailyHealthMetric
import com.example.data.model.FitnessFatigueMetrics
import com.example.data.model.TrainingPlanWorkout
import com.example.data.model.UserProfile
import com.example.ui.components.DailyCheckInDialog
import com.example.ui.components.HealthMetricTile
import com.example.ui.components.PlanACard
import com.example.ui.components.ReadinessGauge
import com.example.ui.components.SectionHeader
import com.example.ui.theme.BackgroundDark
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.NeonLime
import com.example.ui.theme.PowerPurple
import com.example.ui.theme.SunsetOrange
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceCardBorder
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun TodayCoachScreen(
    userProfile: UserProfile,
    latestHealthMetric: DailyHealthMetric?,
    todayWorkout: TrainingPlanWorkout?,
    latestLoad: FitnessFatigueMetrics?,
    coachAdvice: String,
    isSyncing: Boolean,
    onSyncHealthConnect: () -> Unit,
    onToggleWorkout: (TrainingPlanWorkout) -> Unit,
    onSaveCheckIn: (rpe: Int, fatigue: Int, motivation: Int, soreness: Int) -> Unit,
    onNavigateToActivities: () -> Unit,
    onNavigateToLoad: () -> Unit,
    onOpenProfileSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showCheckInDialog by remember { mutableStateOf(false) }

    val readinessScore = latestHealthMetric?.readinessScore ?: 84
    val readinessState = latestHealthMetric?.readinessState ?: "Excellente Récupération"
    val hrv = latestHealthMetric?.hrvMs ?: 66
    val restingHr = latestHealthMetric?.restingHr ?: userProfile.restingHrBaseline
    val sleepHours = latestHealthMetric?.sleepDurationHours ?: 7.8f
    val tsb = latestLoad?.tsb ?: 2.5f

    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundDark)
            .verticalScroll(scrollState)
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        // Athlete Header Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = userProfile.name,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Black,
                            color = TextPrimary
                        )
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(ElectricCyan.copy(alpha = 0.2f))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "${userProfile.ftpWatts} W FTP",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = ElectricCyan,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                }
                Text(
                    text = userProfile.currentGoal,
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = TextSecondary,
                        fontSize = 11.sp
                    ),
                    maxLines = 1
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Sync with Health Connect Button
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(SurfaceCard)
                        .border(1.dp, SurfaceCardBorder, RoundedCornerShape(12.dp))
                        .clickable { onSyncHealthConnect() }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                        .testTag("health_connect_sync_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (isSyncing) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(14.dp),
                                color = ElectricCyan,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.Sync,
                                contentDescription = "Health Connect Sync",
                                tint = ElectricCyan,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isSyncing) "Sync..." else "Health Connect",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = TextPrimary,
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                    }
                }

                // Profile / Settings Button
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(SurfaceCard)
                        .border(1.dp, SurfaceCardBorder, RoundedCornerShape(12.dp))
                        .clickable { onOpenProfileSettings() }
                        .padding(8.dp)
                        .testTag("profile_settings_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Settings,
                        contentDescription = "Paramètres Profil",
                        tint = TextSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Hero Readiness Card
        PlanACard(
            modifier = Modifier.fillMaxWidth(),
            glowAccent = ElectricCyan
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                ReadinessGauge(
                    score = readinessScore,
                    stateText = readinessState
                )

                Spacer(modifier = Modifier.height(16.dp))

                // 4 quick biometric tiles
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    MiniStatItem(
                        label = "VFC (HRV)",
                        value = "$hrv",
                        unit = "ms",
                        color = ElectricCyan,
                        subText = "Ref: 65 ms"
                    )
                    MiniStatItem(
                        label = "FC Repos",
                        value = "$restingHr",
                        unit = "bpm",
                        color = EmeraldGreen,
                        subText = "Base: ${userProfile.restingHrBaseline}"
                    )
                    MiniStatItem(
                        label = "Sommeil",
                        value = "${"%.1f".format(sleepHours)}",
                        unit = "h",
                        color = PowerPurple,
                        subText = "24% Profond"
                    )
                    MiniStatItem(
                        label = "Forme (TSB)",
                        value = "${if (tsb >= 0) "+${"%.1f".format(tsb)}" else "%.1f".format(tsb)}",
                        unit = "",
                        color = if (tsb >= 0) EmeraldGreen else SunsetOrange,
                        subText = "Banister"
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // AI Coach Guidance Box
        PlanACard(
            modifier = Modifier.fillMaxWidth(),
            backgroundColor = SurfaceElevated,
            glowAccent = NeonLime
        ) {
            Row(verticalAlignment = Alignment.Top) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(NeonLime.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = "Coach IA",
                        tint = NeonLime,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "CONSEIL DU COACH PLAN A",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = NeonLime,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.sp
                        )
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = coachAdvice,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = TextPrimary,
                            lineHeight = 20.sp
                        )
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Today's Scheduled Workout
        SectionHeader(
            title = "Séance Prévue Aujourd'hui",
            subtitle = "Adaptée à ta charge et disponibilité",
            badgeText = if (todayWorkout?.completed == true) "Terminée" else "À réaliser",
            badgeColor = if (todayWorkout?.completed == true) EmeraldGreen else ElectricCyan
        )

        if (todayWorkout != null) {
            PlanACard(
                modifier = Modifier.fillMaxWidth(),
                glowAccent = if (todayWorkout.completed) EmeraldGreen else null
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = todayWorkout.title,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary
                                )
                            )
                            Text(
                                text = "${todayWorkout.workoutType} • ${todayWorkout.targetDurationMinutes} min • ${todayWorkout.targetTss} TSS",
                                style = MaterialTheme.typography.bodySmall.copy(color = ElectricCyan)
                            )
                        }

                        IconButton(
                            onClick = { onToggleWorkout(todayWorkout) },
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(if (todayWorkout.completed) EmeraldGreen else SurfaceElevated)
                                .testTag("toggle_workout_status_button")
                        ) {
                            Icon(
                                imageVector = if (todayWorkout.completed) Icons.Default.Check else Icons.Default.DirectionsBike,
                                contentDescription = "Statut séance",
                                tint = if (todayWorkout.completed) BackgroundDark else TextSecondary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = todayWorkout.description,
                        style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Target Watts & Cadence pills
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        PillMetric(
                            icon = Icons.Default.Bolt,
                            label = "Cible Puissance",
                            value = "${todayWorkout.targetWattsMin} - ${todayWorkout.targetWattsMax} W",
                            color = NeonLime
                        )
                        PillMetric(
                            icon = Icons.Default.Speed,
                            label = "Cadence",
                            value = "${todayWorkout.targetCadence} rpm",
                            color = ElectricCyan
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Check-in Button Banner
        Button(
            onClick = { showCheckInDialog = true },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("open_checkin_dialog_button"),
            colors = ButtonDefaults.buttonColors(containerColor = SurfaceElevated),
            border = androidx.compose.foundation.BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.6f)),
            shape = RoundedCornerShape(14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.TrendingUp, contentDescription = null, tint = ElectricCyan)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Bilan Subjectif : RPE, Fatigue & Courbatures",
                    style = MaterialTheme.typography.labelLarge.copy(
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }

    if (showCheckInDialog) {
        DailyCheckInDialog(
            onDismiss = { showCheckInDialog = false },
            onSubmit = { r, f, m, s ->
                onSaveCheckIn(r, f, m, s)
            }
        )
    }
}

@Composable
private fun MiniStatItem(
    label: String,
    value: String,
    unit: String,
    color: Color,
    subText: String
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(SurfaceElevated)
            .padding(horizontal = 10.dp, vertical = 8.dp)
    ) {
        Text(text = label, style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary, fontSize = 10.sp))
        Row(verticalAlignment = Alignment.Bottom) {
            Text(text = value, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black, color = TextPrimary))
            if (unit.isNotEmpty()) {
                Spacer(modifier = Modifier.width(2.dp))
                Text(text = unit, style = MaterialTheme.typography.labelSmall.copy(color = color, fontWeight = FontWeight.Bold))
            }
        }
        Text(text = subText, style = MaterialTheme.typography.labelSmall.copy(color = TextMuted, fontSize = 9.sp))
    }
}

@Composable
private fun PillMetric(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String,
    color: Color
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(SurfaceElevated)
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(14.dp))
        Spacer(modifier = Modifier.width(4.dp))
        Text(text = "$label : ", style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary, fontSize = 11.sp))
        Text(text = value, style = MaterialTheme.typography.labelSmall.copy(color = color, fontWeight = FontWeight.Bold, fontSize = 11.sp))
    }
}
