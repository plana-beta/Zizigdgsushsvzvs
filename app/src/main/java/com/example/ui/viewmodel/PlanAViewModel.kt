package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.PlanADatabase
import com.example.data.model.ActivityRecord
import com.example.data.model.DailyHealthMetric
import com.example.data.model.FitnessFatigueMetrics
import com.example.data.model.GearEquipment
import com.example.data.model.TrainingPlanWorkout
import com.example.data.model.UserProfile
import com.example.data.model.WrappedReport
import com.example.data.repository.PlanARepository
import com.example.engine.HeartRateZone
import com.example.engine.PowerZone
import com.example.engine.TrainingLoadCalculator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class PlanAViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: PlanARepository

    init {
        val database = PlanADatabase.getInstance(application)
        repository = PlanARepository(database)
        // Ensure initial database seeds are triggered if empty
        viewModelScope.launch {
            if (database.userDao().getUserProfileOnce() == null) {
                database.seedInitialData()
            }
        }
    }

    val userProfile: StateFlow<UserProfile> = repository.userProfile
        .map { it ?: UserProfile() }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = UserProfile()
        )

    val activities: StateFlow<List<ActivityRecord>> = repository.allActivities
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val latestHealthMetric: StateFlow<DailyHealthMetric?> = repository.latestHealthMetric
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    val allHealthMetrics: StateFlow<List<DailyHealthMetric>> = repository.allHealthMetrics
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val gearList: StateFlow<List<GearEquipment>> = repository.allGear
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val workouts: StateFlow<List<TrainingPlanWorkout>> = repository.allWorkouts
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val loadMetrics: StateFlow<List<FitnessFatigueMetrics>> = repository.loadMetrics
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _selectedActivity = MutableStateFlow<ActivityRecord?>(null)
    val selectedActivity: StateFlow<ActivityRecord?> = _selectedActivity.asStateFlow()

    private val _isSyncingHealth = MutableStateFlow(false)
    val isSyncingHealth: StateFlow<Boolean> = _isSyncingHealth.asStateFlow()

    val powerZones: StateFlow<List<PowerZone>> = userProfile.combine(activities) { user, _ ->
        TrainingLoadCalculator.calculatePowerZones(user.ftpWatts)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = TrainingLoadCalculator.calculatePowerZones(285)
    )

    val heartRateZones: StateFlow<List<HeartRateZone>> = userProfile.combine(activities) { user, _ ->
        TrainingLoadCalculator.calculateHeartRateZones(user.restingHrBaseline, user.maxHr)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = TrainingLoadCalculator.calculateHeartRateZones(48, 188)
    )

    val coachAdvice: StateFlow<String> = combine(
        userProfile,
        latestHealthMetric,
        loadMetrics
    ) { user, metric, loads ->
        val latestLoad = loads.lastOrNull()
        val tsb = latestLoad?.tsb ?: 2.5f
        val acwr = latestLoad?.acwr ?: 1.05f
        val readiness = metric?.readinessScore ?: 84
        val safeMetric = metric ?: DailyHealthMetric(
            date = "Aujourd'hui",
            timestamp = System.currentTimeMillis(),
            restingHr = user.restingHrBaseline,
            hrvMs = 65,
            sleepDurationHours = 7.8f,
            deepSleepPercent = 24,
            remSleepPercent = 22,
            respiratoryRate = 14f,
            spo2 = 98,
            weightKg = user.weightKg,
            readinessScore = 84,
            readinessState = "Bonne Disponibilité"
        )
        TrainingLoadCalculator.generateCoachAdvice(readiness, tsb, acwr, user, safeMetric)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = "Chargement des recommandations personnalisées de ton entraîneur Plan A..."
    )

    val wrappedReport: WrappedReport = repository.getWrappedSeasonReport()

    val healthConnectManager = com.example.health.HealthConnectManager(application)

    private val _syncMessage = MutableStateFlow<String?>(null)
    val syncMessage: StateFlow<String?> = _syncMessage.asStateFlow()

    private val _needHealthPermissions = MutableStateFlow(false)
    val needHealthPermissions: StateFlow<Boolean> = _needHealthPermissions.asStateFlow()

    fun selectActivity(activity: ActivityRecord?) {
        _selectedActivity.value = activity
    }

    fun saveUserProfile(profile: UserProfile) {
        viewModelScope.launch {
            repository.saveUserProfile(profile)
        }
    }

    fun logDailyCheckIn(rpe: Int, fatigue: Int, motivation: Int, soreness: Int) {
        viewModelScope.launch {
            repository.logDailyCheckIn(rpe, fatigue, motivation, soreness)
        }
    }

    fun toggleWorkout(workout: TrainingPlanWorkout) {
        viewModelScope.launch {
            repository.toggleWorkoutCompleted(workout)
        }
    }

    fun addActivity(activity: ActivityRecord) {
        viewModelScope.launch {
            repository.saveActivity(activity)
        }
    }

    fun addGear(gear: GearEquipment) {
        viewModelScope.launch {
            repository.addGearItem(gear)
        }
    }

    fun importFitOrGpx(fileName: String, sportType: String) {
        viewModelScope.launch {
            repository.importFitOrGpxFile(fileName, sportType)
        }
    }

    fun syncHealthConnect(onNeedPermissions: (() -> Unit)? = null) {
        viewModelScope.launch {
            _isSyncingHealth.value = true
            try {
                val result = repository.syncHealthConnectData(healthConnectManager)
                if (result == "PERMISSIONS_NEEDED") {
                    _needHealthPermissions.value = true
                    onNeedPermissions?.invoke()
                    _syncMessage.value = "Permissions Health Connect requises pour lire vos données."
                } else {
                    _needHealthPermissions.value = false
                    _syncMessage.value = result
                }
            } catch (e: Exception) {
                _syncMessage.value = "Erreur sync : ${e.message}"
            } finally {
                _isSyncingHealth.value = false
            }
        }
    }

    fun clearSyncMessage() {
        _syncMessage.value = null
    }

    fun onPermissionsGranted() {
        _needHealthPermissions.value = false
        syncHealthConnect()
    }
}
