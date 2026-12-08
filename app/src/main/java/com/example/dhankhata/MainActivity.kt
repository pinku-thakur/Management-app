package com.example.dhankhata

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.dhankhata.ui.components.AddKhataDialog
import com.example.dhankhata.ui.components.AddTransactionDialog
import com.example.dhankhata.ui.screens.*
import com.example.ui.theme.MyApplicationTheme
import com.example.dhankhata.ui.viewmodel.FinanceViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: FinanceViewModel = viewModel()
            val profile by viewModel.profile.collectAsState()
            val darkTheme = when (profile.themeMode) {
                "dark" -> true
                "light" -> false
                else -> isSystemInDarkTheme()
            }
            MyApplicationTheme(darkTheme = darkTheme) {
                MainAppHost(viewModel)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAppHost(viewModel: FinanceViewModel) {
    var isLoggedIn by remember { mutableStateOf(true) }
    var selectedTab by remember { mutableIntStateOf(0) }
    var showQuickAddMenu by remember { mutableStateOf(false) }
    var showAddTransactionDialog by remember { mutableStateOf<String?>(null) }
    var showAddKhataDialog by remember { mutableStateOf(false) }

    val categories by viewModel.categories.collectAsState()
    val incomeSources by viewModel.incomeSources.collectAsState()
    val paymentMethods by viewModel.paymentMethods.collectAsState()
    val people by viewModel.people.collectAsState()

    if (!isLoggedIn) {
        // Login / Welcome Screen
        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Default.AccountBalanceWallet,
                    contentDescription = null,
                    modifier = Modifier.size(80.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text("DhanKhata", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
                Text("Personal Finance & Khata Management", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.outline)
                Spacer(modifier = Modifier.height(32.dp))
                Button(
                    onClick = { isLoggedIn = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Sign in with Google / Continue")
                }
            }
        }
    } else {
        Scaffold(
            bottomBar = {
                NavigationBar {
                    NavigationBarItem(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
                        label = { Text("Home") }
                    )
                    NavigationBarItem(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        icon = { Icon(Icons.Default.Book, contentDescription = "Khata") },
                        label = { Text("Khata") }
                    )
                    NavigationBarItem(
                        selected = selectedTab == 2,
                        onClick = { selectedTab = 2 },
                        icon = { Icon(Icons.Default.AccountBalanceWallet, contentDescription = "Cashflow") },
                        label = { Text("Cashflow") }
                    )
                    NavigationBarItem(
                        selected = selectedTab == 3,
                        onClick = { selectedTab = 3 },
                        icon = { Icon(Icons.Default.BarChart, contentDescription = "Analytics") },
                        label = { Text("Analytics") }
                    )
                    NavigationBarItem(
                        selected = selectedTab == 4,
                        onClick = { selectedTab = 4 },
                        icon = { Icon(Icons.Default.Settings, contentDescription = "Settings") },
                        label = { Text("Settings") }
                    )
                }
            },
            floatingActionButton = {
                Box {
                    FloatingActionButton(onClick = { showQuickAddMenu = true }) {
                        Icon(Icons.Default.Add, contentDescription = "Quick Add")
                    }
                    DropdownMenu(
                        expanded = showQuickAddMenu,
                        onDismissRequest = { showQuickAddMenu = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("Add Expense 📉") },
                            onClick = {
                                showQuickAddMenu = false
                                showAddTransactionDialog = "expense"
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Add Income 📈") },
                            onClick = {
                                showQuickAddMenu = false
                                showAddTransactionDialog = "income"
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("New Khata Entry 🤝") },
                            onClick = {
                                showQuickAddMenu = false
                                showAddKhataDialog = true
                            }
                        )
                    }
                }
            }
        ) { padding ->
            Box(modifier = Modifier.padding(padding)) {
                when (selectedTab) {
                    0 -> HomeScreen(
                        viewModel = viewModel,
                        onNavigateToKhata = { selectedTab = 1 },
                        onNavigateToCashflow = { selectedTab = 2 },
                        onOpenAddTransaction = { showAddTransactionDialog = "expense" }
                    )
                    1 -> KhataScreen(
                        viewModel = viewModel,
                        onOpenAddKhata = { showAddKhataDialog = true },
                        onNavigateToSettings = { selectedTab = 4 }
                    )
                    2 -> CashflowScreen(
                        viewModel = viewModel,
                        onOpenAddTransaction = { type -> showAddTransactionDialog = type }
                    )
                    3 -> AnalyticsScreen(viewModel = viewModel)
                    4 -> SettingsScreen(
                        viewModel = viewModel,
                        onLogout = { isLoggedIn = false }
                    )
                }
            }
        }

        if (showAddTransactionDialog != null) {
            AddTransactionDialog(
                initialType = showAddTransactionDialog!!,
                categories = categories,
                incomeSources = incomeSources,
                paymentMethods = paymentMethods,
                onDismiss = { showAddTransactionDialog = null },
                onSave = { tx ->
                    viewModel.addTransaction(tx) {
                        showAddTransactionDialog = null
                    }
                }
            )
        }

        if (showAddKhataDialog) {
            AddKhataDialog(
                people = people,
                onDismiss = { showAddKhataDialog = false },
                onSavePersonAndEntry = { name, entry ->
                    viewModel.addPerson(name, null) { newPerson ->
                        viewModel.addKhataEntry(entry.copy(personId = newPerson.id)) {
                            showAddKhataDialog = false
                        }
                    }
                },
                onSaveEntry = { entry ->
                    viewModel.addKhataEntry(entry) {
                        showAddKhataDialog = false
                    }
                }
            )
        }
    }
}
