package com.bettinganalytics.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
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
import com.bettinganalytics.data.models.TipUIModel
import com.bettinganalytics.ui.viewmodel.TipsViewModel

@Composable
fun DashboardScreen(viewModel: TipsViewModel) {
    val uiState by viewModel.uiState.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F5F5))
    ) {
        // Header
        DashboardHeader(
            onRefresh = { viewModel.refreshAll() },
            isLoading = uiState.isLoading
        )

        // Performance Stats
        if (uiState.performanceStats != null) {
            PerformanceStatsCard(stats = uiState.performanceStats!!)
        }

        // Tips List
        if (uiState.isLoading && uiState.todaysTips.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else if (uiState.todaysTips.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text("Brak dostępnych tipów")
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(vertical = 16.dp)
            ) {
                items(uiState.todaysTips) { tip ->
                    TipCard(tip = tip)
                }
            }
        }

        // Error Message
        if (uiState.error != null) {
            Snackbar(
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .padding(16.dp),
                action = {
                    TextButton(onClick = { viewModel.clearError() }) {
                        Text("Zamknij")
                    }
                }
            ) {
                Text(uiState.error!!)
            }
        }
    }
}

@Composable
fun DashboardHeader(onRefresh: () -> Unit, isLoading: Boolean) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF1F1F1F))
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "Dzisiejsze Typy",
            color = Color.White,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )
        IconButton(
            onClick = onRefresh,
            enabled = !isLoading
        ) {
            Icon(
                imageVector = Icons.Default.Refresh,
                contentDescription = "Odśwież",
                tint = Color.White
            )
        }
    }
}

@Composable
fun PerformanceStatsCard(stats: com.bettinganalytics.data.models.PerformanceStats) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = "Statystyki Wydajności",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                StatItem(label = "ROI", value = "${String.format("%.1f", stats.roi)}%")
                StatItem(label = "Win Rate", value = "${String.format("%.1f", stats.winRate)}%")
                StatItem(label = "Typy", value = "${stats.totalTips}")
            }
        }
    }
}

@Composable
fun StatItem(label: String, value: String) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            color = Color(0xFF1F1F1F)
        )
        Text(
            text = label,
            fontSize = 12.sp,
            color = Color.Gray
        )
    }
}

@Composable
fun TipCard(tip: TipUIModel) {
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
            // Match Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "${tip.homeTeam} vs ${tip.awayTeam}",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                    Text(
                        text = tip.league,
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                }
                TipTypeBadge(tipType = tip.tipType)
            }

            Divider(modifier = Modifier.padding(vertical = 8.dp))

            // Tip Details
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                DetailItem(label = "Kurs", value = String.format("%.2f", tip.bookmakersOdd))
                DetailItem(label = "EV", value = "${String.format("%.1f", tip.expectedValue * 100)}%")
                DetailItem(label = "Pewność", value = "${tip.confidence}%")
            }

            // Risk Level
            RiskLevelIndicator(riskLevel = tip.riskLevel)

            // Reasoning
            Text(
                text = tip.reasoning,
                fontSize = 12.sp,
                color = Color.Gray,
                modifier = Modifier.padding(top = 8.dp)
            )

            // Kelly Criterion
            Text(
                text = "Kelly: ${String.format("%.2f", tip.kellyCriterion * 100)}%",
                fontSize = 11.sp,
                color = Color(0xFF666666),
                modifier = Modifier.padding(top = 8.dp)
            )
        }
    }
}

@Composable
fun TipTypeBadge(tipType: String) {
    val backgroundColor = when (tipType) {
        "HOME_WIN" -> Color(0xFF4CAF50)
        "AWAY_WIN" -> Color(0xFF2196F3)
        "OVER_2_5" -> Color(0xFFFF9800)
        "UNDER_2_5" -> Color(0xFF9C27B0)
        "BTTS_NO" -> Color(0xFFF44336)
        else -> Color.Gray
    }

    Surface(
        color = backgroundColor,
        shape = RoundedCornerShape(6.dp)
    ) {
        Text(
            text = tipType.replace("_", " "),
            color = Color.White,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun DetailItem(label: String, value: String) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = label,
            fontSize = 11.sp,
            color = Color.Gray
        )
        Text(
            text = value,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp
        )
    }
}

@Composable
fun RiskLevelIndicator(riskLevel: String) {
    val color = when (riskLevel) {
        "low" -> Color(0xFF4CAF50)
        "medium" -> Color(0xFFFF9800)
        "high" -> Color(0xFFF44336)
        else -> Color.Gray
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .background(color, shape = RoundedCornerShape(4.dp))
        )
        Text(
            text = "Ryzyko: $riskLevel",
            fontSize = 12.sp,
            color = color,
            modifier = Modifier.padding(start = 8.dp)
        )
    }
}
