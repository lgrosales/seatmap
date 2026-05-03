package com.example.garmintrainer.data.repository

import androidx.health.connect.client.records.ExerciseSessionRecord
import com.example.garmintrainer.data.health.HealthConnectManager
import com.example.garmintrainer.data.model.RunWorkout
import java.time.Duration
import java.time.Instant

class WorkoutRepository(private val healthConnectManager: HealthConnectManager) {
    suspend fun loadRunsLast30Days(now: Instant): List<RunWorkout> {
        val start = now.minus(Duration.ofDays(30))
        val sessions = healthConnectManager.readExerciseSessions(start, now)
            .filter { it.exerciseType == ExerciseSessionRecord.EXERCISE_TYPE_RUNNING }

        val distanceRecords = healthConnectManager.readDistanceRecords(start, now)
        val heartRateRecords = healthConnectManager.readHeartRateRecords(start, now)

        return sessions.map { session ->
            val distance = distanceRecords
                .filter { overlaps(session.startTime, session.endTime, it.startTime, it.endTime) }
                .sumOf { it.distance.inMeters }

            val bpmSamples = heartRateRecords
                .filter { overlaps(session.startTime, session.endTime, it.startTime, it.endTime) }
                .flatMap { hr -> hr.samples.map { it.beatsPerMinute.toLong() } }

            RunWorkout(
                startTime = session.startTime,
                endTime = session.endTime,
                distanceMeters = distance,
                duration = Duration.between(session.startTime, session.endTime),
                calories = session.totalEnergyBurned?.inKilocalories,
                averageHeartRate = bpmSamples.takeIf { it.isNotEmpty() }?.average()?.toLong()
            )
        }.sortedByDescending { it.startTime }
    }

    suspend fun grantedPermissions() = healthConnectManager.getGrantedPermissions()

    fun requiredPermissions() = healthConnectManager.permissions

    private fun overlaps(aStart: Instant, aEnd: Instant, bStart: Instant, bEnd: Instant): Boolean {
        return aStart < bEnd && bStart < aEnd
    }
}
