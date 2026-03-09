package com.bettinganalytics.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bettinganalytics.ui.viewmodel.TipsViewModel

@Composable
fun StatisticsScreen(viewModel: TipsViewModel) {
    val uiState by viewModel.uiState.collectAsState()
    val stats = uiState.performanceStats

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F5F5))
    ) {
        // Header
        StatisticsHeader()

        // Content
        if (stats != null) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Spacer(modifier = Modifier.height(8.dp))

                // Main Stats Grid
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    StatCard(
                        label = "ROI",
                        value = "${String.format("%.1f", stats.roi)}%",
                        color = if (stats.roi >= 0) Color(0xFF4CAF50) else Color(0xFFF44336),
                        modifier = Modifier.weight(1f)
                    )
                    StatCard(
                        label = "Win Rate",
                        value = "${String.format("%.1f", stats.winRate)}%",
                        color = Color(0xFF2196F3),
                        modifier = Modifier.weight(1f)
                    )
                }

                // Detailed Stats
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    StatCard(
                        label = "Wygrane",
                        value = "${stats.wonTips}",
                        color = Color(0xFF4CAF50),
                        modifier = Modifier.weight(1f)
                    )
                    StatCard(
                        label = "Przegrane",
                        value = "${stats.lostTips}",
                        color = Color(0xFFF44336),
                        modifier = Modifier.weight(1f)
                    )
                }

                // Total Tips
                StatCard(
                    label = "Razem Tipów",
                    value = "${stats.totalTips}",
                    color = Color(0xFF9C27B0),
                    modifier = Modifier.fillMaxWidth()
                )

                // Performance Breakdown
                PerformanceBreakdownCard(stats = stats)

                // Tips by Status
                TipsByStatusCard(stats = stats)

                Spacer(modifier = Modifier.height(16.dp))
            }
        } else {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }
    }
}

@Composable
fun StatisticsHeader() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF1F1F1F))
            .padding(16.dp),
        horizontalArrangement = Arrangement.Start,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Default.TrendingUp,
            contentDescription = "Statystyki",
            tint = Color(0xFF4CAF50),
            modifier = Modifier
                .size(28.dp)
                .padding(end = 12.dp)
        )
        Text(
            text = "Statystyki Wydajności",
            color = Color.White,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun StatCard(
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .background(Color.White),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = label,
                fontSize = 12.sp,
                color = Color.Gray,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = value,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = color,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
    }
}

@Composable
fun PerformanceBreakdownCard(stats: com.bettinganalytics.data.models.PerformanceStats) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = "Analiza Wydajności",
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            // Win Rate Progress
            ProgressItem(
                label = "Procent Wygranych",
                percentage = stats.winRate,
                color = Color(0xFF2196F3)
            )

            Spacer(modifier = Modifier.height(12.dp))

            // ROI Progress
            ProgressItem(
                label = "Zwrot z Inwestycji (ROI)",
                percentage = stats.roi,
                color = if (stats.roi >= 0) Color(0xFF4CAF50) else Color(0xFFF44336)
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Success Rate
            val successRate = if (stats.totalTips > 0) {
                (stats.wonTips.toDouble() / stats.totalTips) * 100
            } else {
                0.0
            }
            ProgressItem(
                label = "Współczynnik Sukcesu",
                percentage = successRate,
                color = Color(0xFF4CAF50)
            )
        }
    }
}

@Composable
fun ProgressItem(label: String, percentage: Double, color: Color) {
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                fontSize = 12.sp,
                color = Color.Gray
            )
            Text(
                text = "${String.format("%.1f", percentage)}%",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = color
            )
        }
        LinearProgressIndicator(
            progress = { (percentage / 100f).coerceIn(0f, 1f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp),
            color = color,
            trackColor = Color(0xFFEEEEEE),
        )
    }
}

@Composable
fun TipsByStatusCard(stats: com.bettinganalytics.data.models.PerformanceStats) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = "Podsumowanie",
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                SummaryItem(
                    label = "Razem",
                    value = "${stats.totalTips}",
                    color = Color(0xFF9C27B0)
                )
                SummaryItem(
                    label = "Wygrane",
                    value = "${stats.wonTips}",
                    color = Color(0xFF4CAF50)
                )
                SummaryItem(
                    label = "Przegrane",
                    value = "${stats.lostTips}",
                    color = Color(0xFFF44336)
                )
            }
        }
    }
}

@Composable
fun SummaryItem(label: String, value: String, color: Color) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            color = color
        )
        Text(
            text = label,
            fontSize = 11.sp,
            color = Color.Gray
        )
    }
}
