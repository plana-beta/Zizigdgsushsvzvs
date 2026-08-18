package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.model.ActivityRecord
import com.example.data.model.DailyHealthMetric
import com.example.data.model.GearEquipment
import com.example.data.model.TrainingPlanWorkout
import com.example.data.model.UserProfile
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        UserProfile::class,
        DailyHealthMetric::class,
        ActivityRecord::class,
        GearEquipment::class,
        TrainingPlanWorkout::class
    ],
    version = 1,
    exportSchema = false
)
abstract class PlanADatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun healthMetricDao(): HealthMetricDao
    abstract fun activityDao(): ActivityDao
    abstract fun gearDao(): GearDao
    abstract fun workoutDao(): WorkoutDao

    companion object {
        @Volatile
        private var INSTANCE: PlanADatabase? = null

        fun getInstance(context: Context): PlanADatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    PlanADatabase::class.java,
                    "plan_a_master_database.db"
                ).addCallback(object : Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        super.onCreate(db)
                        CoroutineScope(Dispatchers.IO).launch {
                            INSTANCE?.seedInitialData()
                        }
                    }
                }).build()
                INSTANCE = instance
                instance
            }
        }
    }

    suspend fun seedInitialData() {
        val now = System.currentTimeMillis()
        val oneDayMs = 86_400_000L

        // 1. Athlete Profile
        userDao().insertOrUpdateProfile(
            UserProfile(
                id = 1,
                name = "Alexandre V.",
                age = 32,
                heightCm = 178,
                weightKg = 68.5f,
                biologicalSex = "Homme",
                fitnessLevel = "Intermédiaire / Avancé",
                practiceYears = 6,
                sportsPracticed = "Cyclisme sur route, Gravel, Home Trainer",
                primaryBike = "Canyon Ultimate CF SLX 8",
                cyclingType = "Route & Haute Montagne",
                ftpWatts = 285,
                maxHr = 188,
                restingHrBaseline = 48,
                dailyAvailabilityHours = 1.5f,
                currentGoal = "Gran Fondo des Alpes (175km - 4500m D+)",
                isOnboardingCompleted = true,
                healthConnectSyncEnabled = true
            )
        )

        // 2. Health Metrics (Past 14 Days)
        val sampleMetrics = (0..13).map { i ->
            val timestamp = now - (i * oneDayMs)
            val hrv = 62 + (i % 5) * 4 - (if (i == 3) 14 else 0)
            val restingHr = 47 + (if (i == 3) 5 else if (i % 2 == 0) 1 else 0)
            val sleepHours = 7.2f + (i % 3) * 0.4f - (if (i == 3) 1.5f else 0f)
            val dateStr = "2025-05-${14 - i}"

            DailyHealthMetric(
                date = dateStr,
                timestamp = timestamp,
                restingHr = restingHr,
                hrvMs = hrv,
                sleepDurationHours = sleepHours,
                deepSleepPercent = 22 + (i % 4),
                remSleepPercent = 24 + (i % 3),
                respiratoryRate = 14.2f + (i % 3) * 0.2f,
                spo2 = 98,
                weightKg = 68.5f - (i * 0.05f),
                readinessScore = if (i == 3) 54 else (78 + (i % 4) * 4).coerceIn(60, 96),
                readinessState = if (i == 3) "Fatigue Détectée" else "Bonne Disponibilité",
                loggedRpe = if (i == 3) 7 else 4,
                subjectiveFatigue = if (i == 3) 4 else 2,
                subjectiveMotivation = 4,
                muscleSoreness = if (i == 3) 4 else 2,
                syncSource = "Health Connect"
            )
        }
        healthMetricDao().insertAllMetrics(sampleMetrics)

        // 3. Activities History (Rich real-world dataset)
        val activities = listOf(
            ActivityRecord(
                title = "Ascension Col de la Madeleine & Retour Vallée",
                sportType = "Cyclisme",
                dateFormatted = "Aujourd'hui, 08:30",
                timestamp = now - (2 * 3600 * 1000),
                durationSeconds = 12480, // 3h28
                distanceKm = 94.6f,
                elevationGainM = 2150,
                avgSpeedKmh = 27.3f,
                maxSpeedKmh = 68.4f,
                avgWatts = 224,
                normalizedWatts = 258,
                maxWatts = 840,
                avgCadence = 84,
                avgHr = 148,
                maxHr = 179,
                tss = 210,
                intensityFactor = 0.905f,
                rpe = 8,
                weatherTempC = 18,
                weatherWindKmh = 12,
                gearId = 1,
                notes = "Excellentes sensations dans les 8 premiers kilomètres à 270W constants. Bonne gestion du braquet 36x30."
            ),
            ActivityRecord(
                title = "Intervalles Sweet Spot 3x15min Z4",
                sportType = "Home Trainer",
                dateFormatted = "Hier, 18:15",
                timestamp = now - oneDayMs - (3 * 3600 * 1000),
                durationSeconds = 4500, // 1h15
                distanceKm = 42.0f,
                elevationGainM = 380,
                avgSpeedKmh = 33.6f,
                maxSpeedKmh = 48.0f,
                avgWatts = 248,
                normalizedWatts = 265,
                maxWatts = 410,
                avgCadence = 91,
                avgHr = 156,
                maxHr = 174,
                tss = 92,
                intensityFactor = 0.93f,
                rpe = 7,
                weatherTempC = 20,
                weatherWindKmh = 0,
                gearId = 1,
                notes = "Séance ciblée respectée à la lettre. FC stable sur les 3 blocs (260W-265W)."
            ),
            ActivityRecord(
                title = "Sortie Endurance Fondamentale Z2 & Vélocité",
                sportType = "Cyclisme",
                dateFormatted = "Il y a 3 jours",
                timestamp = now - (3 * oneDayMs),
                durationSeconds = 10800, // 3h00
                distanceKm = 88.2f,
                elevationGainM = 720,
                avgSpeedKmh = 29.4f,
                maxSpeedKmh = 54.2f,
                avgWatts = 192,
                normalizedWatts = 205,
                maxWatts = 620,
                avgCadence = 89,
                avgHr = 132,
                maxHr = 158,
                tss = 135,
                intensityFactor = 0.72f,
                rpe = 4,
                weatherTempC = 22,
                weatherWindKmh = 18,
                gearId = 1,
                notes = "Zone 2 fluide. Respiration nasale facile et alimentation régulière (60g glucides/h)."
            ),
            ActivityRecord(
                title = "Reconnaissance Gravel Pistes & Sentiers Forestiers",
                sportType = "Gravel",
                dateFormatted = "Il y a 5 jours",
                timestamp = now - (5 * oneDayMs),
                durationSeconds = 7200, // 2h00
                distanceKm = 52.4f,
                elevationGainM = 980,
                avgSpeedKmh = 26.2f,
                maxSpeedKmh = 51.0f,
                avgWatts = 210,
                normalizedWatts = 238,
                maxWatts = 780,
                avgCadence = 82,
                avgHr = 144,
                maxHr = 172,
                tss = 128,
                intensityFactor = 0.835f,
                rpe = 6,
                weatherTempC = 16,
                weatherWindKmh = 14,
                gearId = 2,
                notes = "Terrain gras mais pneus 40mm parfaits à 2.1 bars. Bonne relance en danseuse."
            ),
            ActivityRecord(
                title = "Séance Récupération Active Z1 & Moulinage",
                sportType = "Home Trainer",
                dateFormatted = "Il y a 7 jours",
                timestamp = now - (7 * oneDayMs),
                durationSeconds = 2700, // 45min
                distanceKm = 24.5f,
                elevationGainM = 50,
                avgSpeedKmh = 32.6f,
                maxSpeedKmh = 36.0f,
                avgWatts = 135,
                normalizedWatts = 140,
                maxWatts = 190,
                avgCadence = 96,
                avgHr = 112,
                maxHr = 125,
                tss = 22,
                intensityFactor = 0.49f,
                rpe = 2,
                weatherTempC = 21,
                weatherWindKmh = 0,
                gearId = 1,
                notes = "Décrassage musculaire complet. Jambes légères après la séance."
            )
        )
        activityDao().insertAllActivities(activities)

        // 4. Garage & Components Wear
        val gear = listOf(
            GearEquipment(
                name = "Canyon Ultimate CF SLX 8 (Vélo Principal)",
                type = "Vélo",
                bikeName = "Canyon Ultimate",
                purchaseDate = "15/03/2024",
                currentDistanceKm = 4850f,
                maxLifespanKm = 30000f,
                status = "Parfait",
                lastServiceDate = "01/05/2025",
                notes = "Cadre carbone inspecté, graissage boîtier de pédalier récent."
            ),
            GearEquipment(
                name = "Chaîne Shimano Dura-Ace 12v",
                type = "Chaîne",
                bikeName = "Canyon Ultimate",
                purchaseDate = "10/01/2025",
                currentDistanceKm = 2450f,
                maxLifespanKm = 3200f,
                status = "À surveiller",
                lastServiceDate = "10/05/2025",
                notes = "Usure mesurée au calibre à 0.5%. Remplacement prévu à 0.75%."
            ),
            GearEquipment(
                name = "Pneu Arrière Continental GP5000 S TR 28mm",
                type = "Pneu Arrière",
                bikeName = "Canyon Ultimate",
                purchaseDate = "02/02/2025",
                currentDistanceKm = 3450f,
                maxLifespanKm = 4000f,
                status = "Remplacement conseillé",
                lastServiceDate = "15/04/2025",
                notes = "Témoins d'usure presque atteints. Remplacer avant le Gran Fondo."
            ),
            GearEquipment(
                name = "Pneu Avant Continental GP5000 S TR 28mm",
                type = "Pneu Avant",
                bikeName = "Canyon Ultimate",
                purchaseDate = "02/02/2025",
                currentDistanceKm = 3450f,
                maxLifespanKm = 6000f,
                status = "Parfait",
                lastServiceDate = "15/04/2025",
                notes = "Bande de roulement propre, pas d'entailles."
            ),
            GearEquipment(
                name = "Plaquettes de frein L05A Résine",
                type = "Plaquettes Frein",
                bikeName = "Canyon Ultimate",
                purchaseDate = "20/11/2024",
                currentDistanceKm = 4100f,
                maxLifespanKm = 5000f,
                status = "À surveiller",
                lastServiceDate = "01/04/2025",
                notes = "Garniture restante environ 1.1mm (seuil mini 0.5mm)."
            ),
            GearEquipment(
                name = "Cassette Ultegra 11-34T 12v",
                type = "Cassette",
                bikeName = "Canyon Ultimate",
                purchaseDate = "15/03/2024",
                currentDistanceKm = 4850f,
                maxLifespanKm = 10000f,
                status = "Parfait",
                lastServiceDate = "01/05/2025",
                notes = "Dents en très bon état, passage de vitesse fluide."
            )
        )
        gearDao().insertAllGear(gear)

        // 5. Weekly Training Plan
        val workouts = listOf(
            TrainingPlanWorkout(
                dayOfWeek = "Lundi",
                title = "Récupération Active & Mobilité",
                workoutType = "Récupération Active",
                targetDurationMinutes = 45,
                targetTss = 25,
                targetWattsMin = 120,
                targetWattsMax = 155,
                targetCadence = 95,
                description = "Moulinage à haute fréquence en Z1 (<55% FTP). Favorise l'oxygénation musculaire sans impact cardiaque.",
                completed = true
            ),
            TrainingPlanWorkout(
                dayOfWeek = "Mardi",
                title = "Sweet Spot : 3x12min @ 90% FTP",
                workoutType = "Sweet Spot",
                targetDurationMinutes = 75,
                targetTss = 85,
                targetWattsMin = 250,
                targetWattsMax = 265,
                targetCadence = 90,
                description = "3 blocs de 12 min à 255W avec 5 min de récupération en Z2. Idéal pour développer la densité aérobie.",
                completed = true
            ),
            TrainingPlanWorkout(
                dayOfWeek = "Mercredi",
                title = "Endurance Fondamentale Z2 & Bosses Courtes",
                workoutType = "Endurance Z2",
                targetDurationMinutes = 90,
                targetTss = 70,
                targetWattsMin = 175,
                targetWattsMax = 205,
                targetCadence = 88,
                description = "Sortie fluide en restant strictement sous le premier seuil ventilatoire. Alimentation : 1 bidon électrolytes + 1 barre.",
                completed = false
            ),
            TrainingPlanWorkout(
                dayOfWeek = "Jeudi",
                title = "Intervalles VO2 Max : 5x4min @ 112% FTP",
                workoutType = "VO2 Max",
                targetDurationMinutes = 60,
                targetTss = 78,
                targetWattsMin = 310,
                targetWattsMax = 325,
                targetCadence = 98,
                description = "5 répétitions de 4 min à 315-320W avec 3 min de repos Z1. Pousser le débit ventilatoire au maximum.",
                completed = false
            ),
            TrainingPlanWorkout(
                dayOfWeek = "Vendredi",
                title = "Repos Complet / Préparation Sortie Longue",
                workoutType = "Récupération Active",
                targetDurationMinutes = 0,
                targetTss = 0,
                targetWattsMin = 0,
                targetWattsMax = 0,
                targetCadence = 0,
                description = "Hydratation, recharge glucidique, sommeil > 8h et vérification mécanique du vélo.",
                completed = false
            ),
            TrainingPlanWorkout(
                dayOfWeek = "Samedi",
                title = "Sortie Longue Dénivelé : Cols & Rythme Tempo",
                workoutType = "Endurance Z2",
                targetDurationMinutes = 210,
                targetTss = 190,
                targetWattsMin = 190,
                targetWattsMax = 240,
                targetCadence = 85,
                description = "100km / 2200m D+. Montées au tempo Z3 contrôlé (220-245W), descentes sécurisées et plat en Z2.",
                completed = false
            ),
            TrainingPlanWorkout(
                dayOfWeek = "Dimanche",
                title = "Gravel Café Ride / Récupération Active",
                workoutType = "Récupération Active",
                targetDurationMinutes = 90,
                targetTss = 45,
                targetWattsMin = 140,
                targetWattsMax = 175,
                targetCadence = 90,
                description = "Sortie conviviale à basse intensité, plaisir et décontraction musculaire avant la semaine suivante.",
                completed = false
            )
        )
        workoutDao().insertAllWorkouts(workouts)
    }
}
