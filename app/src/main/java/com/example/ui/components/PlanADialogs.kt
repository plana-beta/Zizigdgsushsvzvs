package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DirectionsBike
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.SentimentSatisfied
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.window.Dialog
import com.example.data.model.ActivityRecord
import com.example.data.model.GearEquipment
import com.example.ui.theme.BackgroundDark
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.NeonLime
import com.example.ui.theme.SunsetOrange
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceCardBorder
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlin.math.roundToInt

@Composable
fun DailyCheckInDialog(
    onDismiss: () -> Unit,
    onSubmit: (rpe: Int, fatigue: Int, motivation: Int, soreness: Int) -> Unit
) {
    var rpe by remember { mutableIntStateOf(5) }
    var fatigue by remember { mutableIntStateOf(2) }
    var motivation by remember { mutableIntStateOf(4) }
    var soreness by remember { mutableIntStateOf(2) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = SurfaceCard,
            border = androidx.compose.foundation.BorderStroke(1.dp, SurfaceCardBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .padding(24.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Check-in Quotidien",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                        )
                        Text(
                            text = "Ajuste ton état de forme du jour",
                            style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Fermer", tint = TextSecondary)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Fatigue slider (1-5)
                SliderFeedbackRow(
                    title = "Niveau de Fatigue Générale",
                    value = fatigue,
                    range = 1..5,
                    labels = listOf("Frais", "Léger", "Normal", "Lourd", "Épuisé"),
                    accentColor = SunsetOrange,
                    onValueChange = { fatigue = it }
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Soreness slider (1-5)
                SliderFeedbackRow(
                    title = "Courbatures / Douleurs Musculaires",
                    value = soreness,
                    range = 1..5,
                    labels = listOf("Aucune", "Faible", "Modérée", "Forte", "Bloquant"),
                    accentColor = SunsetOrange,
                    onValueChange = { soreness = it }
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Motivation slider (1-5)
                SliderFeedbackRow(
                    title = "Motivation à l'Entraînement",
                    value = motivation,
                    range = 1..5,
                    labels = listOf("Basse", "Moyenne", "Bonne", "Haute", "Feu !"),
                    accentColor = EmeraldGreen,
                    onValueChange = { motivation = it }
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Perceived RPE (1-10)
                SliderFeedbackRow(
                    title = "Ressenti RPE Global",
                    value = rpe,
                    range = 1..10,
                    labels = listOf("1", "3", "5", "7", "10 (Max)"),
                    accentColor = ElectricCyan,
                    onValueChange = { rpe = it }
                )

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = {
                        onSubmit(rpe, fatigue, motivation, soreness)
                        onDismiss()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("submit_checkin_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(
                        text = "Enregistrer et Recalculer",
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = BackgroundDark,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun SliderFeedbackRow(
    title: String,
    value: Int,
    range: IntRange,
    labels: List<String>,
    accentColor: Color,
    onValueChange: (Int) -> Unit
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(title, style = MaterialTheme.typography.labelMedium.copy(color = TextSecondary))
            Text(
                text = "$value",
                style = MaterialTheme.typography.labelMedium.copy(
                    color = accentColor,
                    fontWeight = FontWeight.Bold
                )
            )
        }
        Slider(
            value = value.toFloat(),
            onValueChange = { onValueChange(it.roundToInt()) },
            valueRange = range.first.toFloat()..range.last.toFloat(),
            steps = range.last - range.first - 1,
            colors = SliderDefaults.colors(
                thumbColor = accentColor,
                activeTrackColor = accentColor,
                inactiveTrackColor = SurfaceElevated
            )
        )
    }
}

@Composable
fun AddActivityDialog(
    userFtp: Int,
    onDismiss: () -> Unit,
    onManualAdd: (ActivityRecord) -> Unit,
    onImportFile: (fileName: String, sportType: String) -> Unit
) {
    var isImportMode by remember { mutableStateOf(false) }
    var title by remember { mutableStateOf("Sortie Route & Vallons") }
    var sportType by remember { mutableStateOf("Cyclisme") }
    var distanceKm by remember { mutableStateOf("68.5") }
    var durationMin by remember { mutableStateOf("135") } // 2h15
    var elevationM by remember { mutableStateOf("850") }
    var avgWatts by remember { mutableStateOf("215") }
    var avgHr by remember { mutableStateOf("142") }
    var rpe by remember { mutableIntStateOf(6) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = SurfaceCard,
            border = androidx.compose.foundation.BorderStroke(1.dp, SurfaceCardBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .padding(24.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isImportMode) "Importer un Fichier" else "Ajouter une Activité",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Fermer", tint = TextSecondary)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Toggle Import vs Manuel
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(SurfaceElevated)
                        .padding(4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (!isImportMode) ElectricCyan else Color.Transparent)
                            .clickable { isImportMode = false }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "Manuel",
                            color = if (!isImportMode) BackgroundDark else TextSecondary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isImportMode) ElectricCyan else Color.Transparent)
                            .clickable { isImportMode = true }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "Import .FIT / .GPX",
                            color = if (isImportMode) BackgroundDark else TextSecondary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                if (isImportMode) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, ElectricCyan.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                            .background(SurfaceElevated.copy(alpha = 0.6f))
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.FileDownload,
                            contentDescription = "Import",
                            tint = ElectricCyan,
                            modifier = Modifier.size(40.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            "Glisser ou Sélectionner un fichier .FIT, .GPX ou .TCX",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = TextPrimary,
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                        Text(
                            "Compatible Garmin, Wahoo, Strava, Bryton & Hammerhead",
                            style = MaterialTheme.typography.bodySmall.copy(color = TextMuted)
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Button(
                            onClick = {
                                onImportFile("Sortie_Alpe_d_Huez_2025.fit", "Cyclisme")
                                onDismiss()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = NeonLime),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                "Simuler l'Import (Col & Capteurs Puissance)",
                                color = BackgroundDark,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                } else {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Titre de la sortie") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ElectricCyan,
                            unfocusedBorderColor = SurfaceCardBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = distanceKm,
                            onValueChange = { distanceKm = it },
                            label = { Text("Distance (km)") },
                            modifier = Modifier.weight(1f),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = ElectricCyan,
                                unfocusedBorderColor = SurfaceCardBorder,
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary
                            )
                        )
                        OutlinedTextField(
                            value = durationMin,
                            onValueChange = { durationMin = it },
                            label = { Text("Durée (min)") },
                            modifier = Modifier.weight(1f),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = ElectricCyan,
                                unfocusedBorderColor = SurfaceCardBorder,
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = elevationM,
                            onValueChange = { elevationM = it },
                            label = { Text("Dénivelé D+ (m)") },
                            modifier = Modifier.weight(1f),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = ElectricCyan,
                                unfocusedBorderColor = SurfaceCardBorder,
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary
                            )
                        )
                        OutlinedTextField(
                            value = avgWatts,
                            onValueChange = { avgWatts = it },
                            label = { Text("Puissance moy. (W)") },
                            modifier = Modifier.weight(1f),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = ElectricCyan,
                                unfocusedBorderColor = SurfaceCardBorder,
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = {
                            val dist = distanceKm.toFloatOrNull() ?: 50f
                            val durMin = durationMin.toLongOrNull() ?: 120L
                            val durSec = durMin * 60L
                            val elev = elevationM.toIntOrNull() ?: 600
                            val watts = avgWatts.toIntOrNull() ?: 200
                            val np = (watts * 1.08f).roundToInt()
                            val ifFactor = np.toFloat() / userFtp.toFloat()
                            val tss = ((durSec * np * ifFactor) / (userFtp * 3600f) * 100f).roundToInt()

                            val newAct = ActivityRecord(
                                title = title,
                                sportType = sportType,
                                dateFormatted = "Aujourd'hui, manuelle",
                                timestamp = System.currentTimeMillis(),
                                durationSeconds = durSec,
                                distanceKm = dist,
                                elevationGainM = elev,
                                avgSpeedKmh = dist / (durMin / 60f),
                                maxSpeedKmh = 56.4f,
                                avgWatts = watts,
                                normalizedWatts = np,
                                maxWatts = (watts * 2.5f).roundToInt(),
                                avgCadence = 88,
                                avgHr = avgHr.toIntOrNull() ?: 145,
                                maxHr = 175,
                                tss = tss,
                                intensityFactor = ifFactor,
                                rpe = rpe,
                                weatherTempC = 20,
                                weatherWindKmh = 12,
                                gearId = 1,
                                notes = "Enregistrement manuel Plan A."
                            )
                            onManualAdd(newAct)
                            onDismiss()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("submit_activity_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text(
                            "Sauvegarder l'Activité",
                            color = BackgroundDark,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AddGearDialog(
    onDismiss: () -> Unit,
    onAddGear: (GearEquipment) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var type by remember { mutableStateOf("Chaîne") }
    var bikeName by remember { mutableStateOf("Canyon Ultimate CF SLX 8") }
    var maxLifespan by remember { mutableStateOf("3500") }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = SurfaceCard,
            border = androidx.compose.foundation.BorderStroke(1.dp, SurfaceCardBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .padding(24.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Text(
                    text = "Ajouter un Composant",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                )
                Text(
                    text = "Suivi d'usure kilométrique prédictif",
                    style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
                )

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nom du composant (ex: Chaîne KMC X12)") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ElectricCyan,
                        unfocusedBorderColor = SurfaceCardBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = maxLifespan,
                    onValueChange = { maxLifespan = it },
                    label = { Text("Durée de vie max estimée (km)") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ElectricCyan,
                        unfocusedBorderColor = SurfaceCardBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(20.dp))

                Button(
                    onClick = {
                        if (name.isNotBlank()) {
                            onAddGear(
                                GearEquipment(
                                    name = name,
                                    type = type,
                                    bikeName = bikeName,
                                    purchaseDate = "Aujourd'hui",
                                    currentDistanceKm = 0f,
                                    maxLifespanKm = maxLifespan.toFloatOrNull() ?: 3500f,
                                    status = "Parfait",
                                    lastServiceDate = "Aujourd'hui",
                                    notes = "Nouveau composant installé."
                                )
                            )
                            onDismiss()
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("submit_gear_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("Ajouter au Garage", color = BackgroundDark, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
