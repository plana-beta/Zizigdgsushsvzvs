package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.ActivityRecord
import com.example.data.model.DailyHealthMetric
import com.example.data.model.GearEquipment
import com.example.data.model.TrainingPlanWorkout
import com.example.data.model.UserProfile
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Query("SELECT * FROM user_profiles WHERE id = 1 LIMIT 1")
    fun getUserProfile(): Flow<UserProfile?>

    @Query("SELECT * FROM user_profiles WHERE id = 1 LIMIT 1")
    suspend fun getUserProfileOnce(): UserProfile?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateProfile(profile: UserProfile)
}

@Dao
interface HealthMetricDao {
    @Query("SELECT * FROM daily_health_metrics ORDER BY timestamp DESC")
    fun getAllHealthMetrics(): Flow<List<DailyHealthMetric>>

    @Query("SELECT * FROM daily_health_metrics ORDER BY timestamp DESC LIMIT 1")
    fun getLatestHealthMetric(): Flow<DailyHealthMetric?>

    @Query("SELECT * FROM daily_health_metrics ORDER BY timestamp DESC LIMIT :limit")
    fun getRecentHealthMetrics(limit: Int): Flow<List<DailyHealthMetric>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMetric(metric: DailyHealthMetric)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllMetrics(metrics: List<DailyHealthMetric>)
}

@Dao
interface ActivityDao {
    @Query("SELECT * FROM activities ORDER BY timestamp DESC")
    fun getAllActivities(): Flow<List<ActivityRecord>>

    @Query("SELECT * FROM activities WHERE id = :id LIMIT 1")
    fun getActivityById(id: Long): Flow<ActivityRecord?>

    @Query("SELECT * FROM activities ORDER BY timestamp DESC LIMIT :limit")
    fun getRecentActivities(limit: Int): Flow<List<ActivityRecord>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertActivity(activity: ActivityRecord): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllActivities(activities: List<ActivityRecord>)

    @Delete
    suspend fun deleteActivity(activity: ActivityRecord)
}

@Dao
interface GearDao {
    @Query("SELECT * FROM gear_items ORDER BY currentDistanceKm DESC")
    fun getAllGear(): Flow<List<GearEquipment>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGear(gear: GearEquipment)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllGear(gearList: List<GearEquipment>)

    @Update
    suspend fun updateGear(gear: GearEquipment)

    @Delete
    suspend fun deleteGear(gear: GearEquipment)
}

@Dao
interface WorkoutDao {
    @Query("SELECT * FROM training_workouts ORDER BY id ASC")
    fun getAllWorkouts(): Flow<List<TrainingPlanWorkout>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWorkout(workout: TrainingPlanWorkout)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllWorkouts(workouts: List<TrainingPlanWorkout>)

    @Update
    suspend fun updateWorkout(workout: TrainingPlanWorkout)
}
