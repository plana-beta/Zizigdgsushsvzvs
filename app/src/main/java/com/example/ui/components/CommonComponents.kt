package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.FitnessFatigueMetrics
import com.example.engine.PowerZone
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
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun PlanACard(
    modifier: Modifier = Modifier,
    backgroundColor: Color = SurfaceCard,
    borderColor: Color = SurfaceCardBorder,
    glowAccent: Color? = null,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    val clickableModifier = if (onClick != null) {
        modifier.clickable { onClick() }
    } else {
        modifier
    }

    Card(
        modifier = clickableModifier
            .clip(RoundedCornerShape(18.dp))
            .border(
                width = 1.dp,
                brush = if (glowAccent != null) {
                    Brush.linearGradient(listOf(glowAccent.copy(alpha = 0.6f), borderColor))
                } else {
                    Brush.linearGradient(listOf(borderColor, borderColor.copy(alpha = 0.5f)))
                },
                shape = RoundedCornerShape(18.dp)
            ),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = backgroundColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Box(modifier = Modifier.padding(16.dp)) {
            content()
        }
    }
}

@Composable
fun SectionHeader(
    title: String,
    subtitle: String? = null,
    badgeText: String? = null,
    badgeColor: Color = ElectricCyan,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.3.sp,
                    color = TextPrimary
                )
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary),
                    modifier = Modifier.padding(top = 2.dp)
                )
            }
        }
        if (badgeText != null) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(badgeColor.copy(alpha = 0.15f))
                    .border(1.dp, badgeColor.copy(alpha = 0.4f), RoundedCornerShape(20.dp))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(
                    text = badgeText,
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = badgeColor,
                        fontWeight = FontWeight.SemiBold
                    )
                )
            }
        }
    }
}

@Composable
fun ReadinessGauge(
    score: Int,
    stateText: String,
    modifier: Modifier = Modifier,
    size: Dp = 160.dp
) {
    val animatedScore by animateFloatAsState(targetValue = score.toFloat(), label = "readiness_anim")
    val gaugeColor = when {
        score >= 80 -> EmeraldGreen
        score >= 60 -> ElectricCyan
        score >= 45 -> SunsetOrange
        else -> Color(0xFFFF5252)
    }

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier.size(size),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.size(size)) {
                val strokeWidth = 14.dp.toPx()
                val arcSize = Size(size.toPx() - strokeWidth, size.toPx() - strokeWidth)
                val topLeft = Offset(strokeWidth / 2, strokeWidth / 2)

                // Background arc (240 degrees)
                drawArc(
                    color = SurfaceCardBorder,
                    startAngle = 150f,
                    sweepAngle = 240f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )

                // Filled progress arc
                val progressSweep = (animatedScore / 100f) * 240f
                drawArc(
                    brush = Brush.sweepGradient(
                        0.0f to ElectricCyan,
                        0.5f to EmeraldGreen,
                        1.0f to gaugeColor
                    ),
                    startAngle = 150f,
                    sweepAngle = progressSweep,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "${score}",
                    style = MaterialTheme.typography.headlineLarge.copy(
                        fontSize = 38.sp,
                        fontWeight = FontWeight.Black,
                        color = TextPrimary
                    )
                )
                Text(
                    text = "/ 100",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = TextMuted,
                        fontWeight = FontWeight.Medium
                    )
                )
                Text(
                    text = "SCORE RÉCUPÉRATION",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = ElectricCyan,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp,
                        fontSize = 9.sp
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(12.dp))
                .background(gaugeColor.copy(alpha = 0.15f))
                .border(1.dp, gaugeColor.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                .padding(horizontal = 14.dp, vertical = 6.dp)
        ) {
            Text(
                text = stateText,
                style = MaterialTheme.typography.labelMedium.copy(
                    color = gaugeColor,
                    fontWeight = FontWeight.Bold
                )
            )
        }
    }
}

