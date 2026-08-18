package com.example.ui.screens.activities

import androidx.compose.foundation.Canvas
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
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.DirectionsBike
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Terrain
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ActivityRecord
import com.example.data.model.GearEquipment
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
import com.example.ui.theme.Zone1Recovery
import com.example.ui.theme.Zone2Endurance
import com.example.ui.theme.Zone3Tempo
import com.example.ui.theme.Zone4SweetSpot
import com.example.ui.theme.Zone5VO2Max
import com.example.ui.theme.Zone6Anaerobic
import com.example.ui.theme.Zone7Neuromuscular

@Composable
fun ActivityDetailScreen(
    activity: ActivityRecord,
    gearItem: GearEquipment?,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()

    val durationHours = activity.durationSeconds / 3600f
    val durationStr = if (durationHours >= 1f) {
        val h = activity.durationSeconds / 3600
        val m = (activity.durationSeconds % 3600) / 60
        "${h}h ${if (m < 10) "0$m" else "$m"}min"
    } else {
        "${activity.durationSeconds / 60} min"
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundDark)
            .verticalScroll(scrollState)
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        // Top App Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(SurfaceElevated)
                    .testTag("activity_detail_back_button")
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Retour",
                    tint = TextPrimary
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = "Détail de la Séance",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                )
                Text(
                    text = activity.dateFormatted,
                    style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Activity Title & Sport Hero Card
        PlanACard(
            modifier = Modifier.fillMaxWidth(),
            glowAccent = ElectricCyan
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = activity.title,
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Black,
                                color = TextPrimary
                            )
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "${activity.sportType} • RPE ${activity.rpe}/10",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = ElectricCyan,
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(SunsetOrange.copy(alpha = 0.15f))
                            .border(1.dp, SunsetOrange.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "${activity.tss} TSS",
                            style = MaterialTheme.typography.titleMedium.copy(
                                color = SunsetOrange,
                                fontWeight = FontWeight.Black
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Primary 4 metrics grid
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    DetailMetricItem(label = "Distance", value = "${"%.1f".format(activity.distanceKm)}", unit = "km", color = ElectricCyan)
                    DetailMetricItem(label = "Durée", value = durationStr, unit = "", color = TextPrimary)
                    DetailMetricItem(label = "Dénivelé", value = "+${activity.elevationGainM}", unit = "m", color = EmeraldGreen)
                    DetailMetricItem(label = "Vitesse Moy", value = "${"%.1f".format(activity.avgSpeedKmh)}", unit = "km/h", color = NeonLime)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Power & Physiological Performance Metrics
        SectionHeader(
            title = "Analyse de Puissance (Watts)",
            subtitle = "Données capteur & Normalized Power (NP)",
            badgeText = "Facteur IF: ${"%.2f".format(activity.intensityFactor)}",
            badgeColor = NeonLime
        )

        PlanACard(modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    DetailMetricItem(label = "Puissance Moy.", value = "${activity.avgWatts}", unit = "W", color = TextPrimary)
                    DetailMetricItem(label = "Puissance Norm. (NP)", value = "${activity.normalizedWatts}", unit = "W", color = NeonLime)
                    DetailMetricItem(label = "Puissance Max", value = "${activity.maxWatts}", unit = "W", color = SunsetOrange)
                    DetailMetricItem(label = "Cadence Moy.", value = "${activity.avgCadence}", unit = "rpm", color = ElectricCyan)
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Heart Rate Metrics
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    DetailMetricItem(label = "FC Moyenne", value = "${activity.avgHr}", unit = "bpm", color = SunsetOrange)
                    DetailMetricItem(label = "FC Maximale", value = "${activity.maxHr}", unit = "bpm", color = Color(0xFFFF5252))
                    DetailMetricItem(label = "Vitesse Max", value = "${"%.1f".format(activity.maxSpeedKmh)}", unit = "km/h", color = TextSecondary)
                    DetailMetricItem(label = "IF (Intensité)", value = "${"%.2f".format(activity.intensityFactor)}", unit = "x FTP", color = PowerPurple)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Simulated Elevation Profile Canvas
        SectionHeader(
            title = "Profil Altimétrique & Dénivelé",
            subtitle = "Relief du parcours et pourcentages de pente",
            badgeText = "+${activity.elevationGainM}m D+",
            badgeColor = EmeraldGreen
        )

        PlanACard(modifier = Modifier.fillMaxWidth()) {
            Column {
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp)
                        .background(SurfaceElevated, RoundedCornerShape(12.dp))
                        .padding(horizontal = 8.dp, vertical = 12.dp)
                ) {
                    val w = size.width
                    val h = size.height

                    val elevationPoints = listOf(
                        0.2f, 0.25f, 0.35f, 0.55f, 0.85f, 0.95f, 0.70f, 0.40f, 0.30f, 0.65f, 0.80f, 0.45f, 0.20f
                    )
                    val stepX = w / (elevationPoints.size - 1)

                    val path = Path()
                    val fillPath = Path()

                    elevationPoints.forEachIndexed { index, ratio ->
                        val x = index * stepX
                        val y = h - (ratio * (h * 0.85f))
                        if (index == 0) {
                            path.moveTo(x, y)
                            fillPath.moveTo(x, h)
                            fillPath.lineTo(x, y)
                        } else {
                            path.lineTo(x, y)
                            fillPath.lineTo(x, y)
                        }
                    }

                    fillPath.lineTo(w, h)
                    fillPath.close()

                    drawPath(
                        path = fillPath,
                        brush = Brush.verticalGradient(
                            listOf(EmeraldGreen.copy(alpha = 0.35f), Color.Transparent)
                        )
                    )

                    drawPath(
                        path = path,
                        color = EmeraldGreen,
                        style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Power Zone Time Distribution
        SectionHeader(
            title = "Distribution par Zone de Puissance",
            subtitle = "Temps passé dans chaque filière énergétique",
            badgeText = "Coggan",
            badgeColor = PowerPurple
        )

        PlanACard(modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ZoneDistributionBar(name = "Z1 Récupération", percent = 18, color = Zone1Recovery, duration = "38 min")
                ZoneDistributionBar(name = "Z2 Endurance", percent = 45, color = Zone2Endurance, duration = "1h34")
                ZoneDistributionBar(name = "Z3 Tempo", percent = 20, color = Zone3Tempo, duration = "42 min")
                ZoneDistributionBar(name = "Z4 Sweet Spot & Seuil", percent = 12, color = Zone4SweetSpot, duration = "25 min")
                ZoneDistributionBar(name = "Z5 VO2 Max", percent = 4, color = Zone5VO2Max, duration = "8 min")
                ZoneDistributionBar(name = "Z6/Z7 Anaérobie & Sprint", percent = 1, color = Zone6Anaerobic, duration = "2 min")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Weather & Equipment Info
        SectionHeader(title = "Conditions & Matériel Associé")

        PlanACard(modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Thermostat, contentDescription = null, tint = SunsetOrange, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Température : ${activity.weatherTempC}°C", style = MaterialTheme.typography.bodyMedium.copy(color = TextPrimary))
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Air, contentDescription = null, tint = ElectricCyan, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Vent : ${activity.weatherWindKmh} km/h", style = MaterialTheme.typography.bodyMedium.copy(color = TextPrimary))
                    }
                }

                if (gearItem != null) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.DirectionsBike, contentDescription = null, tint = EmeraldGreen, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Vélo : ${gearItem.name} (+${"%.1f".format(activity.distanceKm)} km ajoutés au compteur)",
                            style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
                        )
                    }
                }

                if (activity.notes.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(SurfaceElevated)
                            .padding(10.dp)
                    ) {
                        Text(
                            text = "Remarques athlète : ${activity.notes}",
                            style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun DetailMetricItem(
    label: String,
    value: String,
    unit: String,
    color: Color
) {
    Column {
        Text(text = label, style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary, fontSize = 10.sp))
        Row(verticalAlignment = Alignment.Bottom) {
            Text(text = value, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black, color = TextPrimary))
            if (unit.isNotEmpty()) {
                Spacer(modifier = Modifier.width(2.dp))
                Text(text = unit, style = MaterialTheme.typography.labelSmall.copy(color = color, fontWeight = FontWeight.Bold, fontSize = 10.sp))
            }
        }
    }
}

@Composable
private fun ZoneDistributionBar(
    name: String,
    percent: Int,
    color: Color,
    duration: String
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = name, style = MaterialTheme.typography.bodySmall.copy(color = TextPrimary, fontWeight = FontWeight.SemiBold))
            Text(text = "$duration ($percent%)", style = MaterialTheme.typography.bodySmall.copy(color = color, fontWeight = FontWeight.Bold))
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
                    .fillMaxWidth(percent / 100f)
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(color)
            )
        }
    }
}
