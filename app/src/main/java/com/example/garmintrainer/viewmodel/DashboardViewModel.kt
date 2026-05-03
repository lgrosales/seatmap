package com.example.garmintrainer.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.garmintrainer.data.model.RunWorkout
import com.example.garmintrainer.data.repository.WorkoutRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.ZoneId

sealed interface PermissionState {
    data object Unknown : PermissionState
    data object Granted : PermissionState
    data object Denied : PermissionState
}

data class DashboardUiState(
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val permissionState: PermissionState = PermissionState.Unknown,
    val runs: List<RunWorkout> = emptyList(),
    val error: String? = null
)

class DashboardViewModel(private val repository: WorkoutRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    fun requiredPermissions() = repository.requiredPermissions()

    fun checkPermissions() {
        viewModelScope.launch {
            val granted = repository.grantedPermissions()
            val hasAll = granted.containsAll(repository.requiredPermissions())
            _uiState.value = _uiState.value.copy(
                permissionState = if (hasAll) PermissionState.Granted else PermissionState.Denied
            )
            if (hasAll) loadRuns()
        }
    }

    fun onPermissionResult(granted: Set<String>) {
        val hasAll = granted.containsAll(repository.requiredPermissions())
        _uiState.value = _uiState.value.copy(
            permissionState = if (hasAll) PermissionState.Granted else PermissionState.Denied
        )
        if (hasAll) loadRuns()
    }

    fun loadRuns(refresh: Boolean = false) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = !refresh, isRefreshing = refresh, error = null)
            runCatching {
                repository.loadRunsLast30Days(Instant.now())
            }.onSuccess { runs ->
                _uiState.value = _uiState.value.copy(isLoading = false, isRefreshing = false, runs = runs)
            }.onFailure {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    isRefreshing = false,
                    error = it.message ?: "Failed loading workouts"
                )
            }
        }
    }

    fun summaryLast7Days(): DashboardSummary {
        val now = Instant.now()
        val sevenDaysAgo = now.minusSeconds(7 * 24 * 3600L)
        val recentRuns = uiState.value.runs.filter { it.startTime.isAfter(sevenDaysAgo) }
        val totalDistanceKm = recentRuns.sumOf { it.distanceMeters } / 1000.0
        val averagePace = recentRuns.mapNotNull { it.paceMinutesPerKm }.average().takeIf { !it.isNaN() }
        return DashboardSummary(
            totalDistanceKm = totalDistanceKm,
            runCount = recentRuns.size,
            averagePaceMinutesPerKm = averagePace,
            lastRunDate = uiState.value.runs.firstOrNull()?.startTime?.atZone(ZoneId.systemDefault())?.toLocalDate()
        )
    }
}

data class DashboardSummary(
    val totalDistanceKm: Double,
    val runCount: Int,
    val averagePaceMinutesPerKm: Double?,
    val lastRunDate: java.time.LocalDate?
)

class DashboardViewModelFactory(private val repository: WorkoutRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return DashboardViewModel(repository) as T
    }
}
