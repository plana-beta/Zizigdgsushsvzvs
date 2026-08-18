package com.example.health

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.util.Log
import androidx.health.connect.client.HealthConnectClient
import androidx.health.connect.client.permission.HealthPermission
import androidx.health.connect.client.records.ExerciseSessionRecord
import androidx.health.connect.client.records.HeartRateRecord
import androidx.health.connect.client.records.HeartRateVariabilityRmssdRecord
import androidx.health.connect.client.records.OxygenSaturationRecord
import androidx.health.connect.client.records.RespiratoryRateRecord
import androidx.health.connect.client.records.RestingHeartRateRecord
import androidx.health.connect.client.records.SleepSessionRecord
import androidx.health.connect.client.records.StepsRecord
import androidx.health.connect.client.request.ReadRecordsRequest
import androidx.health.connect.client.time.TimeRangeFilter
import com.example.data.model.ActivityRecord
import com.example.data.model.DailyHealthMetric
import com.example.engine.TrainingLoadCalculator
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

enum class HealthConnectAvailability {
    INSTALLED_AND_AVAILABLE,
    UPDATE_REQUIRED,
    NOT_SUPPORTED
}

class HealthConnectManager(private val context: Context) {

    private val TAG = "HealthConnectManager"

    val healthConnectClient: HealthConnectClient? by lazy {
        if (HealthConnectClient.getSdkStatus(context) == HealthConnectClient.SDK_AVAILABLE) {
            HealthConnectClient.getOrCreate(context)
        } else {
            null
        }
    }

    val permissions = setOf(
        HealthPermission.getReadPermission(HeartRateRecord::class),
        HealthPermission.getReadPermission(RestingHeartRateRecord::class),
        HealthPermission.getReadPermission(HeartRateVariabilityRmssdRecord::class),
        HealthPermission.getReadPermission(SleepSessionRecord::class),
        HealthPermission.getReadPermission(ExerciseSessionRecord::class),
        HealthPermission.getReadPermission(StepsRecord::class),
        HealthPermission.getReadPermission(OxygenSaturationRecord::class),
        HealthPermission.getReadPermission(RespiratoryRateRecord::class)
    )

    fun checkAvailability(): HealthConnectAvailability {
        val status = HealthConnectClient.getSdkStatus(context)
        return when (status) {
            HealthConnectClient.SDK_AVAILABLE -> HealthConnectAvailability.INSTALLED_AND_AVAILABLE
            HealthConnectClient.SDK_UNAVAILABLE_PROVIDER_UPDATE_REQUIRED -> HealthConnectAvailability.UPDATE_REQUIRED
            else -> HealthConnectAvailability.NOT_SUPPORTED
        }
    }

    suspend fun hasAllPermissions(): Boolean {
        val client = healthConnectClient ?: return false
        return try {
            val granted = client.permissionController.getGrantedPermissions()
            granted.containsAll(permissions)
        } catch (e: Exception) {
            Log.e(TAG, "Error checking permissions: ${e.message}")
            false
        }
    }

    fun getHealthConnectStoreIntent(): Intent {
        val uri = Uri.parse("market://details?id=com.google.android.apps.healthdata&url=healthconnect%3A%2F%2Fonboarding")
        return Intent(Intent.ACTION_VIEW, uri).apply {
            setPackage("com.android.vending")
            putExtra("overlay", true)
            putExtra("callerId", context.packageName)
        }
    }

