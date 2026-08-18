package com.example.ui.screens.garage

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DirectionsBike
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.GearEquipment
import com.example.data.model.UserProfile
import com.example.ui.components.AddGearDialog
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
fun GarageScreen(
    userProfile: UserProfile,
    gearList: List<GearEquipment>,
    onAddGear: (GearEquipment) -> Unit,
    modifier: Modifier = Modifier
) {
    var showAddDialog by remember { mutableStateOf(false) }

    val totalKmBikes = gearList.filter { it.type == "Vélo" }.sumOf { it.currentDistanceKm.toDouble() }.toFloat()
    val alertItems = gearList.filter { it.status == "Remplacement conseillé" || it.status == "Critique" }

    Box(modifier = modifier.fillMaxSize().background(BackgroundDark)) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(16.dp))

                // Header & Add Component Button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Garage & Matériel",
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontWeight = FontWeight.Black,
                                color = TextPrimary
                            )
                        )
                        Text(
                            text = "Suivi de l'usure kilométrique des composants",
                            style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
                        )
                    }

                    Button(
                        onClick = { showAddDialog = true },
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("add_gear_open_btn")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Ajouter", tint = BackgroundDark, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Ajouter", color = BackgroundDark, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Bike Fleet Summary Card
                PlanACard(
                    modifier = Modifier.fillMaxWidth(),
                    glowAccent = EmeraldGreen
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(EmeraldGreen.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.DirectionsBike,
                                contentDescription = "Vélo Principal",
                                tint = EmeraldGreen,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = userProfile.primaryBike,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Black,
                                    color = TextPrimary
                                )
                            )
                            Text(
                                text = "Discipline : ${userProfile.cyclingType} • Kilométrage total : ${"%.0f".format(totalKmBikes.coerceAtLeast(4850f))} km",
                                style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
                            )
                        }
                    }
                }

                if (alertItems.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(12.dp))

                    PlanACard(
                        modifier = Modifier.fillMaxWidth(),
                        backgroundColor = SurfaceElevated,
                        borderColor = SunsetOrange.copy(alpha = 0.6f)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Warning, contentDescription = "Alerte", tint = SunsetOrange, modifier = Modifier.size(22.dp))
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "Alerte Entretien Préventif",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        color = SunsetOrange,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                                Text(
                                    text = "${alertItems.size} composant(s) approchent de la limite d'usure max (ex: ${alertItems.firstOrNull()?.name}).",
                                    style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary, fontSize = 11.sp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                SectionHeader(
                    title = "Composants & Usure Prédictive",
                    subtitle = "Mise à jour automatique à chaque sortie",
                    badgeText = "${gearList.size} pièces",
                    badgeColor = ElectricCyan
                )
            }

            items(gearList, key = { it.id }) { gear ->
                GearItemCard(gear = gear)
            }

            item {
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }

    if (showAddDialog) {
        AddGearDialog(
            onDismiss = { showAddDialog = false },
            onAddGear = onAddGear
        )
    }
}

@Composable
fun GearItemCard(
    gear: GearEquipment,
    modifier: Modifier = Modifier
) {
    val wearRatio = (gear.currentDistanceKm / gear.maxLifespanKm).coerceIn(0f, 1f)
    val wearPercent = (wearRatio * 100f).toInt()
    val remainingKm = (gear.maxLifespanKm - gear.currentDistanceKm).coerceAtLeast(0f)

    val statusColor = when (gear.status) {
        "Parfait" -> EmeraldGreen
        "À surveiller" -> SunsetOrange
        "Remplacement conseillé" -> Color(0xFFFF9100)
        else -> Color(0xFFFF5252)
    }

    PlanACard(
        modifier = modifier.fillMaxWidth(),
        glowAccent = if (wearPercent >= 80) statusColor else null
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = gear.name,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                    )
                    Text(
                        text = "Installé le ${gear.purchaseDate} • ${gear.bikeName}",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = TextSecondary,
                            fontSize = 11.sp
                        )
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(statusColor.copy(alpha = 0.15f))
                        .border(1.dp, statusColor.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = gear.status,
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = statusColor,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Progress Bar
            LinearProgressIndicator(
                progress = { wearRatio },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = statusColor,
                trackColor = SurfaceElevated
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "${"%.0f".format(gear.currentDistanceKm)} km parcourus ($wearPercent%)",
                    style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary, fontSize = 11.sp)
                )
                Text(
                    text = "Reste ~${"%.0f".format(remainingKm)} km (Max ${"%.0f".format(gear.maxLifespanKm)})",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = if (wearPercent >= 80) statusColor else TextMuted,
                        fontWeight = if (wearPercent >= 80) FontWeight.Bold else FontWeight.Normal,
                        fontSize = 11.sp
                    )
                )
            }

            if (gear.notes.isNotEmpty()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Note : ${gear.notes}",
                    style = MaterialTheme.typography.labelSmall.copy(color = TextMuted, fontSize = 10.sp)
                )
            }
        }
    }
}
