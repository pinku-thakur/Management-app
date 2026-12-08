package com.example.dhankhata.ui.screens

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ClipboardManager
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.dhankhata.ui.viewmodel.FinanceViewModel
import org.json.JSONArray
import org.json.JSONObject

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: FinanceViewModel,
    onLogout: () -> Unit
) {
    val context = LocalContext.current
    val clipboardManager: ClipboardManager = LocalClipboardManager.current
    val profile by viewModel.profile.collectAsState()
    val categories by viewModel.categories.collectAsState()
    val incomeSources by viewModel.incomeSources.collectAsState()
    val paymentMethods by viewModel.paymentMethods.collectAsState()
    val transactions by viewModel.transactions.collectAsState()

    var nameInput by remember(profile) { mutableStateOf(profile.name) }
    var upiIdInput by remember(profile) { mutableStateOf(profile.upiId) }
    var upiQrUrlInput by remember(profile) { mutableStateOf(profile.upiQrUrl ?: "") }
    var budgetInput by remember(profile) { mutableStateOf(profile.monthlyBudget.toString()) }
    var themeModeInput by remember(profile) { mutableStateOf(profile.themeMode) }

    var newCategoryInput by remember { mutableStateOf("") }
    var newSourceInput by remember { mutableStateOf("") }
    var newMethodInput by remember { mutableStateOf("") }

    // Edit state dialog
    var itemToEdit by remember { mutableStateOf<Pair<String, String>?>(null) }
    var editItemType by remember { mutableStateOf("") } // "category", "source", "method"
    var editedNameInput by remember { mutableStateOf("") }

    var showLogoutDialog by remember { mutableStateOf(false) }

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            upiQrUrlInput = uri.toString()
            viewModel.updateProfile(nameInput, upiIdInput, budgetInput.toDoubleOrNull() ?: 50000.0, themeModeInput, upiQrUrlInput)
            Toast.makeText(context, "UPI QR Code image uploaded successfully!", Toast.LENGTH_SHORT).show()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Settings & Master Lists ⚙️") })
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
                .padding(bottom = 160.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Profile & Payment Setup Card
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("Profile & Payment Setup", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = { nameInput = it },
                        label = { Text("Your Name") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = upiIdInput,
                        onValueChange = { upiIdInput = it },
                        label = { Text("Default UPI ID (e.g. name@paytm)") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    // UPI QR Code Image Picker (No text input box)
                    Text("UPI QR Code Image", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                    if (upiQrUrlInput.isNotBlank()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("QR Code uploaded ✅", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                TextButton(onClick = { imagePickerLauncher.launch("image/*") }) {
                                    Text("Replace QR")
                                }
                                TextButton(onClick = {
                                    upiQrUrlInput = ""
                                    viewModel.updateProfile(nameInput, upiIdInput, budgetInput.toDoubleOrNull() ?: 50000.0, themeModeInput, null)
                                    Toast.makeText(context, "QR code removed", Toast.LENGTH_SHORT).show()
                                }) {
                                    Text("Remove QR", color = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    } else {
                        Button(
                            onClick = { imagePickerLauncher.launch("image/*") },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.Upload, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Upload UPI QR Code Image")
                        }
                    }

                    OutlinedTextField(
                        value = budgetInput,
                        onValueChange = { budgetInput = it },
                        label = { Text("Monthly Budget (₹)") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    Text("App Theme Mode:", style = MaterialTheme.typography.bodyMedium)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = themeModeInput == "light",
                            onClick = { themeModeInput = "light" },
                            label = { Text("Light ☀️") }
                        )
                        FilterChip(
                            selected = themeModeInput == "dark",
                            onClick = { themeModeInput = "dark" },
                            label = { Text("Dark 🌙") }
                        )
                        FilterChip(
                            selected = themeModeInput == "system",
                            onClick = { themeModeInput = "system" },
                            label = { Text("System 🔄") }
                        )
                    }

                    Button(
                        onClick = {
                            val budget = budgetInput.toDoubleOrNull() ?: 50000.0
                            viewModel.updateProfile(nameInput, upiIdInput, budget, themeModeInput, upiQrUrlInput.ifBlank { null })
                            Toast.makeText(context, "Settings saved successfully!", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Save Profile & Settings")
                    }
                }
            }

            // Manage Master Lists: Categories
            MasterListCardWithEdit(
                title = "Expense Categories",
                items = categories.map { it.id to it.name },
                inputVal = newCategoryInput,
                onInputValChange = { newCategoryInput = it },
                onAdd = {
                    if (newCategoryInput.isNotBlank()) {
                        viewModel.addCategory(newCategoryInput)
                        newCategoryInput = ""
                    }
                },
                onEdit = { id, name ->
                    editItemType = "category"
                    itemToEdit = id to name
                    editedNameInput = name
                },
                onDelete = { id -> viewModel.deleteCategory(id) }
            )

            // Manage Master Lists: Income Sources
            MasterListCardWithEdit(
                title = "Income Sources",
                items = incomeSources.map { it.id to it.name },
                inputVal = newSourceInput,
                onInputValChange = { newSourceInput = it },
                onAdd = {
                    if (newSourceInput.isNotBlank()) {
                        viewModel.addIncomeSource(newSourceInput)
                        newSourceInput = ""
                    }
                },
                onEdit = { id, name ->
                    editItemType = "source"
                    itemToEdit = id to name
                    editedNameInput = name
                },
                onDelete = { id -> viewModel.deleteIncomeSource(id) }
            )

            // Manage Master Lists: Payment Methods
            MasterListCardWithEdit(
                title = "Payment Methods",
                items = paymentMethods.map { it.id to it.name },
                inputVal = newMethodInput,
                onInputValChange = { newMethodInput = it },
                onAdd = {
                    if (newMethodInput.isNotBlank()) {
                        viewModel.addPaymentMethod(newMethodInput)
                        newMethodInput = ""
                    }
                },
                onEdit = { id, name ->
                    editItemType = "method"
                    itemToEdit = id to name
                    editedNameInput = name
                },
                onDelete = { id -> viewModel.deletePaymentMethod(id) }
            )

            // Data & Backup Card
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("Data & Backup", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Button(
                        onClick = {
                            val jsonArray = JSONArray()
                            transactions.forEach { tx ->
                                jsonArray.put(JSONObject().apply {
                                    put("id", tx.id)
                                    put("title", tx.title)
                                    put("amount", tx.amount)
                                    put("type", tx.type)
                                    put("date", tx.date)
                                })
                            }
                            clipboardManager.setText(AnnotatedString(jsonArray.toString(2)))
                            Toast.makeText(context, "JSON Backup copied to clipboard!", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Export JSON Backup")
                    }
                }
            }

            // Account / Logout Card
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("Account & Session", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onErrorContainer)
                    OutlinedButton(
                        onClick = { showLogoutDialog = true },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)
                    ) {
                        Icon(Icons.Default.Logout, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Logout / Sign Out")
                    }
                }
            }
        }
    }

    // Edit Item Dialog
    if (itemToEdit != null) {
        AlertDialog(
            onDismissRequest = { itemToEdit = null },
            title = { Text("Edit Item") },
            text = {
                OutlinedTextField(
                    value = editedNameInput,
                    onValueChange = { editedNameInput = it },
                    label = { Text("New Name") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val id = itemToEdit!!.first
                        if (editedNameInput.isNotBlank()) {
                            when (editItemType) {
                                "category" -> viewModel.updateCategory(id, editedNameInput)
                                "source" -> viewModel.updateIncomeSource(id, editedNameInput)
                                "method" -> viewModel.updatePaymentMethod(id, editedNameInput)
                            }
                        }
                        itemToEdit = null
                    }
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { itemToEdit = null }) {
                    Text("Cancel")
                }
            }
        )
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text("Confirm Logout") },
            text = { Text("Are you sure you want to sign out of your session?") },
            confirmButton = {
                Button(
                    onClick = {
                        showLogoutDialog = false
                        onLogout()
                    }
                ) {
                    Text("Logout")
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
fun MasterListCardWithEdit(
    title: String,
    items: List<Pair<String, String>>,
    inputVal: String,
    onInputValChange: (String) -> Unit,
    onAdd: () -> Unit,
    onEdit: (String, String) -> Unit,
    onDelete: (String) -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("Manage $title", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = inputVal,
                    onValueChange = onInputValChange,
                    label = { Text("Add new $title") },
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
                Button(onClick = onAdd) {
                    Text("Add")
                }
            }
            items.forEach { (id, itemName) ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(itemName, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                    Row {
                        TextButton(onClick = { onEdit(id, itemName) }) {
                            Text("Edit")
                        }
                        TextButton(onClick = { onDelete(id) }) {
                            Text("Delete", color = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
        }
    }
}
