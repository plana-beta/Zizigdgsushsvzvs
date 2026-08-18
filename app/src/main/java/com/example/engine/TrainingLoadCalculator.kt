package com.example.engine

import com.example.data.model.DailyHealthMetric
import com.example.data.model.FitnessFatigueMetrics
import com.example.data.model.UserProfile
import kotlin.math.exp
import kotlin.math.roundToInt

data class PowerZone(
    val zoneNumber: Int,
    val name: String,
    val rangeMinWatts: Int,
    val rangeMaxWatts: Int,
    val percentFtpMin: Int,
    val percentFtpMax: Int,
    val colorHex: Long,
    val description: String
)

data class HeartRateZone(
    val zoneNumber: Int,
    val name: String,
    val rangeMinBpm: Int,
    val rangeMaxBpm: Int,
    val colorHex: Long,
    val description: String
)

object TrainingLoadCalculator {

    // Coggan 7 Power Zones
    fun calculatePowerZones(ftp: Int): List<PowerZone> {
        val safeFtp = if (ftp <= 0) 250 else ftp
        return listOf(
            PowerZone(
                zoneNumber = 1,
                name = "Z1 - Récupération Active",
                rangeMinWatts = 0,
                rangeMaxWatts = (safeFtp * 0.55f).roundToInt(),
                percentFtpMin = 0,
                percentFtpMax = 55,
                colorHex = 0xFF81D4FA,
                description = "Moins de 55% FTP. Favorise la circulation sanguine et l'élimination des toxines sans créer de fatigue."
            ),
            PowerZone(
                zoneNumber = 2,
                name = "Z2 - Endurance Fondamentale",
                rangeMinWatts = (safeFtp * 0.56f).roundToInt(),
                rangeMaxWatts = (safeFtp * 0.75f).roundToInt(),
                percentFtpMin = 56,
                percentFtpMax = 75,
                colorHex = 0xFF4CAF50,
                description = "56% - 75% FTP. Développement mitochondrial, oxydation des graisses et volume de base indispensable."
            ),
            PowerZone(
                zoneNumber = 3,
                name = "Z3 - Tempo Aérobie",
                rangeMinWatts = (safeFtp * 0.76f).roundToInt(),
                rangeMaxWatts = (safeFtp * 0.90f).roundToInt(),
                percentFtpMin = 76,
                percentFtpMax = 90,
                colorHex = 0xFFFFEB3B,
                description = "76% - 90% FTP. Allure soutenue, utilisation accrue du glycogène. Rythme type cyclo-sportive longue."
            ),
            PowerZone(
                zoneNumber = 4,
                name = "Z4 - Sweet Spot & Seuil FTP",
                rangeMinWatts = (safeFtp * 0.91f).roundToInt(),
                rangeMaxWatts = (safeFtp * 1.05f).roundToInt(),
                percentFtpMin = 91,
                percentFtpMax = 105,
                colorHex = 0xFFFF9800,
                description = "91% - 105% FTP. Maximise le gain de puissance au seuil lactique avec un ratio effort/bénéfice optimal."
            ),
            PowerZone(
                zoneNumber = 5,
                name = "Z5 - VO2 Max",
                rangeMinWatts = (safeFtp * 1.06f).roundToInt(),
                rangeMaxWatts = (safeFtp * 1.20f).roundToInt(),
                percentFtpMin = 106,
                percentFtpMax = 120,
                colorHex = 0xFFF44336,
                description = "106% - 120% FTP. Intervalles de 3 à 8 min pour stimuler le débit cardiaque maximal et la consommation d'O2."
            ),
            PowerZone(
                zoneNumber = 6,
                name = "Z6 - Capacité Anaérobie",
                rangeMinWatts = (safeFtp * 1.21f).roundToInt(),
                rangeMaxWatts = (safeFtp * 1.50f).roundToInt(),
                percentFtpMin = 121,
                percentFtpMax = 150,
                colorHex = 0xFF9C27B0,
                description = "121% - 150% FTP. Efforts violents de 30s à 2 min avec tolérance acide élevée."
            ),
            PowerZone(
                zoneNumber = 7,
                name = "Z7 - Puissance Neuromusculaire",
                rangeMinWatts = (safeFtp * 1.51f).roundToInt(),
                rangeMaxWatts = safeFtp * 3,
                percentFtpMin = 151,
                percentFtpMax = 300,
                colorHex = 0xFFE91E63,
                description = ">150% FTP. Sprints courts et démarrages explosifs (<15s) sollicitant les réserves phosphagènes."
            )
        )
    }

