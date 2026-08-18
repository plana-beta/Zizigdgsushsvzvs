package com.example.ui.screens.load

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.FitnessFatigueMetrics
import com.example.data.model.UserProfile
import com.example.engine.HeartRateZone
import com.example.engine.PowerZone
import com.example.ui.components.LoadMetricsChart
import com.example.ui.components.PlanACard
import com.example.ui.components.PowerZonesList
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
fun TrainingLoadScreen(
    userProfile: UserProfile,
    loadMetrics: List<FitnessFatigueMetrics>,
    powerZones: List<PowerZone>,
    heartRateZones: List<HeartRateZone>,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()
    val latest = loadMetrics.lastOrNull()
    val ctl = latest?.ctl ?: 68f
    val atl = latest?.atl ?: 65f
    val tsb = latest?.tsb ?: 3f
    val acwr = latest?.acwr ?: 0.96f
    val monotony = latest?.monotony ?: 1.2f
    val strain = latest?.strain ?: 78f

    val acwrStatusColor = when {
        acwr < 0.8f -> TextSecondary
        acwr in 0.8f..1.3f -> EmeraldGreen
        acwr in 1.3f..1.5f -> SunsetOrange
        else -> Color(0xFFFF5252)
    }

    val acwrStatusText = when {
        acwr < 0.8f -> "Sous-stimulation (Perte de condition)"
        acwr in 0.8f..1.3f -> "Zone Optimale (Sweet Spot & Progression)"
        acwr in 1.3f..1.5f -> "Vigilance (Fatigue élevée)"
        else -> "Danger Surcharge Aiguë (Risque Blessure)"
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundDark)
            .verticalScroll(scrollState)
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        // Top Summary Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Charge & Forme",
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontWeight = FontWeight.Black,
                        color = TextPrimary
                    )
                )
                Text(
                    text = "Modèle Banister & Ratio ACWR",
                    style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
                )
            }

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(EmeraldGreen.copy(alpha = 0.15f))
                    .border(1.dp, EmeraldGreen.copy(alpha = 0.4f), RoundedCornerShape(20.dp))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(
                    text = latest?.formStatus ?: "Optimal / Performance",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = EmeraldGreen,
                        fontWeight = FontWeight.Bold
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 3 Key Banister Metrics Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            MetricPillCard(
                title = "CTL (Fitness)",
                value = "${"%.1f".format(ctl)}",
                subtitle = "Moyenne 42j",
                accentColor = EmeraldGreen,
                modifier = Modifier.weight(1f)
            )
            MetricPillCard(
                title = "ATL (Fatigue)",
                value = "${"%.1f".format(atl)}",
                subtitle = "Moyenne 7j",
                accentColor = SunsetOrange,
                modifier = Modifier.weight(1f)
            )
            MetricPillCard(
                title = "TSB (Forme)",
                value = "${if (tsb >= 0) "+${"%.1f".format(tsb)}" else "%.1f".format(tsb)}",
                subtitle = "CTL - ATL",
                accentColor = ElectricCyan,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Banister Curve Chart
        SectionHeader(
            title = "Évolution de la Charge (30 Jours)",
            subtitle = "Visualisation des impulsions d'entraînement",
            badgeText = "Banister Model",
            badgeColor = ElectricCyan
        )

        PlanACard(modifier = Modifier.fillMaxWidth()) {
            LoadMetricsChart(
                metricsList = loadMetrics,
                height = 180.dp
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // ACWR Safety Ratio Gauge
        SectionHeader(
            title = "Ratio Aigu / Chronique (ACWR)",
            subtitle = "Prévention du surentraînement et des blessures",
            badgeText = "Gabbett Ratio",
            badgeColor = acwrStatusColor
        )

        PlanACard(
            modifier = Modifier.fillMaxWidth(),
            glowAccent = acwrStatusColor
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Ratio Actuel : ${"%.2f".format(acwr)}",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Black,
                                color = TextPrimary
                            )
                        )
                        Text(
                            text = acwrStatusText,
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = acwrStatusColor,
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(acwrStatusColor.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Shield,
                            contentDescription = "ACWR",
                            tint = acwrStatusColor,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Multi-zone linear scale (0.0 to 2.0)
                val progressFraction = (acwr / 2.0f).coerceIn(0f, 1f)
                LinearProgressIndicator(
                    progress = { progressFraction },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(5.dp)),
                    color = acwrStatusColor,
                    trackColor = SurfaceElevated
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("< 0.8 (Sous-charge)", style = MaterialTheme.typography.labelSmall.copy(color = TextMuted, fontSize = 9.sp))
                    Text("0.8 - 1.3 (Sweet Spot)", style = MaterialTheme.typography.labelSmall.copy(color = EmeraldGreen, fontSize = 9.sp, fontWeight = FontWeight.Bold))
                    Text("> 1.5 (Risque élevé)", style = MaterialTheme.typography.labelSmall.copy(color = Color(0xFFFF5252), fontSize = 9.sp))
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Monotonie : ${"%.2f".format(monotony)}",
                        style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary)
                    )
                    Text(
                        text = "Contrainte Totale (Strain) : ${"%.0f".format(strain)}",
                        style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Coggan 7 Power Zones
        SectionHeader(
            title = "Zones de Puissance (Coggan 7)",
            subtitle = "Calibrées pour FTP = ${userProfile.ftpWatts} Watts",
            badgeText = "${userProfile.ftpWatts} W",
            badgeColor = NeonLime
        )

        PowerZonesList(
            zones = powerZones,
            userFtp = userProfile.ftpWatts,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Karvonen Heart Rate Zones
        SectionHeader(
            title = "Zones Cardiaques (Karvonen)",
            subtitle = "FC Repos ${userProfile.restingHrBaseline} bpm • FC Max ${userProfile.maxHr} bpm",
            badgeText = "5 Zones",
            badgeColor = SunsetOrange
        )

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            heartRateZones.forEach { hrZone ->
                val hrColor = Color(hrZone.colorHex)
                PlanACard(
                    modifier = Modifier.fillMaxWidth(),
                    backgroundColor = SurfaceElevated
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp, 28.dp)
                                    .clip(RoundedCornerShape(3.dp))
                                    .background(hrColor)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = hrZone.name,
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = TextPrimary
                                    )
                                )
                                Text(
                                    text = hrZone.description,
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = TextSecondary,
                                        fontSize = 11.sp
                                    )
                                )
                            }
                        }
                        Text(
                            text = "${hrZone.rangeMinBpm} - ${hrZone.rangeMaxBpm} bpm",
                            style = MaterialTheme.typography.titleSmall.copy(
                                color = hrColor,
                                fontWeight = FontWeight.Black
                            )
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun MetricPillCard(
    title: String,
    value: String,
    subtitle: String,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    PlanACard(
        modifier = modifier,
        glowAccent = accentColor
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall.copy(
                    color = TextSecondary,
                    fontSize = 11.sp
                )
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontWeight = FontWeight.Black,
                    color = accentColor
                )
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall.copy(
                    color = TextMuted,
                    fontSize = 9.sp
                )
            )
        }
    }
}
