package com.example.dhankhata

import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.dhankhata.ui.components.AddKhataDialog
import com.example.dhankhata.ui.components.AddTransactionDialog
import com.example.dhankhata.ui.components.AppBrandIcon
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

@Composable
fun BrandedSplashScreen() {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AppBrandIcon(size = 96.dp, shapeRadius = 24.dp)
            Spacer(modifier = Modifier.height(20.dp))
            Text(
                text = "DhanKhata",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Personal Finance & Khata Ledger",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.outline
            )
            Spacer(modifier = Modifier.height(36.dp))
            CircularProgressIndicator(
                modifier = Modifier.size(36.dp),
                color = MaterialTheme.colorScheme.primary,
                strokeWidth = 3.dp
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAppHost(viewModel: FinanceViewModel) {
    val context = LocalContext.current
    val isCheckingSession by viewModel.isCheckingSession.collectAsState()
    val isLoggedIn by viewModel.isLoggedIn.collectAsState()
    val isVerificationPending by viewModel.isEmailVerificationPending.collectAsState()
    val authError by viewModel.authError.collectAsState()
    val authSuccess by viewModel.authSuccessMessage.collectAsState()
    val uiError by viewModel.uiError.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val isSaving by viewModel.isSaving.collectAsState()

    LaunchedEffect(uiError) {
        if (!uiError.isNullOrBlank()) {
            Toast.makeText(context, uiError, Toast.LENGTH_LONG).show()
            viewModel.clearUiError()
        }
    }

    var selectedTab by remember { mutableIntStateOf(0) }
    var showQuickAddMenu by remember { mutableStateOf(false) }
    var showAddTransactionDialog by remember { mutableStateOf<String?>(null) }
    var showAddKhataDialog by remember { mutableStateOf(false) }

    val categories by viewModel.categories.collectAsState()
    val incomeSources by viewModel.incomeSources.collectAsState()
    val paymentMethods by viewModel.paymentMethods.collectAsState()
    val people by viewModel.people.collectAsState()

    if (isCheckingSession) {
        BrandedSplashScreen()
    } else if (!isLoggedIn) {
        AuthScreen(
            viewModel = viewModel,
            isVerificationPending = isVerificationPending,
            authError = authError,
            authSuccess = authSuccess,
            isLoading = isLoading
        )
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
                if (selectedTab != 4) {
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
                        onLogout = { viewModel.signOut() }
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
                isSaving = isSaving,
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
                isSaving = isSaving,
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

@Composable
fun AuthScreen(
    viewModel: FinanceViewModel,
    isVerificationPending: Boolean,
    authError: String?,
    authSuccess: String?,
    isLoading: Boolean
) {
    val context = LocalContext.current
    var isSignUp by remember { mutableStateOf(false) }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var confirmPasswordVisible by remember { mutableStateOf(false) }

    var fullName by remember { mutableStateOf("") }
    var mobile by remember { mutableStateOf("") }
    var upiId by remember { mutableStateOf("") }
    var upiQrUrl by remember { mutableStateOf<String?>(null) }
    var localValidationError by remember { mutableStateOf<String?>(null) }

    var showForgotPasswordDialog by remember { mutableStateOf(false) }
    var forgotEmail by remember { mutableStateOf("") }

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            upiQrUrl = uri.toString()
            Toast.makeText(context, "UPI QR Code attached ✅", Toast.LENGTH_SHORT).show()
        }
    }

    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AppBrandIcon(size = 88.dp, shapeRadius = 20.dp)
            Spacer(modifier = Modifier.height(16.dp))
            Text("DhanKhata", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
            Text("Personal Finance & Khata Ledger", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.outline)

            Spacer(modifier = Modifier.height(24.dp))

            if (isVerificationPending) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("Verify Your Email 📧", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(
                            text = authSuccess ?: "We have sent a verification link to your email. Please check your inbox or spam folder before signing in.",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Button(onClick = { viewModel.signOut() }) {
                            Text("Back to Sign In")
                        }
                    }
                }
            } else {
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    SegmentedButton(
                        selected = !isSignUp,
                        onClick = { isSignUp = false; localValidationError = null },
                        shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2)
                    ) {
                        Text("Sign In")
                    }
                    SegmentedButton(
                        selected = isSignUp,
                        onClick = { isSignUp = true; localValidationError = null },
                        shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2)
                    ) {
                        Text("Create Account")
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                if (isSignUp) {
                    OutlinedTextField(
                        value = fullName,
                        onValueChange = { fullName = it; localValidationError = null },
                        label = { Text("Full Name *") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 56.dp),
                        singleLine = true
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = mobile,
                        onValueChange = { mobile = it },
                        label = { Text("Mobile Number (Optional)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 56.dp),
                        singleLine = true
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = upiId,
                        onValueChange = { upiId = it },
                        label = { Text("Default UPI ID (e.g. name@paytm)") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 56.dp),
                        singleLine = true
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(if (upiQrUrl != null) "UPI QR Attached ✅" else "Attach UPI QR Code Image", style = MaterialTheme.typography.bodyMedium)
                        TextButton(onClick = { imagePickerLauncher.launch("image/*") }) {
                            Text(if (upiQrUrl != null) "Change QR" else "Choose Image")
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                }

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it; localValidationError = null },
                    label = { Text("Email Address *") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it; localValidationError = null },
                    label = { Text(if (isSignUp) "Password (min 6 chars) *" else "Password *") },
                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        IconButton(onClick = { passwordVisible = !passwordVisible }) {
                            Icon(
                                imageVector = if (passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                contentDescription = if (passwordVisible) "Hide Password" else "Show Password"
                            )
                        }
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp),
                    singleLine = true
                )

                if (isSignUp) {
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = confirmPassword,
                        onValueChange = { confirmPassword = it; localValidationError = null },
                        label = { Text("Confirm Password *") },
                        visualTransformation = if (confirmPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        trailingIcon = {
                            IconButton(onClick = { confirmPasswordVisible = !confirmPasswordVisible }) {
                                Icon(
                                    imageVector = if (confirmPasswordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    contentDescription = if (confirmPasswordVisible) "Hide Password" else "Show Password"
                                )
                            }
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 56.dp),
                        singleLine = true
                    )
                }

                if (!isSignUp) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        TextButton(onClick = { showForgotPasswordDialog = true }) {
                            Text("Forgot Password?")
                        }
                    }
                }

                if (!localValidationError.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = localValidationError!!,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }

                if (!authError.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = authError,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }

                if (!authSuccess.isNullOrBlank() && !isVerificationPending) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(authSuccess, color = Color(0xFF2E7D32), style = MaterialTheme.typography.bodySmall)
                }

                Spacer(modifier = Modifier.height(20.dp))

                Button(
                    onClick = {
                        val cleanEmail = email.trim()
                        if (cleanEmail.isBlank()) {
                            localValidationError = "Please enter your email address."
                            return@Button
                        }
                        if (password.isBlank()) {
                            localValidationError = "Please enter your password."
                            return@Button
                        }
                        if (isSignUp) {
                            if (fullName.trim().isBlank()) {
                                localValidationError = "Full Name is required."
                                return@Button
                            }
                            if (password.length < 6) {
                                localValidationError = "Password must be at least 6 characters long."
                                return@Button
                            }
                            if (password != confirmPassword) {
                                localValidationError = "Passwords do not match. Please verify."
                                return@Button
                            }
                            localValidationError = null
                            viewModel.signUp(cleanEmail, password, fullName.trim(), mobile.trim(), upiId.trim(), upiQrUrl) {}
                        } else {
                            localValidationError = null
                            viewModel.signIn(cleanEmail, password) {}
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(12.dp),
                    enabled = !isLoading
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(modifier = Modifier.size(24.dp), color = MaterialTheme.colorScheme.onPrimary)
                    } else {
                        Text(if (isSignUp) "Create Account" else "Sign In", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    if (showForgotPasswordDialog) {
        AlertDialog(
            onDismissRequest = { showForgotPasswordDialog = false },
            title = { Text("Reset Password") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Enter your registered email address to receive password reset instructions.")
                    OutlinedTextField(
                        value = forgotEmail,
                        onValueChange = { forgotEmail = it },
                        label = { Text("Email Address") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (forgotEmail.isNotBlank()) {
                            viewModel.resetPassword(forgotEmail.trim())
                            showForgotPasswordDialog = false
                            Toast.makeText(context, "Password reset instructions sent.", Toast.LENGTH_SHORT).show()
                        }
                    }
                ) {
                    Text("Send Reset Link")
                }
            },
            dismissButton = {
                TextButton(onClick = { showForgotPasswordDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}