    suspend fun readHealthAndActivities(
        baselineHrv: Int = 65,
        baselineRestingHr: Int = 48,
        ftpWatts: Int = 285,
        daysBack: Long = 28
    ): Pair<List<DailyHealthMetric>, List<ActivityRecord>> {
        val client = healthConnectClient ?: return Pair(emptyList(), emptyList())

        val endTime = Instant.now()
        val startTime = endTime.minus(Duration.ofDays(daysBack))
        val timeRangeFilter = TimeRangeFilter.between(startTime, endTime)

        // Read all records in time range
        val restingHrRecords = try {
            client.readRecords(
                ReadRecordsRequest(
                    recordType = RestingHeartRateRecord::class,
                    timeRangeFilter = timeRangeFilter
                )
            ).records
        } catch (e: Exception) {
            Log.e(TAG, "Error reading RestingHeartRateRecord: ${e.message}")
            emptyList()
        }

        val hrvRecords = try {
            client.readRecords(
                ReadRecordsRequest(
                    recordType = HeartRateVariabilityRmssdRecord::class,
                    timeRangeFilter = timeRangeFilter
                )
            ).records
        } catch (e: Exception) {
            Log.e(TAG, "Error reading HeartRateVariabilityRmssdRecord: ${e.message}")
            emptyList()
        }

        val sleepRecords = try {
            client.readRecords(
                ReadRecordsRequest(
                    recordType = SleepSessionRecord::class,
                    timeRangeFilter = timeRangeFilter
                )
            ).records
        } catch (e: Exception) {
            Log.e(TAG, "Error reading SleepSessionRecord: ${e.message}")
            emptyList()
        }

        val oxygenRecords = try {
            client.readRecords(
                ReadRecordsRequest(
                    recordType = OxygenSaturationRecord::class,
                    timeRangeFilter = timeRangeFilter
                )
            ).records
        } catch (e: Exception) {
            Log.e(TAG, "Error reading OxygenSaturationRecord: ${e.message}")
            emptyList()
        }

        val respiratoryRecords = try {
            client.readRecords(
                ReadRecordsRequest(
                    recordType = RespiratoryRateRecord::class,
                    timeRangeFilter = timeRangeFilter
                )
            ).records
        } catch (e: Exception) {
            Log.e(TAG, "Error reading RespiratoryRateRecord: ${e.message}")
            emptyList()
        }

        val exerciseRecords = try {
            client.readRecords(
                ReadRecordsRequest(
                    recordType = ExerciseSessionRecord::class,
                    timeRangeFilter = timeRangeFilter
                )
            ).records
        } catch (e: Exception) {
            Log.e(TAG, "Error reading ExerciseSessionRecord: ${e.message}")
            emptyList()
        }

        val zone = ZoneId.systemDefault()
        val dateFormatter = DateTimeFormatter.ISO_LOCAL_DATE

        // Group by LocalDate
        val daysList = (0..daysBack).map { LocalDate.now().minusDays(it) }
        val dailyMetrics = mutableListOf<DailyHealthMetric>()

        for (day in daysList) {
            val dateStr = day.format(dateFormatter)

            // Resting HR for day
            val dayRestingHr = restingHrRecords.filter {
                it.time.atZone(zone).toLocalDate() == day
            }.map { it.beatsPerMinute.toInt() }.average().takeIf { !it.isNaN() }?.toInt() ?: baselineRestingHr

            // HRV for day
            val dayHrv = hrvRecords.filter {
                it.time.atZone(zone).toLocalDate() == day
            }.map { it.heartRateVariabilityMillis }.average().takeIf { !it.isNaN() }?.toInt() ?: baselineHrv

            // Sleep for day
            val daySleep = sleepRecords.filter {
                it.startTime.atZone(zone).toLocalDate() == day || it.endTime.atZone(zone).toLocalDate() == day
            }
            val totalSleepMinutes = if (daySleep.isNotEmpty()) {
                daySleep.sumOf { Duration.between(it.startTime, it.endTime).toMinutes() }.toFloat()
            } else {
                450f
            }
            val sleepHours = (totalSleepMinutes / 60f).coerceIn(4.0f, 11.0f)

            val daySpO2 = oxygenRecords.filter {
                it.time.atZone(zone).toLocalDate() == day
            }.map { it.percentage.value }.average().takeIf { !it.isNaN() }?.toInt() ?: 98

            val dayRespRate = respiratoryRecords.filter {
                it.time.atZone(zone).toLocalDate() == day
            }.map { it.rate }.average().takeIf { !it.isNaN() }?.toFloat() ?: 14.5f

            // Compute Readiness Score using algorithm
            val (readinessScore, readinessState) = TrainingLoadCalculator.computeReadinessScore(
                currentHrv = dayHrv,
                baselineHrv = baselineHrv,
                restingHr = dayRestingHr,
                baselineRestingHr = baselineRestingHr,
                sleepHours = sleepHours,
                deepSleepPercent = 22,
                tsb = 2.0f,
                subjectiveFatigue = 2,
                muscleSoreness = 2
            )

            dailyMetrics.add(
                DailyHealthMetric(
                    date = dateStr,
                    timestamp = day.atStartOfDay(zone).toInstant().toEpochMilli(),
                    restingHr = dayRestingHr,
                    hrvMs = dayHrv,
                    sleepDurationHours = sleepHours,
                    deepSleepPercent = 22,
                    remSleepPercent = 24,
                    respiratoryRate = dayRespRate,
                    spo2 = daySpO2,
                    weightKg = 68.5f,
                    readinessScore = readinessScore,
                    readinessState = readinessState,
                    loggedRpe = 0,
                    subjectiveFatigue = 2,
                    subjectiveMotivation = 4,
                    muscleSoreness = 2,
                    syncSource = "Health Connect"
                )
            )
        }

        // Convert exercise records into ActivityRecord
        val activities = exerciseRecords.mapIndexed { idx, record ->
            val durationSeconds = Duration.between(record.startTime, record.endTime).seconds.coerceAtLeast(300L)
            val sportType = mapExerciseType(record.exerciseType)
            val actDate = record.startTime.atZone(zone).toLocalDate().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))

