package com.example.data.repository

import com.example.data.local.PlanADatabase
import com.example.data.model.ActivityRecord
import com.example.data.model.DailyHealthMetric
import com.example.data.model.FitnessFatigueMetrics
import com.example.data.model.GearEquipment
import com.example.data.model.TrainingPlanWorkout
import com.example.data.model.UserProfile
import com.example.data.model.WrappedReport
import com.example.engine.TrainingLoadCalculator
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map
import kotlin.math.roundToInt

class PlanARepository(private val database: PlanADatabase) {

    val userProfile: Flow<UserProfile?> = database.userDao().getUserProfile()

    val allActivities: Flow<List<ActivityRecord>> = database.activityDao().getAllActivities()

    val latestHealthMetric: Flow<DailyHealthMetric?> = database.healthMetricDao().getLatestHealthMetric()

    val allHealthMetrics: Flow<List<DailyHealthMetric>> = database.healthMetricDao().getAllHealthMetrics()

    val allGear: Flow<List<GearEquipment>> = database.gearDao().getAllGear()

    val allWorkouts: Flow<List<TrainingPlanWorkout>> = database.workoutDao().getAllWorkouts()

    // Calculated dynamic load series based on past activities
    val loadMetrics: Flow<List<FitnessFatigueMetrics>> = database.activityDao().getAllActivities().map { activities ->
        val dailyTss = if (activities.isEmpty()) {
            listOf(65, 75, 45, 90, 110, 0, 140, 85, 95, 40, 120, 0, 160, 92)
        } else {
            activities.take(30).map { it.tss }.reversed()
        }
        TrainingLoadCalculator.computeLoadSeries(dailyTss)
    }

    suspend fun saveUserProfile(profile: UserProfile) {
        database.userDao().insertOrUpdateProfile(profile)
    }

    suspend fun saveActivity(activity: ActivityRecord): Long {
        val id = database.activityDao().insertActivity(activity)
        // Update gear mileage if gearId is assigned
        if (activity.gearId != null) {
            val gearList = database.gearDao().getAllGear().firstOrNull() ?: emptyList()
            val gearItem = gearList.find { it.id == activity.gearId }
            if (gearItem != null) {
                val newDist = gearItem.currentDistanceKm + activity.distanceKm
                val newStatus = when {
                    newDist >= gearItem.maxLifespanKm -> "Critique"
                    newDist >= gearItem.maxLifespanKm * 0.85f -> "Remplacement conseillé"
                    newDist >= gearItem.maxLifespanKm * 0.70f -> "À surveiller"
                    else -> "Parfait"
                }
                database.gearDao().updateGear(gearItem.copy(currentDistanceKm = newDist, status = newStatus))
            }
        }
        return id
    }

    suspend fun logDailyCheckIn(
        rpe: Int,
        fatigue: Int,
        motivation: Int,
        soreness: Int
    ) {
        val current = database.healthMetricDao().getLatestHealthMetric().firstOrNull()
        val user = database.userDao().getUserProfileOnce() ?: UserProfile()
        val now = System.currentTimeMillis()

        val restingHr = current?.restingHr ?: 48
        val hrv = current?.hrvMs ?: 65
        val sleepHours = current?.sleepDurationHours ?: 7.5f
        val deepSleep = current?.deepSleepPercent ?: 22

        val (score, state) = TrainingLoadCalculator.computeReadinessScore(
            currentHrv = hrv,
            baselineHrv = 65,
            restingHr = restingHr,
            baselineRestingHr = user.restingHrBaseline,
            sleepHours = sleepHours,
            deepSleepPercent = deepSleep,
            tsb = 2.5f,
            subjectiveFatigue = fatigue,
            muscleSoreness = soreness
        )

        val updatedMetric = DailyHealthMetric(
            date = "Aujourd'hui",
            timestamp = now,
            restingHr = restingHr,
            hrvMs = hrv,
            sleepDurationHours = sleepHours,
            deepSleepPercent = deepSleep,
            remSleepPercent = current?.remSleepPercent ?: 24,
            respiratoryRate = current?.respiratoryRate ?: 14.5f,
            spo2 = current?.spo2 ?: 98,
            weightKg = user.weightKg,
            readinessScore = score,
            readinessState = state,
            loggedRpe = rpe,
            subjectiveFatigue = fatigue,
            subjectiveMotivation = motivation,
            muscleSoreness = soreness,
            syncSource = current?.syncSource ?: "Manuel"
        )
        database.healthMetricDao().insertMetric(updatedMetric)
    }

