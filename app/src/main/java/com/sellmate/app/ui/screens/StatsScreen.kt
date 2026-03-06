package com.sellmate.app.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sellmate.app.ui.viewmodel.StatsViewModel

private data class StatusMetric(
    val label: String,
    val count: Long,
    val color: Color
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StatsScreen(
    viewModel: StatsViewModel
) {
    val snapshot by viewModel.snapshot.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) {
        viewModel.refresh()
    }

    val metrics = listOf(
        StatusMetric("En stock", snapshot.inStockCount, Color(0xFF2E7D32)),
        StatusMetric("Publié", snapshot.publishedCount, Color(0xFF1E88E5)),
        StatusMetric("Vendu", snapshot.soldCount, Color(0xFFEF6C00)),
        StatusMetric("Archivé", snapshot.archivedCount, Color(0xFF6D4C41))
    )
    val total = snapshot.totalCount.coerceAtLeast(1)
    val soldRate = snapshot.soldCount.toFloat() / total.toFloat()
    val activeRate = (snapshot.inStockCount + snapshot.publishedCount).toFloat() / total.toFloat()
    val negotiationDeltaLabel = if (snapshot.negotiationDeltaCents >= 0) {
        "+${toEuroLabel(snapshot.negotiationDeltaCents)}"
    } else {
        toEuroLabel(snapshot.negotiationDeltaCents)
    }

    FuturisticBackground {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text("Statistiques de vente", style = MaterialTheme.typography.headlineSmall)
                Text(
                    "Vue financière en temps réel",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF64748B)
                )
            }

            item {
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    KpiCard("Total", snapshot.totalCount.toString())
                    KpiCard("En stock", snapshot.inStockCount.toString())
                    KpiCard("Publié", snapshot.publishedCount.toString())
                    KpiCard("Vendu", snapshot.soldCount.toString())
                }
            }

            item {
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    KpiCard("Investi", toEuroLabel(snapshot.totalInvestedCents))
                    KpiCard("Gagné", toEuroLabel(snapshot.totalSoldAfterNegoCents))
                    KpiCard("Bénéfice net", toEuroLabel(snapshot.estimatedNetProfitCents))
                }
            }

            item {
                AnalyticsCard(title = "Impact de la négociation") {
                    Text("Mis en vente avant négo: ${toEuroLabel(snapshot.totalListedBeforeNegoCents)}")
                    Text("Vendu après négo: ${toEuroLabel(snapshot.totalSoldAfterNegoCents)}")
                    Text("Écart de négociation: $negotiationDeltaLabel")
                    Text("Ventes négociées: ${snapshot.negotiatedSalesCount}")
                }
            }

            item {
                AnalyticsCard(title = "Répartition des statuts") {
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        DonutChart(metrics = metrics, totalCount = snapshot.totalCount)
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(snapshot.totalCount.toString(), style = MaterialTheme.typography.headlineSmall)
                            Text("articles", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        metrics.forEach { metric ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Canvas(modifier = Modifier.size(10.dp)) {
                                    drawCircle(metric.color)
                                }
                                Text(" ${metric.label}: ${metric.count}", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            }

            item {
                AnalyticsCard(title = "Comparatif des statuts") {
                    BarsChart(metrics = metrics)
                }
            }

            item {
                AnalyticsCard(title = "Indicateurs de performance") {
                    Text("Taux d'écoulement: ${(soldRate * 100).toInt()}%")
                    LinearProgressIndicator(progress = { soldRate }, modifier = Modifier.fillMaxWidth())
                    Text("Taux de stock actif: ${(activeRate * 100).toInt()}%")
                    LinearProgressIndicator(progress = { activeRate }, modifier = Modifier.fillMaxWidth())
                }
            }
        }
    }
}

@Composable
private fun KpiCard(
    label: String,
    value: String
) {
    Card(
        modifier = Modifier.width(160.dp),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 5.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.96f))
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(label, style = MaterialTheme.typography.bodySmall, color = Color(0xFF64748B))
        }
    }
}

@Composable
private fun AnalyticsCard(
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 5.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.96f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            content()
        }
    }
}

@Composable
private fun DonutChart(
    metrics: List<StatusMetric>,
    totalCount: Long
) {
    Canvas(modifier = Modifier.size(220.dp)) {
        if (totalCount <= 0L) {
            drawCircle(
                color = Color(0xFFDDDDDD),
                style = Stroke(width = 38f)
            )
            return@Canvas
        }

        var startAngle = -90f
        metrics.forEach { metric ->
            if (metric.count <= 0L) return@forEach
            val sweep = (metric.count.toFloat() / totalCount.toFloat()) * 360f
            drawArc(
                color = metric.color,
                startAngle = startAngle,
                sweepAngle = sweep,
                useCenter = false,
                style = Stroke(width = 38f, cap = StrokeCap.Butt)
            )
            startAngle += sweep
        }
    }
}

@Composable
private fun BarsChart(
    metrics: List<StatusMetric>
) {
    val maxCount = metrics.maxOfOrNull { it.count }?.coerceAtLeast(1L) ?: 1L

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(170.dp)
        ) {
            val sectionWidth = size.width / metrics.size
            val barWidth = sectionWidth * 0.52f
            val chartHeight = size.height * 0.86f

            metrics.forEachIndexed { index, metric ->
                val ratio = metric.count.toFloat() / maxCount.toFloat()
                val height = chartHeight * ratio
                val left = (sectionWidth * index) + (sectionWidth - barWidth) / 2f
                val top = size.height - height
                drawRoundRect(
                    color = metric.color,
                    topLeft = Offset(left, top),
                    size = Size(barWidth, height),
                    cornerRadius = CornerRadius(20f, 20f)
                )
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            metrics.forEach { metric ->
                Text(
                    text = metric.label,
                    modifier = Modifier.width(80.dp),
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}