@Composable
fun LoadMetricsChart(
    metricsList: List<FitnessFatigueMetrics>,
    modifier: Modifier = Modifier,
    height: Dp = 160.dp
) {
    if (metricsList.isEmpty()) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .height(height)
                .background(SurfaceElevated, RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text("Données de charge en cours de calcul...", color = TextSecondary)
        }
        return
    }

    Column(modifier = modifier.fillMaxWidth()) {
        // Legend
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            LegendItem(label = "CTL (Fitness)", color = EmeraldGreen)
            LegendItem(label = "ATL (Fatigue)", color = SunsetOrange)
            LegendItem(label = "TSB (Forme)", color = ElectricCyan)
        }

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(height)
                .background(BackgroundDark.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                .padding(8.dp)
        ) {
            val width = size.width
            val h = size.height
            val pointsCount = metricsList.size
            if (pointsCount < 2) return@Canvas

            val stepX = width / (pointsCount - 1)
            val maxVal = (metricsList.maxOfOrNull { maxOf(it.ctl, it.atl) } ?: 100f) * 1.15f
            val minTsb = metricsList.minOfOrNull { it.tsb } ?: -30f
            val maxTsb = metricsList.maxOfOrNull { it.tsb } ?: 30f

            // Zero line for TSB
            val zeroY = h * 0.65f
            drawLine(
                color = SurfaceCardBorder,
                start = Offset(0f, zeroY),
                end = Offset(width, zeroY),
                strokeWidth = 1.dp.toPx()
            )

            // Draw TSB bars
            metricsList.forEachIndexed { i, m ->
                val x = i * stepX
                val tsbBarHeight = (m.tsb / (maxOf(maxTsb.coerceAtLeast(10f), -minTsb.coerceAtLeast(10f)) * 2f)) * (h * 0.4f)
                val barY = zeroY - tsbBarHeight
                val barColor = if (m.tsb >= 0) ElectricCyan.copy(alpha = 0.5f) else SunsetOrange.copy(alpha = 0.5f)

                drawLine(
                    color = barColor,
                    start = Offset(x, zeroY),
                    end = Offset(x, barY),
                    strokeWidth = 4.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }

            // Draw CTL line (Emerald)
            val ctlPath = Path()
            val atlPath = Path()

            metricsList.forEachIndexed { i, m ->
                val x = i * stepX
                val ctlY = h - (m.ctl / maxVal) * (h * 0.85f)
                val atlY = h - (m.atl / maxVal) * (h * 0.85f)

                if (i == 0) {
                    ctlPath.moveTo(x, ctlY)
                    atlPath.moveTo(x, atlY)
                } else {
                    ctlPath.lineTo(x, ctlY)
                    atlPath.lineTo(x, atlY)
                }
            }

            drawPath(
                path = ctlPath,
                color = EmeraldGreen,
                style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round)
            )

            drawPath(
                path = atlPath,
                color = SunsetOrange,
                style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round)
            )
        }
    }
}

@Composable
private fun LegendItem(label: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                color = TextSecondary,
                fontWeight = FontWeight.Medium
            )
        )
    }
}

@Composable
fun HealthMetricTile(
    title: String,
    value: String,
    unit: String,
    subtitle: String,
    accentColor: Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier
) {
    PlanACard(
        modifier = modifier,
        glowAccent = accentColor
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium.copy(color = TextSecondary)
                )
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(accentColor.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = accentColor,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Black,
                        color = TextPrimary
                    )
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = unit,
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = accentColor,
                        fontWeight = FontWeight.Bold
                    ),
                    modifier = Modifier.padding(bottom = 2.dp)
                )
            }

            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall.copy(color = TextMuted)
            )
        }
    }
}

@Composable
fun PowerZonesList(
    zones: List<PowerZone>,
    userFtp: Int,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        zones.forEach { zone ->
            val zoneColor = Color(zone.colorHex)
            PlanACard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                backgroundColor = SurfaceElevated
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(12.dp, 36.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(zoneColor)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = zone.name,
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary
                                )
                            )
                            Text(
                                text = "${zone.percentFtpMin}% - ${zone.percentFtpMax}% FTP • ${zone.description}",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = TextSecondary,
                                    fontSize = 11.sp
                                ),
                                maxLines = 1
                            )
                        }
                    }
                    Text(
                        text = "${zone.rangeMinWatts} - ${zone.rangeMaxWatts} W",
                        style = MaterialTheme.typography.titleSmall.copy(
                            color = zoneColor,
                            fontWeight = FontWeight.Black
                        )
                    )
                }
            }
        }
    }
}
