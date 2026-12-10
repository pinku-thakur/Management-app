package com.example.dhankhata.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.dhankhata.ui.viewmodel.FinanceViewModel
import java.util.Calendar

@Composable
fun HomeScreen(
    viewModel: FinanceViewModel,
    onNavigateToKhata: () -> Unit,
    onNavigateToCashflow: () -> Unit,
    onOpenAddTransaction: () -> Unit
) {
    val profile by viewModel.profile.collectAsState()
    val khataEntries by viewModel.khataEntries.collectAsState()
    val selectedMonth by viewModel.selectedMonthYear.collectAsState()

    val monthTransactions = viewModel.getTransactionsForSelectedMonth()
    val totalIncome = monthTransactions.filter { it.type == "income" }.sumOf { it.amount }
    val totalExpense = monthTransactions.filter { it.type == "expense" }.sumOf { it.amount }
    val netBalance = totalIncome - totalExpense

    // Net Khata overview
    val totalOwedToMe = khataEntries.filter { it.isGiven && it.status == "pending" }.sumOf { it.amount }
    val totalIOwe = khataEntries.filter { it.isTook && it.status == "pending" }.sumOf { it.amount }

    // Safe Daily Spend guidance
    val calendar = Calendar.getInstance()
    val totalDaysInMonth = calendar.getActualMaximum(Calendar.DAY_OF_MONTH)
    val currentDay = calendar.get(Calendar.DAY_OF_MONTH)
    val remainingDays = (totalDaysInMonth - currentDay).coerceAtLeast(1)
    val monthlyBudget = profile.monthlyBudget
    val remainingBudget = (monthlyBudget - totalExpense).coerceAtLeast(0.0)
    val safeDailySpend = remainingBudget / remainingDays

    val isOverSpending = totalExpense > monthlyBudget * 0.8

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        contentPadding = PaddingValues(bottom = 140.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Top Brand Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                com.example.dhankhata.ui.components.AppBrandIcon(size = 40.dp, shapeRadius = 10.dp)
                Column {
                    Text(
                        text = "DhanKhata",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Welcome, ${profile.name.ifBlank { "User" }} 👋",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.outline
                    )
                }
            }
        }

        // Month Selector Header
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
                        Icon(Icons.Default.ChevronLeft, contentDescription = "Previous Month")
                    }
                    Text(
                        text = "Month: $selectedMonth",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(onClick = { viewModel.setSelectedMonthYear("12/2026") }) {
                        Icon(Icons.Default.ChevronRight, contentDescription = "Next Month")
                    }
                }
            }
        }

        // Overspending Alert Banner
        if (isOverSpending) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Warning, contentDescription = "Alert", tint = MaterialTheme.colorScheme.error)
                        Column {
                            Text(
                                text = "Overspending Warning!",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "You have spent over 80% of your monthly budget (₹${monthlyBudget.toInt()}).",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                        }
                    }
                }
            }
        }

        // Summary Cards Grid (Income, Expenses, Net Balance)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Card(modifier = Modifier.weight(1f)) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Income 📈", style = MaterialTheme.typography.bodySmall)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("₹${totalIncome.toInt()}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color(0xFF2E7D32))
                    }
                }
                Card(modifier = Modifier.weight(1f)) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Expenses 📉", style = MaterialTheme.typography.bodySmall)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("₹${totalExpense.toInt()}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color(0xFFC62828))
                    }
                }
                Card(modifier = Modifier.weight(1f)) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Net Savings 💰", style = MaterialTheme.typography.bodySmall)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("₹${netBalance.toInt()}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = if (netBalance >= 0) Color(0xFF1565C0) else Color(0xFFC62828))
                    }
                }
            }
        }

        // Safe Daily Spend Guidance & Khata Overview Card
        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("💡 Safe Daily Spend Guidance", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Text("Remaining Budget: ₹${remainingBudget.toInt()} for $remainingDays days", style = MaterialTheme.typography.bodyMedium)
                    Text("Recommended Daily Limit: ₹${safeDailySpend.toInt()} / day", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    
                    Divider(modifier = Modifier.padding(vertical = 8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Owes Me (Khata) 🟢", style = MaterialTheme.typography.bodySmall)
                            Text("₹${totalOwedToMe.toInt()}", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold, color = Color(0xFF2E7D32))
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("I Owe (Khata) 🔴", style = MaterialTheme.typography.bodySmall)
                            Text("₹${totalIOwe.toInt()}", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold, color = Color(0xFFC62828))
                        }
                    }
                }
            }
        }

        // Recent Transactions Section Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Recent Cashflow", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                TextButton(onClick = onNavigateToCashflow) {
                    Text("View All")
                }
            }
        }

        items(monthTransactions.take(4)) { tx ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (tx.type == "income") Icons.Default.ArrowDownward else Icons.Default.ArrowUpward,
                            contentDescription = null,
                            tint = if (tx.type == "income") Color(0xFF2E7D32) else Color(0xFFC62828)
                        )
                        Column {
                            Text(tx.title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold)
                            Text("${tx.category} • ${tx.date}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.outline)
                        }
                    }
                    Text(
                        text = "${if (tx.type == "income") "+" else "-"}₹${tx.amount.toInt()}",
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Bold,
                        color = if (tx.type == "income") Color(0xFF2E7D32) else Color(0xFFC62828)
                    )
                }
            }
        }
    }
}