            // Estimated wattage & TSS
            val estimatedNormalizedWatts = when (sportType) {
                "Cyclisme", "Gravel", "Home Trainer" -> (ftpWatts * 0.78f).toInt()
                else -> (ftpWatts * 0.70f).toInt()
            }
            val tss = TrainingLoadCalculator.calculateTss(durationSeconds, estimatedNormalizedWatts, ftpWatts)
            val ifFactor = estimatedNormalizedWatts.toFloat() / ftpWatts.toFloat()

            ActivityRecord(
                id = 0,
                title = record.title?.takeIf { it.isNotBlank() } ?: "$sportType Health Connect",
                sportType = sportType,
                dateFormatted = actDate,
                timestamp = record.startTime.toEpochMilli(),
                durationSeconds = durationSeconds,
                distanceKm = 0f,
                elevationGainM = 0,
                avgSpeedKmh = 0f,
                maxSpeedKmh = 0f,
                avgWatts = (estimatedNormalizedWatts * 0.92f).toInt(),
                normalizedWatts = estimatedNormalizedWatts,
                maxWatts = (estimatedNormalizedWatts * 1.5f).toInt(),
                avgCadence = 85,
                avgHr = 145,
                maxHr = 172,
                tss = tss,
                intensityFactor = ifFactor,
                rpe = 7,
                weatherTempC = 19,
                weatherWindKmh = 10,
                gearId = 1,
                notes = "Synchronisé automatiquement depuis Health Connect."
            )
        }

        return Pair(dailyMetrics, activities)
    }

    private fun mapExerciseType(healthConnectType: Int): String {
        return when (healthConnectType) {
            ExerciseSessionRecord.EXERCISE_TYPE_RUNNING,
            ExerciseSessionRecord.EXERCISE_TYPE_RUNNING_TREADMILL -> "Course à pied"
            ExerciseSessionRecord.EXERCISE_TYPE_BIKING,
            ExerciseSessionRecord.EXERCISE_TYPE_BIKING_STATIONARY -> "Cyclisme"
            ExerciseSessionRecord.EXERCISE_TYPE_SWIMMING_POOL,
            ExerciseSessionRecord.EXERCISE_TYPE_SWIMMING_OPEN_WATER -> "Natation"
            ExerciseSessionRecord.EXERCISE_TYPE_WEIGHTLIFTING,
            ExerciseSessionRecord.EXERCISE_TYPE_STRENGTH_TRAINING -> "Renforcement"
            ExerciseSessionRecord.EXERCISE_TYPE_HIKING -> "Randonnée"
            ExerciseSessionRecord.EXERCISE_TYPE_WALKING -> "Marche"
            else -> "Autre"
        }
    }
}
