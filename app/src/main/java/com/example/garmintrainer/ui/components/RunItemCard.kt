package com.example.garmintrainer.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.garmintrainer.data.model.RunWorkout
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@Composable
fun RunItemCard(run: RunWorkout, modifier: Modifier = Modifier) {
    val date = run.startTime.atZone(ZoneId.systemDefault()).toLocalDateTime()
    val pace = run.paceMinutesPerKm?.let {
        val minutes = it.toInt()
        val seconds = ((it - minutes) * 60).toInt()
        "%d:%02d min/km".format(minutes, seconds)
    } ?: "--"

    Card(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(date.format(DateTimeFormatter.ofPattern("EEE, MMM d • HH:mm")), style = MaterialTheme.typography.titleMedium)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("%.2f km".format(run.distanceMeters / 1000.0))
                Text(run.duration.toString().removePrefix("PT"))
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Avg pace: $pace")
                Text(run.calories?.let { "%.0f kcal".format(it) } ?: "No calories")
            }
        }
    }
}