    // Karvonen 5 Heart Rate Zones
    fun calculateHeartRateZones(restingHr: Int, maxHr: Int): List<HeartRateZone> {
        val rHr = if (restingHr <= 30) 48 else restingHr
        val mHr = if (maxHr <= rHr) 190 else maxHr
        val hrr = mHr - rHr // Heart Rate Reserve

        return listOf(
            HeartRateZone(
                1, "Z1 Récupération",
                rHr + (hrr * 0.50f).roundToInt(),
                rHr + (hrr * 0.60f).roundToInt(),
                0xFF81D4FA,
                "50-60% FC Réserve. Échauffement et retour au calme."
            ),
            HeartRateZone(
                2, "Z2 Aérobie / Endurance",
                rHr + (hrr * 0.60f).roundToInt() + 1,
                rHr + (hrr * 0.70f).roundToInt(),
                0xFF4CAF50,
                "60-70% FC Réserve. Endurance de base fondamentale."
            ),
            HeartRateZone(
                3, "Z3 Aérobie Mixte",
                rHr + (hrr * 0.70f).roundToInt() + 1,
                rHr + (hrr * 0.80f).roundToInt(),
                0xFFFFEB3B,
                "70-80% FC Réserve. Rythme soutenu et travail cardio efficace."
            ),
            HeartRateZone(
                4, "Z4 Seuil Lactique",
                rHr + (hrr * 0.80f).roundToInt() + 1,
                rHr + (hrr * 0.90f).roundToInt(),
                0xFFFF9800,
                "80-90% FC Réserve. Proche de la fréquence critique de course."
            ),
            HeartRateZone(
                5, "Z5 Anaérobie Maximal",
                rHr + (hrr * 0.90f).roundToInt() + 1,
                mHr,
                0xFFF44336,
                "90-100% FC Réserve. Sollicitation cardiaque extrême."
            )
        )
    }

    // Compute TSS: Training Stress Score
    fun calculateTss(durationSeconds: Long, normalizedPower: Int, ftp: Int): Int {
        if (ftp <= 0 || durationSeconds <= 0) return 0
        val intensityFactor = normalizedPower.toFloat() / ftp.toFloat()
        val tss = (durationSeconds * normalizedPower * intensityFactor) / (ftp * 3600f) * 100f
        return tss.roundToInt()
    }

    // Compute Banister model fitness / fatigue / form curves
    fun computeLoadSeries(dailyTssList: List<Int>, initialCtl: Float = 62f, initialAtl: Float = 68f): List<FitnessFatigueMetrics> {
        val result = mutableListOf<FitnessFatigueMetrics>()
        var currentCtl = initialCtl
        var currentAtl = initialAtl

        // Exponential smoothing decay constants
        // CTL time constant = 42 days -> factor = 1 - exp(-1/42) approx 0.0235
        // ATL time constant = 7 days -> factor = 1 - exp(-1/7) approx 0.133
        val ctlDecay = 1f - exp(-1f / 42f)
        val atlDecay = 1f - exp(-1f / 7f)

        dailyTssList.forEachIndexed { index, tss ->
            currentCtl += (tss - currentCtl) * ctlDecay
            currentAtl += (tss - currentAtl) * atlDecay
            val tsb = currentCtl - currentAtl
            val acwr = if (currentCtl > 5f) currentAtl / currentCtl else 1.0f

            val formStatus = when {
                tsb > 15f -> "Fraîcheur Élevée (Pic)"
                tsb in 5f..15f -> "Optimal / Performance"
                tsb in -10f..5f -> "Entraînement Productif"
                tsb in -25f..-10f -> "Fatigue Aiguë Accumulée"
                else -> "Surcharge / Risque Surtension"
            }

            result.add(
                FitnessFatigueMetrics(
                    date = "J-$index",
                    ctl = currentCtl,
                    atl = currentAtl,
                    tsb = tsb,
                    acwr = acwr,
                    monotony = 1.2f,
                    strain = currentAtl * 1.2f,
                    formStatus = formStatus
                )
            )
        }
        return result
    }

