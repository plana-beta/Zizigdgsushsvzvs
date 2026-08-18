package com.example.ui.screens.health

import androidx.compose.foundation.Canvas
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
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MonitorWeight
import androidx.compose.material.icons.filled.Nightlight
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.DailyHealthMetric
import com.example.data.model.UserProfile
import com.example.ui.components.HealthMetricTile
import com.example.ui.components.PlanACard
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
fun HealthBiometricsScreen(
    userProfile: UserProfile,
    latestMetric: DailyHealthMetric?,
    recentMetrics: List<DailyHealthMetric>,
    isSyncing: Boolean,
    syncMessage: String? = null,
    needPermissions: Boolean = false,
    onSyncHealth: () -> Unit,
    onRequestPermissions: () -> Unit = {},
    onDismissMessage: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()

    val hrv = latestMetric?.hrvMs ?: 66
    val restingHr = latestMetric?.restingHr ?: userProfile.restingHrBaseline
    val sleepDuration = latestMetric?.sleepDurationHours ?: 7.8f
    val deepSleep = latestMetric?.deepSleepPercent ?: 24
    val remSleep = latestMetric?.remSleepPercent ?: 22
    val spo2 = latestMetric?.spo2 ?: 98
    val respiration = latestMetric?.respiratoryRate ?: 14.2f
    val weight = latestMetric?.weightKg ?: userProfile.weightKg
    val syncSource = latestMetric?.syncSource ?: "Health Connect"

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundDark)
            .verticalScroll(scrollState)
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        // Screen Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Santé & Biométrie",
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontWeight = FontWeight.Black,
                        color = TextPrimary
                    )
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(if (isSyncing) ElectricCyan else EmeraldGreen)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Source : $syncSource",
                        style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary, fontSize = 11.sp)
                    )
                }
            }

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(SurfaceElevated)
                    .border(1.dp, ElectricCyan.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                    .clickable { onSyncHealth() }
                    .padding(horizontal = 12.dp, vertical = 8.dp)
                    .testTag("health_screen_sync_btn")
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (isSyncing) {
                        CircularProgressIndicator(modifier = Modifier.size(14.dp), color = ElectricCyan, strokeWidth = 2.dp)
                    } else {
                        Icon(Icons.Default.Sync, contentDescription = "Sync", tint = ElectricCyan, modifier = Modifier.size(16.dp))
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isSyncing) "Sync en cours..." else "Synchroniser",
                        style = MaterialTheme.typography.labelSmall.copy(color = TextPrimary, fontWeight = FontWeight.Bold)
                    )
                }
            }
        }

        // Sync feedback / Permission Banner
        if (syncMessage != null) {
            Spacer(modifier = Modifier.height(12.dp))
            PlanACard(
                modifier = Modifier.fillMaxWidth(),
                backgroundColor = if (needPermissions) PowerPurple.copy(alpha = 0.15f) else EmeraldGreen.copy(alpha = 0.15f),
                borderColor = if (needPermissions) PowerPurple else EmeraldGreen
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (needPermissions) Icons.Default.Info else Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = if (needPermissions) PowerPurple else EmeraldGreen,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = syncMessage,
                            style = MaterialTheme.typography.bodySmall.copy(color = TextPrimary, fontWeight = FontWeight.Medium)
                        )
                    }
                    if (needPermissions) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = { onRequestPermissions() },
                            colors = ButtonDefaults.buttonColors(containerColor = PowerPurple),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.testTag("grant_health_permissions_btn")
                        ) {
                            Text("Autoriser", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
                        }
                    } else {
                        IconButton(
                            onClick = { onDismissMessage() },
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(Icons.Default.Close, contentDescription = "Dismiss", tint = TextMuted, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Key Biometric Tiles Grid
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            HealthMetricTile(
                title = "VFC (HRV / rMSSD)",
                value = "$hrv",
                unit = "ms",
                subtitle = "Ref: 65 ms (Sain)",
                accentColor = ElectricCyan,
                icon = Icons.Default.Favorite,
                modifier = Modifier.weight(1f)
            )
            HealthMetricTile(
                title = "FC au Repos",
                value = "$restingHr",
                unit = "bpm",
                subtitle = "Base athlète: ${userProfile.restingHrBaseline}",
                accentColor = EmeraldGreen,
                icon = Icons.Default.Favorite,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            HealthMetricTile(
                title = "Sommeil Total",
                value = "${"%.1f".format(sleepDuration)}",
                unit = "h",
                subtitle = "$deepSleep% Profond • $remSleep% REM",
                accentColor = PowerPurple,
                icon = Icons.Default.Nightlight,
                modifier = Modifier.weight(1f)
            )
            HealthMetricTile(
                title = "Poids Athlète",
                value = "${"%.1f".format(weight)}",
                unit = "kg",
                subtitle = "Ratio: ${"%.2f".format(userProfile.ftpWatts / weight)} W/kg",
                accentColor = NeonLime,
                icon = Icons.Default.MonitorWeight,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // HRV 7-Day Trend Chart
        SectionHeader(
            title = "Tendance VFC (HRV 7 Jours)",
            subtitle = "Activité du système nerveux parasympathique",
            badgeText = "Baseline 65ms",
            badgeColor = ElectricCyan
        )

        PlanACard(modifier = Modifier.fillMaxWidth()) {
            Column {
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(130.dp)
                        .background(SurfaceElevated, RoundedCornerShape(12.dp))
                        .padding(12.dp)
                ) {
                    val w = size.width
                    val h = size.height

                    val hrvData = recentMetrics.take(7).reversed().map { it.hrvMs.toFloat() }
                    val points = if (hrvData.size >= 2) hrvData else listOf(62f, 65f, 68f, 54f, 66f, 70f, 66f)

                    val maxHrv = (points.maxOrNull() ?: 80f).coerceAtLeast(80f)
                    val minHrv = (points.minOrNull() ?: 40f).coerceAtMost(40f)
                    val stepX = if (points.size > 1) w / (points.size - 1) else w

                    // Draw baseline line at 65ms
                    val baseRatio = ((65f - minHrv) / (maxHrv - minHrv)).coerceIn(0f, 1f)
                    val baseY = h - (baseRatio * (h * 0.8f))
                    drawLine(
                        color = SurfaceCardBorder,
                        start = Offset(0f, baseY),
                        end = Offset(w, baseY),
                        strokeWidth = 1.dp.toPx()
                    )

                    val path = Path()
                    points.forEachIndexed { i, value ->
                        val x = i * stepX
                        val ratio = ((value - minHrv) / (maxHrv - minHrv)).coerceIn(0f, 1f)
                        val y = h - (ratio * (h * 0.8f))
                        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)

                        drawCircle(
                            color = ElectricCyan,
                            radius = 4.dp.toPx(),
                            center = Offset(x, y)
                        )
                    }

                    drawPath(
                        path = path,
                        color = ElectricCyan,
                        style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("J-7", style = MaterialTheme.typography.labelSmall.copy(color = TextMuted))
                    Text("J-5", style = MaterialTheme.typography.labelSmall.copy(color = TextMuted))
                    Text("J-3", style = MaterialTheme.typography.labelSmall.copy(color = TextMuted))
                    Text("Aujourd'hui", style = MaterialTheme.typography.labelSmall.copy(color = ElectricCyan, fontWeight = FontWeight.Bold))
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Sleep Stages Breakdown
        SectionHeader(
            title = "Architecture du Sommeil",
            subtitle = "Score de récupération nocturne",
            badgeText = "${"%.1f".format(sleepDuration)} Heures",
            badgeColor = PowerPurple
        )

        PlanACard(modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SleepStageRow(name = "Sommeil Profond (Régénération musculaire)", percent = deepSleep, color = PowerPurple)
                SleepStageRow(name = "Sommeil Paradoxal / REM (Cognitif & Mémorisation)", percent = remSleep, color = ElectricCyan)
                SleepStageRow(name = "Sommeil Léger", percent = (100 - deepSleep - remSleep - 6).coerceAtLeast(0), color = SunsetOrange)
                SleepStageRow(name = "Temps Éveillé / Micro-réveils", percent = 6, color = Color(0xFF64748B))
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Secondary Biometrics (SpO2, Respiration, Blood Oxygen)
        SectionHeader(title = "Métriques d'Oxygénation & Respiration")

        PlanACard(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.Air, contentDescription = null, tint = ElectricCyan)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = "Fréquence Resp.", style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary))
                    Text(text = "${"%.1f".format(respiration)} rpm", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = TextPrimary))
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.WaterDrop, contentDescription = null, tint = EmeraldGreen)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = "Saturation SpO2", style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary))
                    Text(text = "$spo2%", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = TextPrimary))
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Health Permissions Assurance Card
        PlanACard(
            modifier = Modifier.fillMaxWidth(),
            backgroundColor = SurfaceElevated
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(EmeraldGreen.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Security, contentDescription = null, tint = EmeraldGreen, modifier = Modifier.size(20.dp))
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "Confidentialité & Santé Native",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = TextPrimary)
                    )
                    Text(
                        text = "Données synchronisées directement via l'API Android Health Connect sécurisée de Google. Stockage chiffré sur l'appareil (Room Database).",
                        style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary, fontSize = 11.sp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun SleepStageRow(
    name: String,
    percent: Int,
    color: Color
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = name, style = MaterialTheme.typography.bodySmall.copy(color = TextPrimary, fontSize = 12.sp))
            Text(text = "$percent%", style = MaterialTheme.typography.bodySmall.copy(color = color, fontWeight = FontWeight.Bold))
        }
        Spacer(modifier = Modifier.height(3.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(SurfaceElevated)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth((percent / 100f).coerceIn(0f, 1f))
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(color)
            )
        }
    }
}
