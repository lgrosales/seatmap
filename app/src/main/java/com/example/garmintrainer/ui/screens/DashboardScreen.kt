package com.example.garmintrainer.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.pullrefresh.PullRefreshIndicator
import androidx.compose.material.pullrefresh.pullRefresh
import androidx.compose.material.pullrefresh.rememberPullRefreshState
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.garmintrainer.ui.components.RunItemCard
import com.example.garmintrainer.viewmodel.DashboardViewModel
import com.example.garmintrainer.viewmodel.PermissionState

@Composable
fun DashboardScreen(viewModel: DashboardViewModel) {
    val uiState by viewModel.uiState.collectAsState()
    val summary = viewModel.summaryLast7Days()

    val launcher = rememberLauncherForActivityResult(
        contract = androidx.health.connect.client.PermissionController.createRequestPermissionResultContract(),
        onResult = { result -> viewModel.onPermissionResult(result) }
    )

    LaunchedEffect(Unit) {
        viewModel.checkPermissions()
    }

    if (uiState.permissionState == PermissionState.Denied) {
        Column(
            modifier = Modifier.fillMaxSize().padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Health Connect permission required", style = MaterialTheme.typography.titleLarge)
            Button(onClick = { launcher.launch(viewModel.requiredPermissions()) }, modifier = Modifier.padding(top = 12.dp)) {
                Text("Grant permissions")
            }
        }
        return
    }

    val pullState = rememberPullRefreshState(uiState.isRefreshing, { viewModel.loadRuns(refresh = true) })

    androidx.compose.material.Box(Modifier.fillMaxSize().pullRefresh(pullState)) {
        when {
            uiState.isLoading -> Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) { CircularProgressIndicator() }

            uiState.runs.isEmpty() -> Column(
                modifier = Modifier.fillMaxSize().padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) { Text("No running sessions found in last 30 days") }

            else -> LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Text("Garmin Trainer", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                }
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        StatCard("Distance (7d)", "%.2f km".format(summary.totalDistanceKm))
                        StatCard("Runs (7d)", summary.runCount.toString())
                        StatCard("Avg pace (7d)", summary.averagePaceMinutesPerKm?.let { "%.2f min/km".format(it) } ?: "--")
                        StatCard("Last run", summary.lastRunDate?.toString() ?: "--")
                    }
                }
                items(uiState.runs) { run -> RunItemCard(run) }
            }
        }
        PullRefreshIndicator(uiState.isRefreshing, pullState, Modifier.align(Alignment.TopCenter))
    }
}

@Composable
private fun StatCard(title: String, value: String) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(title, style = MaterialTheme.typography.labelLarge)
            Text(value, style = MaterialTheme.typography.titleLarge)
        }
    }
}