    // Comprehensive Daily Readiness Score Calculation (0 to 100)
    fun computeReadinessScore(
        currentHrv: Int,
        baselineHrv: Int = 65,
        restingHr: Int,
        baselineRestingHr: Int = 48,
        sleepHours: Float,
        deepSleepPercent: Int,
        tsb: Float,
        subjectiveFatigue: Int, // 1 (great) to 5 (exhausted)
        muscleSoreness: Int // 1 (fresh) to 5 (very sore)
    ): Pair<Int, String> {
        var score = 50f

        // HRV Impact (higher is better for parasympathetic recovery)
        val hrvRatio = (currentHrv.toFloat() / baselineHrv.coerceAtLeast(20)).coerceIn(0.6f, 1.4f)
        score += (hrvRatio - 1.0f) * 40f // +/- up to 16 pts

        // Resting HR Impact (lower is better, elevated indicates fatigue/illness)
        val rhrDelta = restingHr - baselineRestingHr
        if (rhrDelta <= -2) score += 6f
        else if (rhrDelta in -1..2) score += 2f
        else if (rhrDelta in 3..6) score -= 8f
        else score -= 18f

        // Sleep Duration & Quality
        if (sleepHours >= 8.0f) score += 14f
        else if (sleepHours >= 7.0f) score += 9f
        else if (sleepHours >= 6.0f) score += 2f
        else score -= 12f

        if (deepSleepPercent >= 20) score += 6f
        else if (deepSleepPercent < 12) score -= 6f

        // Form (TSB) Impact
        if (tsb > 5f) score += 8f
        else if (tsb in -10f..5f) score += 4f
        else if (tsb in -25f..-10f) score -= 6f
        else score -= 14f

        // Subjective Feedback
        score -= (subjectiveFatigue - 1) * 3.5f
        score -= (muscleSoreness - 1) * 3.0f

        val finalScore = score.roundToInt().coerceIn(10, 99)

        val state = when {
            finalScore >= 85 -> "Excellente Récupération (Zone Verte)"
            finalScore >= 70 -> "Bonne Disponibilité (Feu Vert)"
            finalScore >= 55 -> "Capacité Modérée (Zone Orange)"
            finalScore >= 40 -> "Fatigue Détectée (Charge Légère)"
            else -> "Repos Recommandé (Alerte Rouge)"
        }

        return Pair(finalScore, state)
    }

    // Generate Adaptive AI Coach Prompt Advice
    fun generateCoachAdvice(
        readinessScore: Int,
        tsb: Float,
        acwr: Float,
        user: UserProfile,
        latestMetric: DailyHealthMetric
    ): String {
        return when {
            readinessScore >= 80 && tsb >= -10f -> {
                "Système autonome à 100% : Ton VFC (${latestMetric.hrvMs} ms) et ton sommeil profond sont excellents. TSB à ${"%.1f".format(tsb)}. C'est le moment idéal pour une séance qualitative intense (Sweet Spot ou VO2 Max à ${user.ftpWatts}W)."
            }
            readinessScore in 65..79 && acwr <= 1.3f -> {
                "Condition stable : Ton corps absorbe bien la charge (ACWR ${"%.2f".format(acwr)}). Privilégie une sortie en Endurance Z2 soutenue (160-${(user.ftpWatts * 0.75f).roundToInt()}W) ou tempo régulier sans sprint violent."
            }
            acwr > 1.4f || tsb < -20f -> {
                "Alerte de surtension : Ton ratio de charge aiguë (${"%.2f".format(acwr)}) dépasse la zone de sécurité. Risque de blessure accru. Réduis la séance d'aujourd'hui à de la récupération active Z1 (<${(user.ftpWatts * 0.55f).roundToInt()}W) ou jour de repos total."
            }
            readinessScore < 50 || latestMetric.restingHr > user.restingHrBaseline + 5 -> {
                "FC Repos élevée (${latestMetric.restingHr} bpm vs base ${user.restingHrBaseline}) et VFC diminué. Ton système nerveux parasympathique réclame du repos. Hydratation, étirements et nuit réparatrice prioritaires."
            }
            else -> {
                "Statut équilibré : Reste à l'écoute de tes sensations. Si tu te sens prêt au bout de 15 minutes d'échauffement, monte progressivement vers la zone Z3 (210-${(user.ftpWatts * 0.88f).roundToInt()}W)."
            }
        }
    }
}
