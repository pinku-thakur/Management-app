package com.example.dhankhata.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.dhankhata.data.model.*
import com.example.dhankhata.data.repository.FinanceRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class FinanceViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = FinanceRepository(application)

    private val _isCheckingSession = MutableStateFlow(true)
    val isCheckingSession: StateFlow<Boolean> = _isCheckingSession.asStateFlow()

    private val _isLoggedIn = MutableStateFlow(repository.hasActiveSession())
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn.asStateFlow()

    private val _isEmailVerificationPending = MutableStateFlow(false)
    val isEmailVerificationPending: StateFlow<Boolean> = _isEmailVerificationPending.asStateFlow()

    private val _authError = MutableStateFlow<String?>(null)
    val authError: StateFlow<String?> = _authError.asStateFlow()

    private val _authSuccessMessage = MutableStateFlow<String?>(null)
    val authSuccessMessage: StateFlow<String?> = _authSuccessMessage.asStateFlow()

    private val _profile = MutableStateFlow(Profile())
    val profile: StateFlow<Profile> = _profile.asStateFlow()

    private val _transactions = MutableStateFlow<List<Transaction>>(emptyList())
    val transactions: StateFlow<List<Transaction>> = _transactions.asStateFlow()

    private val _people = MutableStateFlow<List<Person>>(emptyList())
    val people: StateFlow<List<Person>> = _people.asStateFlow()

    private val _khataEntries = MutableStateFlow<List<KhataEntry>>(emptyList())
    val khataEntries: StateFlow<List<KhataEntry>> = _khataEntries.asStateFlow()

    private val _categories = MutableStateFlow<List<CategoryItem>>(emptyList())
    val categories: StateFlow<List<CategoryItem>> = _categories.asStateFlow()

    private val _incomeSources = MutableStateFlow<List<IncomeSource>>(emptyList())
    val incomeSources: StateFlow<List<IncomeSource>> = _incomeSources.asStateFlow()

    private val _paymentMethods = MutableStateFlow<List<PaymentMethodItem>>(emptyList())
    val paymentMethods: StateFlow<List<PaymentMethodItem>> = _paymentMethods.asStateFlow()

    private val _budgets = MutableStateFlow<List<CategoryBudget>>(emptyList())
    val budgets: StateFlow<List<CategoryBudget>> = _budgets.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _isSaving = MutableStateFlow(false)
    val isSaving: StateFlow<Boolean> = _isSaving.asStateFlow()

    private val _uiError = MutableStateFlow<String?>(null)
    val uiError: StateFlow<String?> = _uiError.asStateFlow()

    private val _selectedMonthYear = MutableStateFlow("12/2026")
    val selectedMonthYear: StateFlow<String> = _selectedMonthYear.asStateFlow()

    init {
        // Amazon-style persistent launch: restore session without flashing login
        if (repository.hasActiveSession()) {
            _isLoggedIn.value = true
            viewModelScope.launch {
                try {
                    loadAllData()
                } finally {
                    _isCheckingSession.value = false
                }
            }
        } else {
            _isCheckingSession.value = false
        }
    }

    fun clearUiError() {
        _uiError.value = null
    }

    fun signUp(
        email: String,
        pass: String,
        fullName: String,
        phone: String,
        upiId: String,
        upiQrUrl: String?,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            _isLoading.value = true
            _authError.value = null
            _authSuccessMessage.value = null
            val result = repository.signUp(email, pass, fullName, phone, upiId, upiQrUrl)
            _isLoading.value = false
            if (result.isSuccess) {
                val res = result.getOrNull()
                if (res?.accessToken != null && res.user != null) {
                    _isLoggedIn.value = true
                    loadAllData()
                    onSuccess()
                } else {
                    _isEmailVerificationPending.value = true
                    _authSuccessMessage.value = "Verification link sent! Please check your email inbox before signing in."
                }
            } else {
                _authError.value = result.exceptionOrNull()?.localizedMessage ?: "Sign up failed"
            }
        }
    }

    fun signIn(email: String, pass: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true
            _authError.value = null
            _authSuccessMessage.value = null
            val result = repository.signIn(email, pass)
            _isLoading.value = false
            if (result.isSuccess) {
                _isLoggedIn.value = true
                loadAllData()
                onSuccess()
            } else {
                _authError.value = result.exceptionOrNull()?.localizedMessage ?: "Sign in failed"
            }
        }
    }

    fun resetPassword(email: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _authError.value = null
            _authSuccessMessage.value = null
            val result = repository.resetPassword(email)
            _isLoading.value = false
            if (result.isSuccess) {
                _authSuccessMessage.value = "Password reset instructions sent to $email."
            } else {
                _authError.value = result.exceptionOrNull()?.localizedMessage ?: "Failed to send reset email."
            }
        }
    }

    fun signOut() {
        repository.signOut()
        _isLoggedIn.value = false
        _isEmailVerificationPending.value = false
        _profile.value = Profile()
        _transactions.value = emptyList()
        _people.value = emptyList()
        _khataEntries.value = emptyList()
        _categories.value = emptyList()
        _incomeSources.value = emptyList()
        _paymentMethods.value = emptyList()
        _budgets.value = emptyList()
    }

    fun loadAllData() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                _profile.value = repository.getProfile()
                _transactions.value = repository.getTransactions()
                _people.value = repository.getPeople()
                _khataEntries.value = repository.getKhataEntries()
                _categories.value = repository.getCategories()
                _incomeSources.value = repository.getIncomeSources()
                _paymentMethods.value = repository.getPaymentMethods()
                _budgets.value = repository.getBudgets()
            } catch (e: Exception) {
                _uiError.value = "Could not sync data: ${e.localizedMessage}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun setSelectedMonthYear(monthYear: String) {
        _selectedMonthYear.value = monthYear
    }

    fun addTransaction(tx: Transaction, onComplete: () -> Unit = {}) {
        viewModelScope.launch {
            _isSaving.value = true
            try {
                repository.addTransaction(tx)
                _transactions.value = repository.getTransactions()
                onComplete()
            } catch (e: Exception) {
                _uiError.value = e.localizedMessage ?: "Failed to save transaction"
            } finally {
                _isSaving.value = false
            }
        }
    }

    fun deleteTransaction(id: String) {
        viewModelScope.launch {
            _isSaving.value = true
            try {
                repository.deleteTransaction(id)
                _transactions.value = repository.getTransactions()
            } catch (e: Exception) {
                _uiError.value = e.localizedMessage ?: "Failed to delete transaction"
            } finally {
                _isSaving.value = false
            }
        }
    }

    fun addPerson(name: String, phone: String?, notes: String? = null, onComplete: (Person) -> Unit = {}) {
        viewModelScope.launch {
            _isSaving.value = true
            try {
                val p = repository.addPerson(name, phone)
                _people.value = repository.getPeople()
                onComplete(p)
            } catch (e: Exception) {
                _uiError.value = e.localizedMessage ?: "Failed to save person"
            } finally {
                _isSaving.value = false
            }
        }
    }

    fun updatePerson(id: String, name: String, phone: String?, notes: String? = null, onComplete: () -> Unit = {}) {
        viewModelScope.launch {
            _isSaving.value = true
            try {
                repository.updatePerson(id, name, phone, notes)
                _people.value = repository.getPeople()
                onComplete()
            } catch (e: Exception) {
                _uiError.value = e.localizedMessage ?: "Failed to update person"
            } finally {
                _isSaving.value = false
            }
        }
    }

    fun deletePerson(id: String) {
        viewModelScope.launch {
            _isSaving.value = true
            try {
                repository.deletePerson(id)
                _people.value = repository.getPeople()
                _khataEntries.value = repository.getKhataEntries()
            } catch (e: Exception) {
                _uiError.value = e.localizedMessage ?: "Failed to delete person"
            } finally {
                _isSaving.value = false
            }
        }
    }

    fun addKhataEntry(entry: KhataEntry, onComplete: () -> Unit = {}) {
        viewModelScope.launch {
            _isSaving.value = true
            try {
                repository.addKhataEntry(entry)
                _khataEntries.value = repository.getKhataEntries()
                onComplete()
            } catch (e: Exception) {
                _uiError.value = e.localizedMessage ?: "Failed to save khata entry"
            } finally {
                _isSaving.value = false
            }
        }
    }

    fun updateKhataStatus(id: String, status: String) {
        viewModelScope.launch {
            _isSaving.value = true
            try {
                repository.updateKhataStatus(id, status)
                _khataEntries.value = repository.getKhataEntries()
            } catch (e: Exception) {
                _uiError.value = e.localizedMessage ?: "Failed to update khata entry"
            } finally {
                _isSaving.value = false
            }
        }
    }

    fun deleteKhataEntry(id: String) {
        viewModelScope.launch {
            _isSaving.value = true
            try {
                repository.deleteKhataEntry(id)
                _khataEntries.value = repository.getKhataEntries()
            } catch (e: Exception) {
                _uiError.value = e.localizedMessage ?: "Failed to delete khata entry"
            } finally {
                _isSaving.value = false
            }
        }
    }

    fun addCategory(name: String) {
        viewModelScope.launch {
            _isSaving.value = true
            try {
                repository.addCategory(name)
                _categories.value = repository.getCategories()
            } catch (e: Exception) {
                _uiError.value = e.localizedMessage ?: "Failed to add category"
            } finally {
                _isSaving.value = false
            }
        }
    }

    fun updateCategory(id: String, name: String) {
        viewModelScope.launch {
            _isSaving.value = true
            try {
                repository.updateCategory(id, name)
                _categories.value = repository.getCategories()
            } catch (e: Exception) {
                _uiError.value = e.localizedMessage ?: "Failed to update category"
            } finally {
                _isSaving.value = false
            }
        }
    }

    fun deleteCategory(id: String) {
        viewModelScope.launch {
            _isSaving.value = true
            try {
                repository.deleteCategory(id)
                _categories.value = repository.getCategories()
            } catch (e: Exception) {
                _uiError.value = e.localizedMessage ?: "Failed to delete category"
            } finally {
                _isSaving.value = false
            }
        }
    }

    fun addIncomeSource(name: String) {
        viewModelScope.launch {
            _isSaving.value = true
            try {
                repository.addIncomeSource(name)
                _incomeSources.value = repository.getIncomeSources()
            } catch (e: Exception) {
                _uiError.value = e.localizedMessage ?: "Failed to add income source"
            } finally {
                _isSaving.value = false
            }
        }
    }

    fun updateIncomeSource(id: String, name: String) {
        viewModelScope.launch {
            _isSaving.value = true
            try {
                repository.updateIncomeSource(id, name)
                _incomeSources.value = repository.getIncomeSources()
            } catch (e: Exception) {
                _uiError.value = e.localizedMessage ?: "Failed to update income source"
            } finally {
                _isSaving.value = false
            }
        }
    }

    fun deleteIncomeSource(id: String) {
        viewModelScope.launch {
            _isSaving.value = true
            try {
                repository.deleteIncomeSource(id)
                _incomeSources.value = repository.getIncomeSources()
            } catch (e: Exception) {
                _uiError.value = e.localizedMessage ?: "Failed to delete income source"
            } finally {
                _isSaving.value = false
            }
        }
    }

    fun addPaymentMethod(name: String) {
        viewModelScope.launch {
            _isSaving.value = true
            try {
                repository.addPaymentMethod(name)
                _paymentMethods.value = repository.getPaymentMethods()
            } catch (e: Exception) {
                _uiError.value = e.localizedMessage ?: "Failed to add payment method"
            } finally {
                _isSaving.value = false
            }
        }
    }

    fun updatePaymentMethod(id: String, name: String) {
        viewModelScope.launch {
            _isSaving.value = true
            try {
                repository.updatePaymentMethod(id, name)
                _paymentMethods.value = repository.getPaymentMethods()
            } catch (e: Exception) {
                _uiError.value = e.localizedMessage ?: "Failed to update payment method"
            } finally {
                _isSaving.value = false
            }
        }
    }

    fun deletePaymentMethod(id: String) {
        viewModelScope.launch {
            _isSaving.value = true
            try {
                repository.deletePaymentMethod(id)
                _paymentMethods.value = repository.getPaymentMethods()
            } catch (e: Exception) {
                _uiError.value = e.localizedMessage ?: "Failed to delete payment method"
            } finally {
                _isSaving.value = false
            }
        }
    }

    fun saveBudget(category: String, limit: Double) {
        viewModelScope.launch {
            _isSaving.value = true
            try {
                repository.saveBudget(category, limit)
                _budgets.value = repository.getBudgets()
            } catch (e: Exception) {
                _uiError.value = e.localizedMessage ?: "Failed to save budget"
            } finally {
                _isSaving.value = false
            }
        }
    }

    fun updateProfile(name: String, upiId: String, monthlyBudget: Double, themeMode: String, upiQrUrl: String?) {
        viewModelScope.launch {
            _isSaving.value = true
            try {
                val prof = repository.updateProfile(name, upiId, monthlyBudget, themeMode, upiQrUrl)
                _profile.value = prof
            } catch (e: Exception) {
                _uiError.value = e.localizedMessage ?: "Failed to update profile"
            } finally {
                _isSaving.value = false
            }
        }
    }

    fun getTransactionsForSelectedMonth(): List<Transaction> {
        val sel = _selectedMonthYear.value
        return _transactions.value.filter { tx ->
            // Handles both "DD/MM/YYYY" and "YYYY-MM-DD"
            val parts = if (tx.date.contains("/")) tx.date.split("/") else tx.date.split("-")
            if (tx.date.contains("/") && parts.size == 3) {
                "${parts[1]}/${parts[2]}" == sel
            } else if (tx.date.contains("-") && parts.size == 3) {
                "${parts[1]}/${parts[0]}" == sel
            } else {
                true
            }
        }
    }
}
