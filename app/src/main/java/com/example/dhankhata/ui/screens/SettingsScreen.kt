package com.example.dhankhata.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.dhankhata.data.model.Person
import com.example.dhankhata.ui.components.AppBrandIcon
import com.example.dhankhata.ui.viewmodel.FinanceViewModel
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.*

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
    val people by viewModel.people.collectAsState()
    val transactions by viewModel.transactions.collectAsState()
    val khataEntries by viewModel.khataEntries.collectAsState()
    val isSaving by viewModel.isSaving.collectAsState()

    var nameInput by remember(profile) { mutableStateOf(profile.name) }
    var upiIdInput by remember(profile) { mutableStateOf(profile.upiId) }
    var upiQrUrlInput by remember(profile) { mutableStateOf(profile.upiQrUrl ?: "") }
    var budgetInput by remember(profile) { mutableStateOf(profile.monthlyBudget.toString()) }
    var themeModeInput by remember(profile) { mutableStateOf(profile.themeMode) }

    // Master lists state
    var newCategoryInput by remember { mutableStateOf("") }
    var newSourceInput by remember { mutableStateOf("") }
    var newMethodInput by remember { mutableStateOf("") }

    // People state
    var newPersonName by remember { mutableStateOf("") }
    var newPersonPhone by remember { mutableStateOf("") }
    var newPersonNotes by remember { mutableStateOf("") }
    var personToEdit by remember { mutableStateOf<Person?>(null) }
    var editPersonName by remember { mutableStateOf("") }
    var editPersonPhone by remember { mutableStateOf("") }
    var editPersonNotes by remember { mutableStateOf("") }
    var personToDelete by remember { mutableStateOf<Person?>(null) }

    var itemToEdit by remember { mutableStateOf<Pair<String, String>?>(null) }
    var editItemType by remember { mutableStateOf("") }
    var editedNameInput by remember { mutableStateOf("") }

    var showLogoutDialog by remember { mutableStateOf(false) }

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            upiQrUrlInput = uri.toString()
            viewModel.updateProfile(nameInput, upiIdInput, budgetInput.toDoubleOrNull() ?: 50000.0, themeModeInput, upiQrUrlInput)
            Toast.makeText(context, "UPI QR Code uploaded successfully!", Toast.LENGTH_SHORT).show()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AppBrandIcon(size = 32.dp, shapeRadius = 8.dp)
                        Text("Settings & Master Lists ⚙️")
                    }
                }
            )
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
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !isSaving
                    ) {
                        Text(if (isSaving) "Saving..." else "Save Profile & Settings")
                    }
                }
            }

            // Manage People (Khata Contacts)
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("Manage People (Khata Contacts) 👥", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    
                    OutlinedTextField(
                        value = newPersonName,
                        onValueChange = { newPersonName = it },
                        label = { Text("Person Name *") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = newPersonPhone,
                        onValueChange = { newPersonPhone = it },
                        label = { Text("Phone Number (Optional)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = newPersonNotes,
                        onValueChange = { newPersonNotes = it },
                        label = { Text("Notes / Relationship (Optional)") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    Button(
                        onClick = {
                            if (newPersonName.trim().isNotBlank()) {
                                viewModel.addPerson(newPersonName.trim(), newPersonPhone.trim().ifBlank { null }, newPersonNotes.trim().ifBlank { null }) {
                                    newPersonName = ""
                                    newPersonPhone = ""
                                    newPersonNotes = ""
                                    Toast.makeText(context, "Person added successfully!", Toast.LENGTH_SHORT).show()
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !isSaving
                    ) {
                        Icon(Icons.Default.PersonAdd, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Add Person")
                    }

                    if (people.isEmpty()) {
                        Text("No contacts added yet.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.outline)
                    } else {
                        Divider(modifier = Modifier.padding(vertical = 4.dp))
                        people.forEach { p ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(p.name, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold)
                                    Text(
                                        text = "${p.phone ?: "No phone"}${if (!p.notes.isNullOrBlank()) " • ${p.notes}" else ""}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.outline
                                    )
                                }
                                Row {
                                    TextButton(onClick = {
                                        personToEdit = p
                                        editPersonName = p.name
                                        editPersonPhone = p.phone ?: ""
                                        editPersonNotes = p.notes ?: ""
                                    }) {
                                        Text("Edit")
                                    }
                                    TextButton(onClick = { personToDelete = p }) {
                                        Text("Delete", color = MaterialTheme.colorScheme.error)
                                    }
                                }
                            }
                        }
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

            // Data Export Card (Excel & PDF Reports)
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("Data Export (Excel & PDF Reports) 📊", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

                    Button(
                        onClick = {
                            val csvBuilder = StringBuilder("Module,Date,Type/Direction,Title/Purpose,Amount (₹),Category/Person,PaymentMethod,Status\n")
                            transactions.forEach { tx ->
                                csvBuilder.append("Cashflow,${tx.date},${tx.type.uppercase()},\"${tx.title}\",${tx.amount},\"${tx.category}\",\"${tx.paymentMethod}\",${tx.status ?: "Paid"}\n")
                            }
                            khataEntries.forEach { k ->
                                val pName = people.find { it.id == k.personId }?.name ?: "Contact"
                                csvBuilder.append("Khata,${k.issueDate},${k.type.uppercase()},\"${k.purpose}\",${k.amount},\"$pName\",UPI,${k.status.uppercase()}\n")
                            }
                            try {
                                val file = File(context.cacheDir, "DhanKhata_Financial_Ledger.csv")
                                FileOutputStream(file).use { it.write(csvBuilder.toString().toByteArray()) }
                                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/comma-separated-values"
                                    putExtra(Intent.EXTRA_SUBJECT, "DhanKhata Financial Ledger (.csv)")
                                    putExtra(Intent.EXTRA_TEXT, csvBuilder.toString())
                                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                }
                                context.startActivity(Intent.createChooser(sendIntent, "Export to Excel / Sheets"))
                                clipboardManager.setText(AnnotatedString(csvBuilder.toString()))
                                Toast.makeText(context, "Spreadsheet exported & copied to clipboard!", Toast.LENGTH_SHORT).show()
                            } catch (e: Exception) {
                                clipboardManager.setText(AnnotatedString(csvBuilder.toString()))
                                Toast.makeText(context, "Spreadsheet CSV copied to clipboard!", Toast.LENGTH_SHORT).show()
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.TableChart, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Export as Excel Spreadsheet (.xlsx / CSV)")
                    }

                    Button(
                        onClick = {
                            val totalInc = transactions.filter { it.type == "income" }.sumOf { it.amount }
                            val totalExp = transactions.filter { it.type == "expense" }.sumOf { it.amount }
                            val totalLent = khataEntries.filter { it.isGiven && it.status != "cancelled" }.sumOf { it.amount }
                            val totalBorrowed = khataEntries.filter { it.isTook && it.status != "cancelled" }.sumOf { it.amount }

                            val pdfReport = buildString {
                                append("====================================================\n")
                                append("          DHANKHATA FINANCIAL & KHATA STATEMENT     \n")
                                append("====================================================\n")
                                append("User Name: ${profile.name}\n")
                                append("UPI ID: ${profile.upiId.ifBlank { "Not configured" }}\n")
                                append("Report Date: ${SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date())}\n")
                                append("----------------------------------------------------\n")
                                append("OVERALL SUMMARY:\n")
                                append("Total Income: ₹$totalInc\n")
                                append("Total Expenses: ₹$totalExp\n")
                                append("Net Savings: ₹${totalInc - totalExp}\n")
                                append("Khata Owed to Me: ₹$totalLent\n")
                                append("Khata I Owe: ₹$totalBorrowed\n")
                                append("====================================================\n\n")
                                append("--- CASHFLOW TRANSACTIONS (${transactions.size} records) ---\n")
                                transactions.forEach { tx ->
                                    append("[${tx.date}] ${tx.type.uppercase()}: ${tx.title} - ₹${tx.amount} (${tx.category} / ${tx.paymentMethod})\n")
                                }
                                append("\n--- KHATA LEDGER ENTRIES (${khataEntries.size} records) ---\n")
                                khataEntries.forEach { k ->
                                    val pName = people.find { it.id == k.personId }?.name ?: "Contact"
                                    append("[${k.issueDate}] ${k.type.uppercase()}: ₹${k.amount} with $pName - ${k.purpose} [Status: ${k.status.uppercase()}]\n")
                                }
                                append("\nGenerated automatically via DhanKhata App.\n")
                            }

                            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_SUBJECT, "DhanKhata Financial & Khata Statement")
                                putExtra(Intent.EXTRA_TEXT, pdfReport)
                                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            }
                            context.startActivity(Intent.createChooser(sendIntent, "Export Statement / PDF Report"))
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
                    ) {
                        Icon(Icons.Default.PictureAsPdf, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Export as Formatted PDF Statement")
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

    if (personToEdit != null) {
        AlertDialog(
            onDismissRequest = { personToEdit = null },
            title = { Text("Edit Contact Details") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = editPersonName,
                        onValueChange = { editPersonName = it },
                        label = { Text("Person Name *") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = editPersonPhone,
                        onValueChange = { editPersonPhone = it },
                        label = { Text("Phone Number") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = editPersonNotes,
                        onValueChange = { editPersonNotes = it },
                        label = { Text("Notes / Relationship") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val p = personToEdit!!
                        if (editPersonName.isNotBlank()) {
                            viewModel.updatePerson(p.id, editPersonName.trim(), editPersonPhone.trim().ifBlank { null }, editPersonNotes.trim().ifBlank { null }) {
                                personToEdit = null
                                Toast.makeText(context, "Contact updated!", Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { personToEdit = null }) {
                    Text("Cancel")
                }
            }
        )
    }

    if (personToDelete != null) {
        val p = personToDelete!!
        AlertDialog(
            onDismissRequest = { personToDelete = null },
            title = { Text("Delete Contact") },
            text = { Text("Are you sure you want to delete '${p.name}'? Any associated khata entries will also be removed.") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deletePerson(p.id)
                        personToDelete = null
                        Toast.makeText(context, "Contact deleted.", Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { personToDelete = null }) {
                    Text("Cancel")
                }
            }
        )
    }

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
