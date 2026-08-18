package com.example.ui.screens.wrapped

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
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.DirectionsBike
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Landscape
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import com.example.data.model.WrappedReport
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
fun WrappedScreen(
    userProfile: UserProfile,
    wrapped: WrappedReport,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundDark)
            .verticalScroll(scrollState)
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        // Hero Gradient Season Card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(
                    Brush.verticalGradient(
                        listOf(PowerPurple.copy(alpha = 0.25f), ElectricCyan.copy(alpha = 0.15f), SurfaceCard)
                    )
                )
                .border(
                    width = 1.5.dp,
                    brush = Brush.linearGradient(listOf(PowerPurple, ElectricCyan, NeonLime)),
                    shape = RoundedCornerShape(24.dp)
                )
                .padding(24.dp)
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
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(PowerPurple),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = "Wrapped",
                                tint = BackgroundDark,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "PLAN A WRAPPED",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = PowerPurple,
                                    fontWeight = FontWeight.Black,
                                    letterSpacing = 1.5.sp
                                )
                            )
                            Text(
                                text = "Saison ${wrapped.year}",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.Black,
                                    color = TextPrimary
                                )
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(NeonLime.copy(alpha = 0.2f))
                            .border(1.dp, NeonLime, RoundedCornerShape(10.dp))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "${wrapped.consistencyScorePercent}% Régularité",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = NeonLime,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                // Athlete Archetype Box
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(SurfaceElevated.copy(alpha = 0.8f))
                        .padding(14.dp)
                ) {
                    Column {
                        Text(
                            text = "TON PROFIL D'ATHLÈTE 2025",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = ElectricCyan,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp,
                                fontSize = 10.sp
                            )
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = wrapped.athleteArchetype,
                            style = MaterialTheme.typography.titleMedium.copy(
                                color = TextPrimary,
                                fontWeight = FontWeight.Black
                            )
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = wrapped.archetypeDescription,
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = TextSecondary,
                                lineHeight = 18.sp
                            )
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Big Numbers Grid
        SectionHeader(
            title = "Les Chiffres Majeurs de l'Année",
            subtitle = "Volume, dénivelé et intensité cumulés"
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            WrappedStatCard(
                title = "Distance Totale",
                value = "${"%.0f".format(wrapped.totalDistanceKm)}",
                unit = "km",
                subtitle = "Soit ~170 sorties",
                color = ElectricCyan,
                icon = Icons.Default.Speed,
                modifier = Modifier.weight(1f)
            )
            WrappedStatCard(
                title = "Dénivelé Positif",
                value = "${wrapped.totalElevationM / 1000}k",
                unit = "m D+",
                subtitle = "13x l'Everest !",
                color = EmeraldGreen,
                icon = Icons.Default.Landscape,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            WrappedStatCard(
                title = "Temps de Selle",
                value = "${"%.0f".format(wrapped.totalHours)}",
                unit = "heures",
                subtitle = "39 min/jour en moyenne",
                color = PowerPurple,
                icon = Icons.Default.Timer,
                modifier = Modifier.weight(1f)
            )
            WrappedStatCard(
                title = "Charge TSS",
                value = "${wrapped.totalTss}",
                unit = "pts",
                subtitle = "Modèle Banister",
                color = SunsetOrange,
                icon = Icons.Default.TrendingUp,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Progression FTP & Records de Puissance
        SectionHeader(
            title = "Progression & Puissance de Pointe",
            subtitle = "Gains physiologiques mesurés",
            badgeText = "+${wrapped.currentFtp - wrapped.startingFtp} Watts",
            badgeColor = NeonLime
        )

        PlanACard(modifier = Modifier.fillMaxWidth(), glowAccent = NeonLime) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Évolution FTP", style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary))
                        Text(
                            text = "${wrapped.startingFtp}W  ➔  ${wrapped.currentFtp}W (+14%)",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Black,
                                color = NeonLime
                            )
                        )
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(SurfaceElevated)
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "${"%.2f".format(wrapped.currentFtp / userProfile.weightKg)} W/kg",
                            style = MaterialTheme.typography.labelMedium.copy(
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("Pic Puissance Max (Sprint)", style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary))
                        Text(text = "${wrapped.maxWatts} Watts", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = SunsetOrange))
                    }
                    Column {
                        Text("Record 20 min (Montée)", style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary))
                        Text(text = "${wrapped.best20MinPowerWatts} Watts", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = ElectricCyan))
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Highlights & Achievements
        SectionHeader(title = "Faits Marquants & Matériel")

        PlanACard(modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                HighlightRow(
                    icon = Icons.Default.EmojiEvents,
                    color = SunsetOrange,
                    title = "Plus Haute Ascension de la Saison",
                    value = wrapped.topClimbName
                )
                HighlightRow(
                    icon = Icons.Default.DirectionsBike,
                    color = EmeraldGreen,
                    title = "Plus Longue Sortie Réalisée",
                    value = "${wrapped.topRideDistanceKm} km d'une traite"
                )
                HighlightRow(
                    icon = Icons.Default.Speed,
                    color = ElectricCyan,
                    title = "Monture Favorite de l'Année",
                    value = wrapped.favoriteBike
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun WrappedStatCard(
    title: String,
    value: String,
    unit: String,
    subtitle: String,
    color: Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier
) {
    PlanACard(modifier = modifier, glowAccent = color) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = title, style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary, fontSize = 11.sp))
                Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(18.dp))
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.Bottom) {
                Text(text = value, style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Black, color = TextPrimary))
                Spacer(modifier = Modifier.width(4.dp))
                Text(text = unit, style = MaterialTheme.typography.labelMedium.copy(color = color, fontWeight = FontWeight.Bold), modifier = Modifier.padding(bottom = 2.dp))
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(text = subtitle, style = MaterialTheme.typography.labelSmall.copy(color = TextMuted, fontSize = 10.sp))
        }
    }
}

@Composable
private fun HighlightRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color,
    title: String,
    value: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(color.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(20.dp))
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(text = title, style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary, fontSize = 11.sp))
            Text(text = value, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = TextPrimary))
        }
    }
}
