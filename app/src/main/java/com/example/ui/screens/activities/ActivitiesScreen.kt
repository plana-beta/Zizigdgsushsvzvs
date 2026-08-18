package com.example.ui.screens.activities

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.DirectionsBike
import androidx.compose.material.icons.filled.DirectionsRun
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Landscape
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Terrain
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import com.example.data.model.ActivityRecord
import com.example.ui.components.AddActivityDialog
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
fun ActivitiesScreen(
    activities: List<ActivityRecord>,
    userFtp: Int,
    onSelectActivity: (ActivityRecord) -> Unit,
    onManualAddActivity: (ActivityRecord) -> Unit,
    onImportFitOrGpx: (fileName: String, sportType: String) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedFilter by remember { mutableStateOf("Tous") }
    var showAddDialog by remember { mutableStateOf(false) }

    val filterList = listOf("Tous", "Cyclisme", "Gravel", "Home Trainer", "Course à pied")
    val filteredActivities = if (selectedFilter == "Tous") {
        activities
    } else {
        activities.filter { it.sportType == selectedFilter }
    }

    val totalKm = activities.sumOf { it.distanceKm.toDouble() }.toFloat()
    val totalElev = activities.sumOf { it.elevationGainM }
    val totalTss = activities.sumOf { it.tss }
    val totalHours = activities.sumOf { it.durationSeconds } / 3600f

    Box(modifier = modifier.fillMaxSize().background(BackgroundDark)) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(16.dp))

                // Header & Add Button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Journal d'Activités",
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontWeight = FontWeight.Black,
                                color = TextPrimary
                            )
                        )
                        Text(
                            text = "${activities.size} séances enregistrées",
                            style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
                        )
                    }

                    Button(
                        onClick = { showAddDialog = true },
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("add_activity_open_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Ajouter",
                            tint = BackgroundDark,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            "Ajouter / Import",
                            color = BackgroundDark,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Total Summary Card
                PlanACard(
                    modifier = Modifier.fillMaxWidth(),
                    glowAccent = ElectricCyan
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        SummaryColumn(
                            label = "Distance",
                            value = "${"%.1f".format(totalKm)}",
                            unit = "km",
                            color = ElectricCyan
                        )
                        SummaryColumn(
                            label = "Dénivelé",
                            value = "$totalElev",
                            unit = "m D+",
                            color = EmeraldGreen
                        )
                        SummaryColumn(
                            label = "Charge TSS",
                            value = "$totalTss",
                            unit = "pts",
                            color = SunsetOrange
                        )
                        SummaryColumn(
                            label = "Temps",
                            value = "${"%.1f".format(totalHours)}",
                            unit = "h",
                            color = PowerPurple
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Category Filter Chips
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(filterList) { filter ->
                        val isSelected = selectedFilter == filter
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .background(if (isSelected) ElectricCyan else SurfaceElevated)
                                .clickable { selectedFilter = filter }
                                .padding(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = filter,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = if (isSelected) BackgroundDark else TextSecondary,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                )
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
            }

            // Activity Items
            items(filteredActivities, key = { it.id }) { activity ->
                ActivityCardItem(
                    activity = activity,
                    onClick = { onSelectActivity(activity) }
                )
            }

            item {
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }

    if (showAddDialog) {
        AddActivityDialog(
            userFtp = userFtp,
            onDismiss = { showAddDialog = false },
            onManualAdd = onManualAddActivity,
            onImportFile = onImportFitOrGpx
        )
    }
}

@Composable
private fun SummaryColumn(
    label: String,
    value: String,
    unit: String,
    color: Color
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = label, style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary, fontSize = 10.sp))
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black, color = TextPrimary)
        )
        Text(
            text = unit,
            style = MaterialTheme.typography.labelSmall.copy(color = color, fontWeight = FontWeight.Bold, fontSize = 10.sp)
        )
    }
}

@Composable
fun ActivityCardItem(
    activity: ActivityRecord,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val durationHours = activity.durationSeconds / 3600f
    val durationFormatted = if (durationHours >= 1f) {
        val h = activity.durationSeconds / 3600
        val m = (activity.durationSeconds % 3600) / 60
        "${h}h${if (m < 10) "0$m" else "$m"}"
    } else {
        "${activity.durationSeconds / 60} min"
    }

    val sportColor = when (activity.sportType) {
        "Cyclisme" -> ElectricCyan
        "Gravel" -> EmeraldGreen
        "Home Trainer" -> SunsetOrange
        "Course à pied" -> NeonLime
        else -> PowerPurple
    }

    PlanACard(
        modifier = modifier.fillMaxWidth(),
        onClick = onClick
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(sportColor.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = when (activity.sportType) {
                                "Course à pied" -> Icons.Default.DirectionsRun
                                else -> Icons.Default.DirectionsBike
                            },
                            contentDescription = activity.sportType,
                            tint = sportColor,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = activity.title,
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            ),
                            maxLines = 1
                        )
                        Text(
                            text = "${activity.sportType} • ${activity.dateFormatted}",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = TextSecondary,
                                fontSize = 11.sp
                            )
                        )
                    }
                }

                // TSS Pill
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(SunsetOrange.copy(alpha = 0.15f))
                        .border(1.dp, SunsetOrange.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "${activity.tss} TSS",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = SunsetOrange,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Metrics Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                StatBadge(
                    icon = Icons.Default.Speed,
                    label = "${"%.1f".format(activity.distanceKm)} km"
                )
                StatBadge(
                    icon = Icons.Default.Terrain,
                    label = "${activity.elevationGainM} m D+"
                )
                StatBadge(
                    icon = Icons.Default.Timer,
                    label = durationFormatted
                )
                StatBadge(
                    icon = Icons.Default.Bolt,
                    label = "${activity.normalizedWatts} W (NP)"
                )
                StatBadge(
                    icon = Icons.Default.Favorite,
                    label = "${activity.avgHr} bpm"
                )
            }
        }
    }
}

@Composable
private fun StatBadge(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, tint = TextMuted, modifier = Modifier.size(13.dp))
        Spacer(modifier = Modifier.width(3.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                color = TextSecondary,
                fontWeight = FontWeight.SemiBold,
                fontSize = 11.sp
            )
        )
    }
}
