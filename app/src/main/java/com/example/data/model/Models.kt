package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profiles")
data class UserProfile(
    @PrimaryKey val id: Int = 1,
    val name: String = "Alexandre V.",
    val age: Int = 32,
    val heightCm: Int = 178,
    val weightKg: Float = 68.5f,
    val biologicalSex: String = "Homme", // Homme / Femme
    val fitnessLevel: String = "Intermédiaire / Avancé", // Débutant, Intermédiaire, Avancé, Élite
    val practiceYears: Int = 6,
    val sportsPracticed: String = "Cyclisme sur route, Gravel, Home Trainer, Course à pied",
    val primaryBike: String = "Canyon Ultimate CF SLX 8",
    val cyclingType: String = "Route & Haute Montagne", // Route, Gravel, VTT, CLM, Vélotaf
    val ftpWatts: Int = 285,
    val maxHr: Int = 188,
    val restingHrBaseline: Int = 48,
    val dailyAvailabilityHours: Float = 1.5f,
    val currentGoal: String = "Gran Fondo des Alpes & Passage à 300W FTP",
    val isOnboardingCompleted: Boolean = true,
    val healthConnectSyncEnabled: Boolean = true
)

@Entity(tableName = "daily_health_metrics")
data class DailyHealthMetric(
    @PrimaryKey val date: String, // Format: YYYY-MM-DD
    val timestamp: Long,
    val restingHr: Int,
    val hrvMs: Int, // rMSSD in ms
    val sleepDurationHours: Float,
    val deepSleepPercent: Int,
    val remSleepPercent: Int,
    val respiratoryRate: Float,
    val spo2: Int,
    val weightKg: Float,
    val readinessScore: Int, // 0 to 100
    val readinessState: String, // "Optimal", "Récupération Recommandée", "Charge Modérée", "Épuisement"
    val loggedRpe: Int = 0, // 1 to 10 subjective
    val subjectiveFatigue: Int = 2, // 1 to 5
    val subjectiveMotivation: Int = 4, // 1 to 5
    val muscleSoreness: Int = 2, // 1 to 5
    val syncSource: String = "Health Connect" // "Health Connect", "Apple Health", "Manuel"
)

@Entity(tableName = "activities")
data class ActivityRecord(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val sportType: String, // "Cyclisme", "Gravel", "Home Trainer", "Course à pied", "Natation"
    val dateFormatted: String,
    val timestamp: Long,
    val durationSeconds: Long,
    val distanceKm: Float,
    val elevationGainM: Int,
    val avgSpeedKmh: Float,
    val maxSpeedKmh: Float,
    val avgWatts: Int,
    val normalizedWatts: Int, // NP
    val maxWatts: Int,
    val avgCadence: Int,
    val avgHr: Int,
    val maxHr: Int,
    val tss: Int, // Training Stress Score
    val intensityFactor: Float, // IF (NP / FTP)
    val rpe: Int, // Rate of Perceived Exertion (1-10)
    val weatherTempC: Int,
    val weatherWindKmh: Int,
    val gearId: Long? = 1,
    val notes: String = ""
)

@Entity(tableName = "gear_items")
data class GearEquipment(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val type: String, // "Vélo", "Chaîne", "Pneu Avant", "Pneu Arrière", "Plaquettes Frein", "Cassette"
    val bikeName: String,
    val purchaseDate: String,
    val currentDistanceKm: Float,
    val maxLifespanKm: Float,
    val status: String, // "Parfait", "À surveiller", "Remplacement conseillé", "Critique"
    val lastServiceDate: String,
    val notes: String = ""
) {
    val wearPercent: Float
        get() = (currentDistanceKm / maxLifespanKm * 100f).coerceIn(0f, 100f)
}

@Entity(tableName = "training_workouts")
data class TrainingPlanWorkout(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dayOfWeek: String, // "Lundi", "Mardi", etc.
    val title: String,
    val workoutType: String, // "Endurance Z2", "Sweet Spot", "VO2 Max", "Récupération Active", "Seuil FTP", "Force & Cadence"
    val targetDurationMinutes: Int,
    val targetTss: Int,
    val targetWattsMin: Int,
    val targetWattsMax: Int,
    val targetCadence: Int,
    val description: String,
    val completed: Boolean = false
)

data class FitnessFatigueMetrics(
    val date: String,
    val ctl: Float, // Chronic Training Load (Fitness - 42d exp average)
    val atl: Float, // Acute Training Load (Fatigue - 7d exp average)
    val tsb: Float, // Training Stress Balance (Form = CTL - ATL)
    val acwr: Float, // Acute:Chronic Workload Ratio (ATL / CTL)
    val monotony: Float, // Training variability
    val strain: Float, // Weekly load strain
    val formStatus: String // "En Forme (Pic)", "Neutre", "Fatigue Aiguë", "Risque de Surtension", "Sous-entraînement"
)

data class WrappedReport(
    val year: Int = 2025,
    val totalDistanceKm: Float = 8420.5f,
    val totalElevationM: Int = 114500,
    val totalHours: Float = 312.4f,
    val totalTss: Int = 18450,
    val totalActivities: Int = 174,
    val maxWatts: Int = 1140,
    val best20MinPowerWatts: Int = 305,
    val startingFtp: Int = 250,
    val currentFtp: Int = 285,
    val topClimbName: String = "Col du Galibier (2,642m)",
    val topRideDistanceKm: Float = 184.2f,
    val favoriteBike: String = "Canyon Ultimate CF SLX 8",
    val consistencyScorePercent: Int = 94,
    val athleteArchetype: String = "Grimpeur Infatigable & Métronome",
    val archetypeDescription: String = "Capacité exceptionnelle à maintenir des watts constants dans les cols alpins avec un ratio W/kg en hausse continue."
)
