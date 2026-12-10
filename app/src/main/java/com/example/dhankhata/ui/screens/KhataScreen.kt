package com.example.dhankhata.ui.screens

import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.dhankhata.data.model.KhataEntry
import com.example.dhankhata.data.model.Person
import com.example.dhankhata.ui.components.ShareSummaryDialog
import com.example.dhankhata.ui.viewmodel.FinanceViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KhataScreen(
    viewModel: FinanceViewModel,
    onOpenAddKhata: () -> Unit,
    onNavigateToSettings: () -> Unit
) {
    val people by viewModel.people.collectAsState()
    val khataEntries by viewModel.khataEntries.collectAsState()
    val profile by viewModel.profile.collectAsState()

    var searchQuery by remember { mutableStateOf("") }
    var filterTab by remember { mutableStateOf("All") } // "All", "Owes me", "I owe"
    var selectedPersonForLedger by remember { mutableStateOf<Person?>(null) }
    var showShareDialogForPerson by remember { mutableStateOf<Person?>(null) }

    val filteredPeople = people.filter { it.name.contains(searchQuery, ignoreCase = true) }

    if (selectedPersonForLedger != null) {
        PersonLedgerScreen(
            person = selectedPersonForLedger!!,
            viewModel = viewModel,
            onBack = { selectedPersonForLedger = null },
            onShare = { showShareDialogForPerson = selectedPersonForLedger }
        )
    } else {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            com.example.dhankhata.ui.components.AppBrandIcon(size = 32.dp, shapeRadius = 8.dp)
                            Text("Khata & Loans 🤝")
                        }
                    },
                    actions = {
                        IconButton(onClick = onOpenAddKhata) {
                            Icon(Icons.Default.Add, contentDescription = "Add Khata Entry")
                        }
                    }
                )
            }
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Search bar
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    label = { Text("Search person name...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                // Filter Chips
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = filterTab == "All",
                        onClick = { filterTab = "All" },
                        label = { Text("All People") }
                    )
                    FilterChip(
                        selected = filterTab == "Owes me",
                        onClick = { filterTab = "Owes me" },
                        label = { Text("Owes Me 🟢") }
                    )
                    FilterChip(
                        selected = filterTab == "I owe",
                        onClick = { filterTab = "I owe" },
                        label = { Text("I Owe 🔴") }
                    )
                }

                // People List with Accurate Net Balances
                LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(filteredPeople) { person ->
                        val personEntries = khataEntries.filter { it.personId == person.id && it.status != "cancelled" }
                        val givenTotal = personEntries.filter { it.isGiven }.sumOf { it.amount }
                        val tookTotal = personEntries.filter { it.isTook }.sumOf { it.amount }
                        val repaidTotal = personEntries.filter { it.isRepayment }.sumOf { it.amount }

                        val isBorrowing = tookTotal > givenTotal
                        val original = if (isBorrowing) tookTotal else givenTotal
                        val remaining = (original - repaidTotal).coerceAtLeast(0.0)
                        val netBalance = if (isBorrowing) -remaining else remaining

                        if (filterTab == "Owes me" && netBalance <= 0) return@items
                        if (filterTab == "I owe" && netBalance >= 0) return@items

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selectedPersonForLedger = person },
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(person.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Text(person.phone ?: "No phone number", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.outline)
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = if (netBalance >= 0) "Gets ₹$netBalance" else "Gives ₹${-netBalance}",
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = if (netBalance >= 0) Color(0xFF2E7D32) else Color(0xFFC62828)
                                    )
                                    Text(
                                        text = if (netBalance >= 0) "Owes you" else "You owe",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.outline
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showShareDialogForPerson != null) {
        val person = showShareDialogForPerson!!
        val personEntries = khataEntries.filter { it.personId == person.id && it.status != "cancelled" }
        val givenTotal = personEntries.filter { it.type == "given" }.sumOf { it.amount }
        val tookTotal = personEntries.filter { it.type == "took" }.sumOf { it.amount }
        val repaidTotal = personEntries.filter { it.type == "repayment" }.sumOf { it.amount }
        val isBorrowing = tookTotal > givenTotal
        val original = if (isBorrowing) tookTotal else givenTotal
        val remaining = (original - repaidTotal).coerceAtLeast(0.0)
        val tone = personEntries.firstOrNull()?.reminderTone ?: "soft"

        personEntries.forEach { viewModel.updateKhataStatus(it.id, "shared") }

        ShareSummaryDialog(
            person = person,
            pendingAmount = remaining,
            isOwedToMe = !isBorrowing,
            upiId = profile.upiId,
            upiQrUrl = profile.upiQrUrl,
            reminderTone = tone,
            entries = personEntries,
            onDismiss = { showShareDialogForPerson = null },
            onNavigateToSettings = onNavigateToSettings
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PersonLedgerScreen(
    person: Person,
    viewModel: FinanceViewModel,
    onBack: () -> Unit,
    onShare: () -> Unit
) {
    val context = LocalContext.current
    val allKhata by viewModel.khataEntries.collectAsState()
    val personEntries = allKhata.filter { it.personId == person.id }

    var showRepaymentDialog by remember { mutableStateOf(false) }
    var entryToCancel by remember { mutableStateOf<KhataEntry?>(null) }

    val givenTotal = personEntries.filter { it.isGiven && it.status != "cancelled" }.sumOf { it.amount }
    val tookTotal = personEntries.filter { it.isTook && it.status != "cancelled" }.sumOf { it.amount }
    val repaidTotal = personEntries.filter { it.isRepayment && it.status != "cancelled" }.sumOf { it.amount }

    val isBorrowing = tookTotal > givenTotal
    val originalTotal = if (isBorrowing) tookTotal else givenTotal
    val remainingBalance = (originalTotal - repaidTotal).coerceAtLeast(0.0)
    val netBalanceDisplay = if (isBorrowing) -remainingBalance else remainingBalance

    // Repayment form states (empty by default)
    var repaymentAmount by remember { mutableStateOf("") }
    var repaymentNotes by remember { mutableStateOf("") }
    val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
    var repaymentDate by remember { mutableStateOf(dateFormat.format(Date())) }

    val shareStatus = when {
        remainingBalance <= 0.0 -> "Settled ✅"
        personEntries.any { it.status == "shared" } -> "Shared / Requested 📤"
        repaidTotal > 0.0 -> "Partially Received ⏳"
        else -> "Pending ⏳"
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(person.name) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = onShare) {
                        Icon(Icons.Default.Share, contentDescription = "Share Summary & QR")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Net balance summary card & Status badge
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Net Balance with ${person.name}", style = MaterialTheme.typography.bodyMedium)
                        Badge(containerColor = MaterialTheme.colorScheme.secondary) {
                            Text(shareStatus, modifier = Modifier.padding(4.dp))
                        }
                    }
                    Text(
                        text = if (netBalanceDisplay >= 0) "₹$remainingBalance (They owe you)" else "₹$remainingBalance (You owe them)",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (netBalanceDisplay >= 0) Color(0xFF2E7D32) else Color(0xFFC62828)
                    )
                    Text("Original: ₹$originalTotal | Paid/Received: ₹$repaidTotal | Remaining: ₹$remainingBalance", style = MaterialTheme.typography.bodySmall)
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = {
                        repaymentAmount = "" // Empty by default
                        showRepaymentDialog = true
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Record Repayment")
                }
                OutlinedButton(
                    onClick = {
                        val diff = originalTotal - repaidTotal
                        if (diff > 0) {
                            val settleEntry = KhataEntry(
                                personId = person.id,
                                type = "repayment",
                                categoryType = "repayment",
                                amount = diff,
                                issueDate = dateFormat.format(Date()),
                                purpose = "Full settlement",
                                isSettled = true
                            )
                            viewModel.addKhataEntry(settleEntry) {
                                Toast.makeText(context, "Marked fully settled!", Toast.LENGTH_SHORT).show()
                            }
                        }
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Settle All")
                }
            }

            Text("Chronological History & Requests", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(personEntries) { entry ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = when (entry.status) {
                                "settled" -> MaterialTheme.colorScheme.surfaceVariant
                                "cancelled" -> MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.3f)
                                else -> MaterialTheme.colorScheme.surface
                            }
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = when {
                                        entry.isGiven -> "You Lent (Given)"
                                        entry.isTook -> "You Borrowed (Took)"
                                        else -> "Repayment Received 💵"
                                    },
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text("Purpose: ${entry.purpose}", style = MaterialTheme.typography.bodyMedium)
                                Text("Date: ${entry.issueDate} • Status: ${if (remainingBalance <= 0) "SETTLED" else entry.status.uppercase()}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.outline)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "${if (entry.type == "repayment") "+" else ""}₹${entry.amount.toInt()}",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (entry.type == "repayment") Color(0xFF2E7D32) else MaterialTheme.colorScheme.primary
                                )
                                if (entry.status == "pending" || entry.status == "shared") {
                                    TextButton(onClick = { entryToCancel = entry }) {
                                        Text("Cancel", color = MaterialTheme.colorScheme.error)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Interactive Repayment Dialog with Empty Default Amount & Quick Chips
    if (showRepaymentDialog) {
        AlertDialog(
            onDismissRequest = { showRepaymentDialog = false },
            title = { Text("Record Repayment / Settlement") },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("Remaining Balance: ₹$remainingBalance", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)

                    // Quick percentage chips
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = false,
                            onClick = { repaymentAmount = (remainingBalance * 0.25).toInt().toString() },
                            label = { Text("25%") }
                        )
                        FilterChip(
                            selected = false,
                            onClick = { repaymentAmount = (remainingBalance * 0.50).toInt().toString() },
                            label = { Text("50%") }
                        )
                        FilterChip(
                            selected = false,
                            onClick = { repaymentAmount = remainingBalance.toString() },
                            label = { Text("Full Remaining") }
                        )
                    }

                    OutlinedTextField(
                        value = repaymentAmount,
                        onValueChange = { repaymentAmount = it },
                        label = { Text("Amount Received / Paid (₹)") },
                        placeholder = { Text("Enter amount in ₹") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = repaymentDate,
                        onValueChange = { repaymentDate = it },
                        label = { Text("Date (DD/MM/YYYY)") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = repaymentNotes,
                        onValueChange = { repaymentNotes = it },
                        label = { Text("Notes (e.g. UPI / Cash settlement)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val amt = repaymentAmount.toDoubleOrNull() ?: 0.0
                        if (amt > 0.0) {
                            val repaymentEntry = KhataEntry(
                                personId = person.id,
                                type = "repayment",
                                categoryType = "repayment",
                                amount = amt,
                                issueDate = repaymentDate,
                                purpose = repaymentNotes.ifBlank { "Partial/Full Repayment" },
                                isSettled = true
                            )
                            viewModel.addKhataEntry(repaymentEntry) {
                                showRepaymentDialog = false
                                repaymentAmount = ""
                                repaymentNotes = ""
                                Toast.makeText(context, "Repayment of ₹$amt recorded!", Toast.LENGTH_SHORT).show()
                            }
                        } else {
                            Toast.makeText(context, "Please enter a valid amount > 0", Toast.LENGTH_SHORT).show()
                        }
                    }
                ) {
                    Text("Save Repayment")
                }
            },
            dismissButton = {
                TextButton(onClick = { showRepaymentDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    if (entryToCancel != null) {
        AlertDialog(
            onDismissRequest = { entryToCancel = null },
            title = { Text("Cancel Request / Entry") },
            text = { Text("Are you sure you want to cancel this entry?") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.updateKhataStatus(entryToCancel!!.id, "cancelled")
                        entryToCancel = null
                    }
                ) {
                    Text("Confirm Cancel")
                }
            },
            dismissButton = {
                TextButton(onClick = { entryToCancel = null }) {
                    Text("Back")
                }
            }
        )
    }
}
