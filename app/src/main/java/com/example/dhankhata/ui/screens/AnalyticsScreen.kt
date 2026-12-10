package com.example.dhankhata.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.dhankhata.ui.viewmodel.FinanceViewModel
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnalyticsScreen(viewModel: FinanceViewModel) {
    val selectedMonth by viewModel.selectedMonthYear.collectAsState()
    val profile by viewModel.profile.collectAsState()

    var graphType by remember { mutableStateOf("Bar Graph") } // "Bar Graph", "Line / Trend", "Donut / Pie"
    var timeRange by remember { mutableStateOf("This Month") } // "This Month" or "Last 6 Months"

    val monthTransactions = viewModel.getTransactionsForSelectedMonth()
    val totalIncome = monthTransactions.filter { it.type == "income" }.sumOf { it.amount }
    val totalExpense = monthTransactions.filter { it.type == "expense" }.sumOf { it.amount }
    val netSavings = totalIncome - totalExpense

    val needTotal = monthTransactions.filter { it.type == "expense" && it.needWant == "need" }.sumOf { it.amount }
    val wantTotal = monthTransactions.filter { it.type == "expense" && it.needWant == "want" }.sumOf { it.amount }

    val categoryMap = monthTransactions.filter { it.type == "expense" }
        .groupBy { it.category }
        .mapValues { entry -> entry.value.sumOf { it.amount } }
        .entries.sortedByDescending { it.value }

    val monthlyBudget = profile.monthlyBudget
    val budgetUsagePercent = if (monthlyBudget > 0) (totalExpense / monthlyBudget * 100).toInt() else 0
    val calendar = Calendar.getInstance()
    val totalDaysInMonth = calendar.getActualMaximum(Calendar.DAY_OF_MONTH)
    val currentDay = calendar.get(Calendar.DAY_OF_MONTH)
    val remainingDays = (totalDaysInMonth - currentDay).coerceAtLeast(1)
    val remainingBudget = (monthlyBudget - totalExpense).coerceAtLeast(0.0)
    val safeDailySpend = remainingBudget / remainingDays
    val topSpendingDriver = categoryMap.firstOrNull()?.let { "${it.key} (₹${it.value.toInt()})" } ?: "None"

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        com.example.dhankhata.ui.components.AppBrandIcon(size = 32.dp, shapeRadius = 8.dp)
                        Text("Analytics & Insights 📊")
                    }
                },
                actions = {
                    SingleChoiceSegmentedButtonRow {
                        SegmentedButton(
                            selected = timeRange == "This Month",
                            onClick = { timeRange = "This Month" },
                            shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2)
                        ) {
                            Text("Month")
                        }
                        SegmentedButton(
                            selected = timeRange == "Last 6 Months",
                            onClick = { timeRange = "Last 6 Months" },
                            shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2)
                        ) {
                            Text("6M")
                        }
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            contentPadding = PaddingValues(bottom = 140.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Month Selector & Graph Type Selector at the TOP
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = { viewModel.setSelectedMonthYear("11/2026") }) {
                            Icon(Icons.Default.ChevronLeft, contentDescription = "Previous")
                        }
                        Text(
                            text = "Period: $selectedMonth ($timeRange)",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        IconButton(onClick = { viewModel.setSelectedMonthYear("12/2026") }) {
                            Icon(Icons.Default.ChevronRight, contentDescription = "Next")
                        }
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = graphType == "Bar Graph",
                        onClick = { graphType = "Bar Graph" },
                        label = { Text("Bar Graph 📊") }
                    )
                    FilterChip(
                        selected = graphType == "Line / Trend",
                        onClick = { graphType = "Line / Trend" },
                        label = { Text("Trend Line 📈") }
                    )
                    FilterChip(
                        selected = graphType == "Donut / Pie",
                        onClick = { graphType = "Donut / Pie" },
                        label = { Text("Donut Chart 🍩") }
                    )
                }
            }

            // 2. HERO CHART PLACED RIGHT AT THE TOP (Immediately below selectors)
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text("Income vs Expense ($graphType)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Income: ₹${totalIncome.toInt()}", color = Color(0xFF2E7D32), fontWeight = FontWeight.Bold)
                            Text("Expense: ₹${totalExpense.toInt()}", color = Color(0xFFC62828), fontWeight = FontWeight.Bold)
                            Text("Net: ₹${netSavings.toInt()}", color = Color(0xFF1565C0), fontWeight = FontWeight.Bold)
                        }

                        val maxVal = maxOf(totalIncome, totalExpense, 1.0)
                        val incomeH = (totalIncome / maxVal).toFloat()
                        val expenseH = (totalExpense / maxVal).toFloat()
                        val netH = (kotlin.math.abs(netSavings) / maxVal).toFloat()

                        Canvas(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp)
                                .padding(vertical = 8.dp)
                        ) {
                            val w = size.width
                            val h = size.height

                            when (graphType) {
                                "Bar Graph" -> {
                                    val barW = w / 7f
                                    drawRect(color = Color(0xFF2E7D32), topLeft = Offset(w * 0.2f - barW / 2, h * (1f - incomeH)), size = Size(barW, h * incomeH))
                                    drawRect(color = Color(0xFFC62828), topLeft = Offset(w * 0.5f - barW / 2, h * (1f - expenseH)), size = Size(barW, h * expenseH))
                                    drawRect(color = Color(0xFF1565C0), topLeft = Offset(w * 0.8f - barW / 2, h * (1f - netH)), size = Size(barW, h * netH))
                                }
                                "Line / Trend" -> {
                                    val p1 = Offset(w * 0.2f, h * (1f - incomeH))
                                    val p2 = Offset(w * 0.5f, h * (1f - expenseH))
                                    val p3 = Offset(w * 0.8f, h * (1f - netH))
                                    drawLine(color = Color(0xFF2E7D32), start = p1, end = p2, strokeWidth = 4f)
                                    drawLine(color = Color(0xFFC62828), start = p2, end = p3, strokeWidth = 4f)
                                    drawCircle(color = Color(0xFF2E7D32), radius = 8f, center = p1)
                                    drawCircle(color = Color(0xFFC62828), radius = 8f, center = p2)
                                    drawCircle(color = Color(0xFF1565C0), radius = 8f, center = p3)
                                }
                                else -> { // Donut / Pie
                                    val center = Offset(w / 2f, h / 2f)
                                    val radius = minOf(w, h) * 0.4f
                                    drawCircle(color = Color(0xFF2E7D32), radius = radius, center = center, style = Stroke(width = 30f))
                                    drawCircle(color = Color(0xFFC62828), radius = radius * 0.75f, center = center, style = Stroke(width = 30f))
                                }
                            }
                        }
                    }
                }
            }

            // 3. Smart Overspending Alert & Spend Control Card
            item {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = if (budgetUsagePercent >= 80) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.surfaceVariant
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("🛡️ Smart Spend Control & Budget", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text("$budgetUsagePercent% Spent", fontWeight = FontWeight.Bold, color = if (budgetUsagePercent >= 80) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary)
                        }
                        LinearProgressIndicator(
                            progress = { (budgetUsagePercent / 100f).coerceIn(0f, 1f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp),
                            color = if (budgetUsagePercent >= 80) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                        )
                        Text("Top Spending Driver: $topSpendingDriver", style = MaterialTheme.typography.bodyMedium)
                        Text("Remaining Days in Month: $remainingDays days", style = MaterialTheme.typography.bodyMedium)
                        Text("Safe Daily Spend Limit: ₹${safeDailySpend.toInt()} / day", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    }
                }
            }

            // 4. Need vs Want Split
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("Need (🛡️) vs Want (🎉) Share", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        val totalExp = (needTotal + wantTotal).coerceAtLeast(1.0)
                        val needRatio = (needTotal / totalExp).toFloat()
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Needs: ₹${needTotal.toInt()} (${(needRatio * 100).toInt()}%)", fontWeight = FontWeight.Bold, color = Color(0xFF1565C0))
                            Text("Wants: ₹${wantTotal.toInt()} (${((1 - needRatio) * 100).toInt()}%)", fontWeight = FontWeight.Bold, color = Color(0xFFE65100))
                        }
                        LinearProgressIndicator(
                            progress = { needRatio },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(12.dp),
                            color = Color(0xFF1565C0),
                            trackColor = Color(0xFFE65100)
                        )
                    }
                }
            }

            // 5. Category Breakdown List
            item {
                Text("Expense Breakdown by Category", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }

            if (categoryMap.isEmpty()) {
                item {
                    Text("No expenses recorded for this month.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.outline)
                }
            } else {
                items(categoryMap) { (category, amount) ->
                    val percentage = if (totalExpense > 0) (amount / totalExpense * 100).toInt() else 0
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(category, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text("$percentage% of total expenses", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.outline)
                            }
                            Text("₹${amount.toInt()}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color(0xFFC62828))
                        }
                    }
                }
            }
        }
    }
}