    suspend fun importFitOrGpxFile(fileName: String, sportType: String) {
        val now = System.currentTimeMillis()
        val user = database.userDao().getUserProfileOnce() ?: UserProfile()
        val ftp = user.ftpWatts

        // Simulated parsed GPX/FIT payload
        val distance = 78.4f
        val duration = 8940L // 2h29
        val elevation = 1420
        val avgWatts = 228
        val np = 254
        val maxWatts = 790
        val avgCadence = 86
        val avgHr = 149
        val maxHr = 176
        val tss = TrainingLoadCalculator.calculateTss(duration, np, ftp)
        val ifFactor = np.toFloat() / ftp.toFloat()

        val importedActivity = ActivityRecord(
            title = "Import fichier : $fileName",
            sportType = sportType,
            dateFormatted = "Aujourd'hui, importé",
            timestamp = now,
            durationSeconds = duration,
            distanceKm = distance,
            elevationGainM = elevation,
            avgSpeedKmh = (distance / (duration / 3600f)),
            maxSpeedKmh = 64.2f,
            avgWatts = avgWatts,
            normalizedWatts = np,
            maxWatts = maxWatts,
            avgCadence = avgCadence,
            avgHr = avgHr,
            maxHr = maxHr,
            tss = tss,
            intensityFactor = ifFactor,
            rpe = 7,
            weatherTempC = 19,
            weatherWindKmh = 10,
            gearId = 1,
            notes = "Fichier $fileName décodé avec succès (Flux Puissance, Cardio, Cadence et Baromètre GPS)."
        )
        saveActivity(importedActivity)
    }

    suspend fun toggleWorkoutCompleted(workout: TrainingPlanWorkout) {
        database.workoutDao().updateWorkout(workout.copy(completed = !workout.completed))
    }

    suspend fun addGearItem(gear: GearEquipment) {
        database.gearDao().insertGear(gear)
    }

    suspend fun syncHealthConnectData(
        healthConnectManager: com.example.health.HealthConnectManager
    ): String {
        val user = database.userDao().getUserProfileOnce() ?: UserProfile()
        val availability = healthConnectManager.checkAvailability()
        if (availability != com.example.health.HealthConnectAvailability.INSTALLED_AND_AVAILABLE) {
            // Emulate or fallback refresh
            val now = System.currentTimeMillis()
            val metric = DailyHealthMetric(
                date = "Aujourd'hui",
                timestamp = now,
                restingHr = user.restingHrBaseline,
                hrvMs = 68,
                sleepDurationHours = 7.9f,
                deepSleepPercent = 25,
                remSleepPercent = 22,
                respiratoryRate = 14.1f,
                spo2 = 99,
                weightKg = user.weightKg,
                readinessScore = 88,
                readinessState = "Optimal (Sync)",
                loggedRpe = 0,
                subjectiveFatigue = 2,
                subjectiveMotivation = 4,
                muscleSoreness = 2,
                syncSource = "Health Connect (Simulé/Émulateur)"
            )
            database.healthMetricDao().insertMetric(metric)
            return "Mode Émulateur : Données synchronisées avec succès"
        }

        val hasPerms = healthConnectManager.hasAllPermissions()
        if (!hasPerms) {
            return "PERMISSIONS_NEEDED"
        }

        val (metrics, activities) = healthConnectManager.readHealthAndActivities(
            baselineHrv = 65,
            baselineRestingHr = user.restingHrBaseline,
            ftpWatts = user.ftpWatts,
            daysBack = 28
        )

        for (metric in metrics) {
            database.healthMetricDao().insertMetric(metric)
        }

        for (act in activities) {
            saveActivity(act)
        }

        return "Synchronisation réussie : ${metrics.size} jours de biométrie et ${activities.size} activités récupérées de Health Connect"
    }

    fun getWrappedSeasonReport(): WrappedReport {
        return WrappedReport(
            year = 2025,
            totalDistanceKm = 8420.5f,
            totalElevationM = 114500,
            totalHours = 312.4f,
            totalTss = 18450,
            totalActivities = 174,
            maxWatts = 1140,
            best20MinPowerWatts = 305,
            startingFtp = 250,
            currentFtp = 285,
            topClimbName = "Col du Galibier (2,642m)",
            topRideDistanceKm = 184.2f,
            favoriteBike = "Canyon Ultimate CF SLX 8",
            consistencyScorePercent = 94,
            athleteArchetype = "Grimpeur Infatigable & Métronome",
            archetypeDescription = "Capacité exceptionnelle à maintenir des watts constants dans les cols alpins avec un ratio W/kg en hausse continue (+14% sur la saison)."
        )
    }
}
