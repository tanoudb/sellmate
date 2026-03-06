package com.sellmate.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sellmate.app.ui.viewmodel.DashboardViewModel

@Composable
fun DashboardScreen(
    dashboardViewModel: DashboardViewModel,
    isAdmin: Boolean
) {
    val snapshot by dashboardViewModel.snapshot.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        dashboardViewModel.refresh()
    }

    Column(
        modifier = Modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Tableau de bord", style = MaterialTheme.typography.headlineSmall)

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            MetricCard(
                label = "Total investi",
                value = if (isAdmin) toEuroLabel(snapshot.totalInvestedCents) else "Réservé Admin",
                modifier = Modifier.weight(1f)
            )
            MetricCard(
                label = "Ventes",
                value = toEuroLabel(snapshot.totalSoldCents),
                modifier = Modifier.weight(1f)
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            MetricCard(
                label = "Bénéfice net estimé",
                value = if (isAdmin) toEuroLabel(snapshot.estimatedNetProfitCents) else "Réservé Admin",
                modifier = Modifier.weight(1f)
            )
            MetricCard(
                label = "Rotation stock",
                value = "${(snapshot.stockRotationRate * 100).toInt()}%",
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun MetricCard(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Card(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(label, style = MaterialTheme.typography.labelLarge)
            Text(value, style = MaterialTheme.typography.titleMedium)
        }
    }
}
