package com.example.dhankhata.ui.components

import android.content.Intent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ClipboardManager
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.text.font.FontWeight
import com.example.dhankhata.data.model.*
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTransactionDialog(
    initialType: String = "expense", // "income" or "expense"
    categories: List<CategoryItem>,
    incomeSources: List<IncomeSource>,
    paymentMethods: List<PaymentMethodItem>,
    onDismiss: () -> Unit,
    onSave: (Transaction) -> Unit
) {
    var type by remember { mutableStateOf(initialType) }
    var title by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(categories.firstOrNull()?.name ?: "Food") }
    var source by remember { mutableStateOf(incomeSources.firstOrNull()?.name ?: "My Salary") }
    var paymentMethod by remember { mutableStateOf(paymentMethods.firstOrNull()?.name ?: "UPI") }
    var needWant by remember { mutableStateOf("need") } // "need" or "want"
    var notes by remember { mutableStateOf("") }
    
    val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
    var date by remember { mutableStateOf(dateFormat.format(Date())) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (type == "expense") "Add Expense" else "Add Income") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Type selector
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    SegmentedButton(
                        selected = type == "expense",
                        onClick = { type = "expense" },
                        shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2)
                    ) {
                        Text("Expense")
                    }
                    SegmentedButton(
                        selected = type == "income",
                        onClick = { type = "income" },
                        shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2)
                    ) {
                        Text("Income")
                    }
                }

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text(if (type == "expense") "Expense Title (e.g. Grocery)" else "Income Title (e.g. Freelance)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                OutlinedTextField(
                    value = amount,
                    onValueChange = { amount = it },
                    label = { Text("Amount (₹)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                if (type == "expense") {
                    // Category dropdown
                    var expandedCat by remember { mutableStateOf(false) }
                    ExposedDropdownMenuBox(
                        expanded = expandedCat,
                        onExpandedChange = { expandedCat = !expandedCat }
                    ) {
                        OutlinedTextField(
                            value = category,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Category") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedCat) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor()
                        )
                        ExposedDropdownMenu(
                            expanded = expandedCat,
                            onDismissRequest = { expandedCat = false }
                        ) {
                            categories.forEach { cat ->
                                DropdownMenuItem(
                                    text = { Text(cat.name) },
                                    onClick = {
                                        category = cat.name
                                        expandedCat = false
                                    }
                                )
                            }
                        }
                    }

                    // Need vs Want selector
                    Text("Expense Nature:", style = MaterialTheme.typography.bodyMedium)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = needWant == "need",
                            onClick = { needWant = "need" },
                            label = { Text("Need 🛡️") }
                        )
                        FilterChip(
                            selected = needWant == "want",
                            onClick = { needWant = "want" },
                            label = { Text("Want 🎉") }
                        )
                    }
                } else {
                    // Income Source
                    var expandedSrc by remember { mutableStateOf(false) }
                    ExposedDropdownMenuBox(
                        expanded = expandedSrc,
                        onExpandedChange = { expandedSrc = !expandedSrc }
                    ) {
                        OutlinedTextField(
                            value = source,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Income Source") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedSrc) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor()
                        )
                        ExposedDropdownMenu(
                            expanded = expandedSrc,
                            onDismissRequest = { expandedSrc = false }
                        ) {
                            incomeSources.forEach { src ->
                                DropdownMenuItem(
                                    text = { Text(src.name) },
                                    onClick = {
                                        source = src.name
                                        expandedSrc = false
                                    }
                                )
                            }
                        }
                    }
                }

                // Payment Method
                var expandedPm by remember { mutableStateOf(false) }
                ExposedDropdownMenuBox(
                    expanded = expandedPm,
                    onExpandedChange = { expandedPm = !expandedPm }
                ) {
                    OutlinedTextField(
                        value = paymentMethod,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Payment Method") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedPm) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor()
                    )
                    ExposedDropdownMenu(
                        expanded = expandedPm,
                        onDismissRequest = { expandedPm = false }
                    ) {
                        paymentMethods.forEach { pm ->
                            DropdownMenuItem(
                                text = { Text(pm.name) },
                                onClick = {
                                    paymentMethod = pm.name
                                    expandedPm = false
                                }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = date,
                    onValueChange = { date = it },
                    label = { Text("Date (DD/MM/YYYY)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Notes / Description (Optional)") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amt = amount.toDoubleOrNull() ?: 0.0
                    if (title.isNotBlank() && amt > 0.0) {
                        onSave(
                            Transaction(
                                type = type,
                                title = title,
                                amount = amt,
                                date = date,
                                category = if (type == "expense") category else "Income",
                                source = if (type == "income") source else null,
                                paymentMethod = paymentMethod,
                                needWant = needWant,
                                notes = notes.ifBlank { null }
                            )
                        )
                    }
                }
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddKhataDialog(
    people: List<Person>,
    onDismiss: () -> Unit,
    onSavePersonAndEntry: (String, KhataEntry) -> Unit,
    onSaveEntry: (KhataEntry) -> Unit
) {
    var type by remember { mutableStateOf("given") } // "given" (I Gave) or "took" (I Took)
    var categoryType by remember { mutableStateOf("friend") } // "friend" or "loan"
    var selectedPersonId by remember { mutableStateOf(people.firstOrNull()?.id ?: "") }
    var isNewPerson by remember { mutableStateOf(people.isEmpty()) }
    var newPersonName by remember { mutableStateOf("") }
    var newPersonPhone by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var purpose by remember { mutableStateOf("") }
    var reminderTone by remember { mutableStateOf("soft") } // "soft" or "firm"

    val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
    var issueDate by remember { mutableStateOf(dateFormat.format(Date())) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("New Khata Entry") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    SegmentedButton(
                        selected = type == "given",
                        onClick = { type = "given" },
                        shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2)
                    ) {
                        Text("I Gave (Lent)")
                    }
                    SegmentedButton(
                        selected = type == "took",
                        onClick = { type = "took" },
                        shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2)
                    ) {
                        Text("I Took (Borrowed)")
                    }
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = categoryType == "friend",
                        onClick = { categoryType = "friend" },
                        label = { Text("As a Friend 🤝") }
                    )
                    FilterChip(
                        selected = categoryType == "loan",
                        onClick = { categoryType = "loan" },
                        label = { Text("As a Loan 📝") }
                    )
                }

                if (people.isNotEmpty() && !isNewPerson) {
                    var expandedPerson by remember { mutableStateOf(false) }
                    val currentPersonName = people.find { it.id == selectedPersonId }?.name ?: "Select Person"
                    ExposedDropdownMenuBox(
                        expanded = expandedPerson,
                        onExpandedChange = { expandedPerson = !expandedPerson }
                    ) {
                        OutlinedTextField(
                            value = currentPersonName,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Person") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedPerson) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor()
                        )
                        ExposedDropdownMenu(
                            expanded = expandedPerson,
                            onDismissRequest = { expandedPerson = false }
                        ) {
                            people.forEach { p ->
                                DropdownMenuItem(
                                    text = { Text(p.name) },
                                    onClick = {
                                        selectedPersonId = p.id
                                        expandedPerson = false
                                    }
                                )
                            }
                            DropdownMenuItem(
                                text = { Text("+ Add New Person") },
                                onClick = {
                                    isNewPerson = true
                                    expandedPerson = false
                                }
                            )
                        }
                    }
                } else {
                    OutlinedTextField(
                        value = newPersonName,
                        onValueChange = { newPersonName = it },
                        label = { Text("Person Name") },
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
                    if (people.isNotEmpty()) {
                        TextButton(onClick = { isNewPerson = false }) {
                            Text("Select from existing people")
                        }
                    }
                }

                OutlinedTextField(
                    value = amount,
                    onValueChange = { amount = it },
                    label = { Text("Amount (₹)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                OutlinedTextField(
                    value = purpose,
                    onValueChange = { purpose = it },
                    label = { Text("Purpose / Reason (e.g. Lunch, Rent)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                OutlinedTextField(
                    value = issueDate,
                    onValueChange = { issueDate = it },
                    label = { Text("Date (DD/MM/YYYY)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                // Reminder Tone
                Text("Reminder Tone:", style = MaterialTheme.typography.bodyMedium)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = reminderTone == "soft",
                        onClick = { reminderTone = "soft" },
                        label = { Text("Soft & friendly 😊") }
                    )
                    FilterChip(
                        selected = reminderTone == "firm",
                        onClick = { reminderTone = "firm" },
                        label = { Text("Firm & formal ⚠️") }
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amt = amount.toDoubleOrNull() ?: 0.0
                    if (amt > 0.0 && purpose.isNotBlank()) {
                        val entry = KhataEntry(
                            personId = selectedPersonId,
                            type = type,
                            categoryType = categoryType,
                            amount = amt,
                            issueDate = issueDate,
                            purpose = purpose,
                            status = "pending",
                            reminderTone = reminderTone
                        )
                        if (isNewPerson && newPersonName.isNotBlank()) {
                            onSavePersonAndEntry(newPersonName, entry.copy(personId = ""))
                        } else if (selectedPersonId.isNotBlank()) {
                            onSaveEntry(entry)
                        }
                    }
                }
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun ShareSummaryDialog(
    person: Person,
    pendingAmount: Double,
    isOwedToMe: Boolean,
    upiId: String,
    upiQrUrl: String?,
    reminderTone: String,
    entries: List<KhataEntry>,
    onDismiss: () -> Unit,
    onNavigateToSettings: () -> Unit
) {
    val context = LocalContext.current
    val clipboardManager: ClipboardManager = LocalClipboardManager.current

    val hasUpiSetup = upiId.isNotBlank()

    val tonePrefix = if (reminderTone == "soft") {
        "Hey ${person.name} ji! 😊 Hope you are doing great."
    } else {
        "Dear ${person.name}, this is a formal statement regarding pending accounts."
    }

    val actionText = if (isOwedToMe) "You have a pending balance of ₹$pendingAmount to pay back." else "I have a pending balance of ₹$pendingAmount to pay you."
    
    val summaryDetails = entries.filter { it.status != "cancelled" }.joinToString("\n") { 
        "- ${it.issueDate}: ₹${it.amount} (${it.purpose}) [${it.type}]"
    }

    val upiLink = if (hasUpiSetup) "upi://pay?pa=$upiId&pn=${person.name}&am=$pendingAmount&cu=INR" else ""

    val fullMessage = buildString {
        append("$tonePrefix\n\n$actionText\n\nPending Details:\n$summaryDetails\n\n")
        if (upiLink.isNotBlank()) {
            append("Pay via UPI Link: $upiLink\n")
        }
        append("Sent via DhanKhata")
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Share Summary & QR") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Status Indicator
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = if (hasUpiSetup) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.errorContainer
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (hasUpiSetup) Icons.Default.CheckCircle else Icons.Default.Warning,
                            contentDescription = null
                        )
                        Column {
                            Text(
                                text = if (hasUpiSetup) "Saved UPI & QR ready ✅" else "Setup UPI & QR once ⚠️",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            if (!hasUpiSetup) {
                                TextButton(onClick = {
                                    onDismiss()
                                    onNavigateToSettings()
                                }) {
                                    Text("Configure in Settings / Profile ->")
                                }
                            }
                        }
                    }
                }

                Text("Preview Message:", style = MaterialTheme.typography.labelMedium)
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = fullMessage,
                        modifier = Modifier.padding(12.dp),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                if (hasUpiSetup) {
                    Text("UPI ID: $upiId", style = MaterialTheme.typography.bodySmall)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        modifier = Modifier.weight(1f),
                        onClick = {
                            clipboardManager.setText(AnnotatedString(fullMessage))
                        }
                    ) {
                        Text("Copy Message")
                    }
                    Button(
                        modifier = Modifier.weight(1f),
                        onClick = {
                            val intent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, fullMessage)
                                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            }
                            context.startActivity(Intent.createChooser(intent, "Share via WhatsApp"))
                        }
                    ) {
                        Text("WhatsApp")
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        }
    )
}
