package com.example.ui.screens.onboarding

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
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DirectionsBike
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.UserProfile
import com.example.ui.components.PlanACard
import com.example.ui.components.SectionHeader
import com.example.ui.theme.BackgroundDark
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.NeonLime
import com.example.ui.theme.PowerPurple
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceCardBorder
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun OnboardingScreen(
    currentProfile: UserProfile,
    onComplete: (UserProfile) -> Unit,
    modifier: Modifier = Modifier
) {
    var name by remember { mutableStateOf(currentProfile.name) }
    var age by remember { mutableStateOf(currentProfile.age.toString()) }
    var heightCm by remember { mutableStateOf(currentProfile.heightCm.toString()) }
    var weightKg by remember { mutableStateOf(currentProfile.weightKg.toString()) }
    var biologicalSex by remember { mutableStateOf(currentProfile.biologicalSex) }
    var fitnessLevel by remember { mutableStateOf(currentProfile.fitnessLevel) }
    var practiceYears by remember { mutableStateOf(currentProfile.practiceYears.toString()) }
    var primaryBike by remember { mutableStateOf(currentProfile.primaryBike) }
    var cyclingType by remember { mutableStateOf(currentProfile.cyclingType) }
    var ftpWatts by remember { mutableStateOf(currentProfile.ftpWatts.toString()) }
    var maxHr by remember { mutableStateOf(currentProfile.maxHr.toString()) }
    var restingHr by remember { mutableStateOf(currentProfile.restingHrBaseline.toString()) }
    var currentGoal by remember { mutableStateOf(currentProfile.currentGoal) }

    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundDark)
            .verticalScroll(scrollState)
            .padding(horizontal = 20.dp, vertical = 24.dp)
    ) {
        // Hero Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(
                    Brush.verticalGradient(
                        listOf(ElectricCyan.copy(alpha = 0.15f), SurfaceCard)
                    )
                )
                .border(1.dp, ElectricCyan.copy(alpha = 0.3f), RoundedCornerShape(20.dp))
                .padding(20.dp)
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(ElectricCyan),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.DirectionsBike,
                            contentDescription = "Plan A Logo",
                            tint = BackgroundDark,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "PLAN A COACH",
                            style = MaterialTheme.typography.labelMedium.copy(
                                color = ElectricCyan,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 1.5.sp
                            )
                        )
                        Text(
                            text = "Profil & Physiologie Athlète",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Configure ton identité biométrique obligatoire pour calibrer avec précision tes zones de puissance (FTP), de fréquence cardiaque et les algorithmes de charge Banister (CTL/ATL/TSB).",
                    style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary, lineHeight = 20.sp)
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Identité & Données Corporelles
        SectionHeader(title = "1. Identité & Morphologie", badgeText = "Obligatoire", badgeColor = ElectricCyan)

        PlanACard(modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nom de l'athlète") },
                    modifier = Modifier.fillMaxWidth().testTag("onboarding_name_input"),
                    colors = customTextFieldColors()
                )

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = age,
                        onValueChange = { age = it },
                        label = { Text("Âge (ans)") },
                        modifier = Modifier.weight(1f).testTag("onboarding_age_input"),
                        colors = customTextFieldColors()
                    )
                    OutlinedTextField(
                        value = heightCm,
                        onValueChange = { heightCm = it },
                        label = { Text("Taille (cm)") },
                        modifier = Modifier.weight(1f).testTag("onboarding_height_input"),
                        colors = customTextFieldColors()
                    )
                    OutlinedTextField(
                        value = weightKg,
                        onValueChange = { weightKg = it },
                        label = { Text("Poids (kg)") },
                        modifier = Modifier.weight(1f).testTag("onboarding_weight_input"),
                        colors = customTextFieldColors()
                    )
                }

                // Sexe Biologique
                Text("Sexe Biologique (calcul métabolique et VO2max)", style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Homme", "Femme").forEach { sex ->
                        val isSelected = biologicalSex == sex
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isSelected) ElectricCyan.copy(alpha = 0.2f) else SurfaceElevated)
                                .border(1.dp, if (isSelected) ElectricCyan else SurfaceCardBorder, RoundedCornerShape(10.dp))
                                .clickable { biologicalSex = sex }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = sex,
                                color = if (isSelected) ElectricCyan else TextSecondary,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Niveau & Pratique
        SectionHeader(title = "2. Niveau & Discipline", badgeText = "Profilage", badgeColor = EmeraldGreen)

        PlanACard(modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Niveau Actuel", style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Débutant", "Intermédiaire", "Avancé", "Élite").forEach { lvl ->
                        val isSelected = fitnessLevel.contains(lvl)
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isSelected) EmeraldGreen.copy(alpha = 0.2f) else SurfaceElevated)
                                .border(1.dp, if (isSelected) EmeraldGreen else SurfaceCardBorder, RoundedCornerShape(8.dp))
                                .clickable { fitnessLevel = lvl }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = lvl,
                                fontSize = 11.sp,
                                color = if (isSelected) EmeraldGreen else TextSecondary,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = practiceYears,
                        onValueChange = { practiceYears = it },
                        label = { Text("Années de pratique") },
                        modifier = Modifier.weight(1f),
                        colors = customTextFieldColors()
                    )
                    OutlinedTextField(
                        value = cyclingType,
                        onValueChange = { cyclingType = it },
                        label = { Text("Discipline principale") },
                        modifier = Modifier.weight(1.5f),
                        colors = customTextFieldColors()
                    )
                }

                OutlinedTextField(
                    value = primaryBike,
                    onValueChange = { primaryBike = it },
                    label = { Text("Vélo principal (Modèle & Marque)") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = customTextFieldColors()
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Constantes Physiologiques
        SectionHeader(title = "3. Constantes & Puissance (FTP)", badgeText = "Algorithmes", badgeColor = NeonLime)

        PlanACard(modifier = Modifier.fillMaxWidth(), glowAccent = NeonLime) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = ftpWatts,
                        onValueChange = { ftpWatts = it },
                        label = { Text("FTP (Watts)") },
                        modifier = Modifier.weight(1f).testTag("onboarding_ftp_input"),
                        colors = customTextFieldColors()
                    )
                    OutlinedTextField(
                        value = maxHr,
                        onValueChange = { maxHr = it },
                        label = { Text("FC Max (bpm)") },
                        modifier = Modifier.weight(1f),
                        colors = customTextFieldColors()
                    )
                    OutlinedTextField(
                        value = restingHr,
                        onValueChange = { restingHr = it },
                        label = { Text("FC Repos (bpm)") },
                        modifier = Modifier.weight(1f),
                        colors = customTextFieldColors()
                    )
                }

                val currentWeight = weightKg.toFloatOrNull() ?: 68.5f
                val currentFtp = ftpWatts.toIntOrNull() ?: 285
                val wKg = if (currentWeight > 0) currentFtp / currentWeight else 4.16f

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(SurfaceElevated)
                        .padding(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Ratio Poids / Puissance estimé :", color = TextSecondary, style = MaterialTheme.typography.bodyMedium)
                        Text(
                            text = "${"%.2f".format(wKg)} W/kg",
                            color = NeonLime,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black)
                        )
                    }
                }

                OutlinedTextField(
                    value = currentGoal,
                    onValueChange = { currentGoal = it },
                    label = { Text("Objectif principal de saison") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = customTextFieldColors()
                )
            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        Button(
            onClick = {
                val updated = currentProfile.copy(
                    name = name,
                    age = age.toIntOrNull() ?: 32,
                    heightCm = heightCm.toIntOrNull() ?: 178,
                    weightKg = weightKg.toFloatOrNull() ?: 68.5f,
                    biologicalSex = biologicalSex,
                    fitnessLevel = fitnessLevel,
                    practiceYears = practiceYears.toIntOrNull() ?: 6,
                    primaryBike = primaryBike,
                    cyclingType = cyclingType,
                    ftpWatts = ftpWatts.toIntOrNull() ?: 285,
                    maxHr = maxHr.toIntOrNull() ?: 188,
                    restingHrBaseline = restingHr.toIntOrNull() ?: 48,
                    currentGoal = currentGoal,
                    isOnboardingCompleted = true
                )
                onComplete(updated)
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .testTag("complete_onboarding_button"),
            colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan),
            shape = RoundedCornerShape(16.dp)
        ) {
            Text(
                text = "Valider et Lancer l'Entraîneur Plan A",
                style = MaterialTheme.typography.titleMedium.copy(
                    color = BackgroundDark,
                    fontWeight = FontWeight.Black
                )
            )
        }

        Spacer(modifier = Modifier.height(20.dp))
    }
}

@Composable
private fun customTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = ElectricCyan,
    unfocusedBorderColor = SurfaceCardBorder,
    focusedTextColor = TextPrimary,
    unfocusedTextColor = TextPrimary,
    focusedLabelColor = ElectricCyan,
    unfocusedLabelColor = TextSecondary
)
