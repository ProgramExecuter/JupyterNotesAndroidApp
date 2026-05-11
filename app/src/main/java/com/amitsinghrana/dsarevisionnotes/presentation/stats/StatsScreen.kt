package com.amitsinghrana.dsarevisionnotes.presentation.stats

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.amitsinghrana.dsarevisionnotes.domain.model.ProblemStats
import com.google.accompanist.placeholder.PlaceholderHighlight
import com.google.accompanist.placeholder.material.placeholder
import com.google.accompanist.placeholder.material.shimmer

@Composable
fun StatsScreen(viewModel: StatsViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        when {
            state.isLoading -> LoadingStats()
            state.stats != null -> StatsContent(stats = state.stats)
            else -> StatsError(
                message = state.errorMessage ?: "Could not load stats.",
                onRetry = viewModel::refresh
            )
        }
    }
}

@Composable
private fun StatsContent(stats: ProblemStats?) {
    if (stats == null) return

    val easyColor = Color(0xFF4DD4AC)
    val mediumColor = Color(0xFFFFC857)
    val hardColor = Color(0xFFFF6B6B)

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        shape = MaterialTheme.shapes.large
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = stats.total.toString(),
                        style = MaterialTheme.typography.displaySmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Total problems",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                DifficultyPieChart(
                    stats = stats,
                    colors = listOf(easyColor, mediumColor, hardColor),
                    modifier = Modifier.size(132.dp)
                )
            }

            DifficultyLegendItem("Easy", stats.easy, stats.total, easyColor)
            DifficultyLegendItem("Medium", stats.medium, stats.total, mediumColor)
            DifficultyLegendItem("Hard", stats.hard, stats.total, hardColor)
        }
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        StatTile("Easy", stats.easy, easyColor, Modifier.weight(1f))
        StatTile("Medium", stats.medium, mediumColor, Modifier.weight(1f))
        StatTile("Hard", stats.hard, hardColor, Modifier.weight(1f))
    }
}

@Composable
private fun DifficultyPieChart(
    stats: ProblemStats,
    colors: List<Color>,
    modifier: Modifier = Modifier
) {
    val values = listOf(stats.easy, stats.medium, stats.hard)
    val total = values.sum().takeIf { it > 0 } ?: 1

    Canvas(modifier = modifier) {
        var startAngle = -90f
        val stroke = Stroke(width = 28.dp.toPx(), cap = StrokeCap.Butt)
        values.forEachIndexed { index, value ->
            val sweep = 360f * value / total
            drawArc(
                color = colors[index],
                startAngle = startAngle,
                sweepAngle = sweep,
                useCenter = false,
                topLeft = androidx.compose.ui.geometry.Offset(
                    x = stroke.width / 2,
                    y = stroke.width / 2
                ),
                size = Size(
                    width = size.width - stroke.width,
                    height = size.height - stroke.width
                ),
                style = stroke
            )
            startAngle += sweep
        }
    }
}

@Composable
private fun DifficultyLegendItem(
    label: String,
    count: Int,
    total: Int,
    color: Color
) {
    val percent = if (total == 0) 0 else (count * 100 / total)
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .background(color, CircleShape)
        )
        Spacer(Modifier.width(10.dp))
        Text(label, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
        Text(
            text = "$count  $percent%",
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun StatTile(
    label: String,
    count: Int,
    color: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        shape = MaterialTheme.shapes.medium
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .background(color, CircleShape)
            )
            Text(
                text = count.toString(),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun LoadingStats() {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        repeat(4) {
            Spacer(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(if (it == 0) 180.dp else 86.dp)
                    .placeholder(
                        visible = true,
                        highlight = PlaceholderHighlight.shimmer()
                    )
            )
        }
    }
}

@Composable
private fun StatsError(
    message: String,
    onRetry: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(14.dp))
        Button(onClick = onRetry) {
            Text("Retry")
        }
    }
}
