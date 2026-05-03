package com.example.garmintrainer.data.model

import java.time.Duration
import java.time.Instant

data class RunWorkout(
    val startTime: Instant,
    val endTime: Instant,
    val distanceMeters: Double,
    val duration: Duration,
    val calories: Double?,
    val averageHeartRate: Long?
) {
    val paceMinutesPerKm: Double?
        get() {
            val km = distanceMeters / 1000.0
            if (km <= 0.0) return null
            return duration.toMinutes().toDouble() / km
        }
}
