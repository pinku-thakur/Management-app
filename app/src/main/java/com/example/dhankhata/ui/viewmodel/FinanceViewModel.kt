package com.example.dhankhata.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.dhankhata.data.model.*
import com.example.dhankhata.data.repository.FinanceRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class FinanceViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = FinanceRepository(application)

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

    // Selected month filter e.g. "12/2026"
    private val _selectedMonthYear = MutableStateFlow("12/2026")
    val selectedMonthYear: StateFlow<String> = _selectedMonthYear.asStateFlow()

    init {
        loadAllData()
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
                // Keep fallback state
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
            repository.addTransaction(tx)
            _transactions.value = repository.getTransactions()
            onComplete()
        }
    }

    fun deleteTransaction(id: String) {
        viewModelScope.launch {
            repository.deleteTransaction(id)
            _transactions.value = repository.getTransactions()
        }
    }

    fun addPerson(name: String, phone: String?, onComplete: (Person) -> Unit = {}) {
        viewModelScope.launch {
            val p = repository.addPerson(name, phone)
            _people.value = repository.getPeople()
            onComplete(p)
        }
    }

    fun deletePerson(id: String) {
        viewModelScope.launch {
            repository.deletePerson(id)
            _people.value = repository.getPeople()
            _khataEntries.value = repository.getKhataEntries()
        }
    }

    fun addKhataEntry(entry: KhataEntry, onComplete: () -> Unit = {}) {
        viewModelScope.launch {
            repository.addKhataEntry(entry)
            _khataEntries.value = repository.getKhataEntries()
            onComplete()
        }
    }

    fun updateKhataStatus(id: String, status: String) {
        viewModelScope.launch {
            repository.updateKhataStatus(id, status)
            _khataEntries.value = repository.getKhataEntries()
        }
    }

    fun deleteKhataEntry(id: String) {
        viewModelScope.launch {
            repository.deleteKhataEntry(id)
            _khataEntries.value = repository.getKhataEntries()
        }
    }

    fun addCategory(name: String) {
        viewModelScope.launch {
            repository.addCategory(name)
            _categories.value = repository.getCategories()
        }
    }

    fun deleteCategory(id: String) {
        viewModelScope.launch {
            repository.deleteCategory(id)
            _categories.value = repository.getCategories()
        }
    }

    fun addIncomeSource(name: String) {
        viewModelScope.launch {
            repository.addIncomeSource(name)
            _incomeSources.value = repository.getIncomeSources()
        }
    }

    fun deleteIncomeSource(id: String) {
        viewModelScope.launch {
            repository.deleteIncomeSource(id)
            _incomeSources.value = repository.getIncomeSources()
        }
    }

    fun addPaymentMethod(name: String) {
        viewModelScope.launch {
            repository.addPaymentMethod(name)
            _paymentMethods.value = repository.getPaymentMethods()
        }
    }

    fun deletePaymentMethod(id: String) {
        viewModelScope.launch {
            repository.deletePaymentMethod(id)
            _paymentMethods.value = repository.getPaymentMethods()
        }
    }

    fun updateCategory(id: String, name: String) {
        viewModelScope.launch {
            repository.updateCategory(id, name)
            _categories.value = repository.getCategories()
        }
    }

    fun updateIncomeSource(id: String, name: String) {
        viewModelScope.launch {
            repository.updateIncomeSource(id, name)
            _incomeSources.value = repository.getIncomeSources()
        }
    }

    fun updatePaymentMethod(id: String, name: String) {
        viewModelScope.launch {
            repository.updatePaymentMethod(id, name)
            _paymentMethods.value = repository.getPaymentMethods()
        }
    }

    fun saveBudget(category: String, limit: Double, monthYear: String) {
        viewModelScope.launch {
            repository.saveBudget(category, limit, monthYear)
            _budgets.value = repository.getBudgets()
        }
    }

    fun updateProfile(name: String, upiId: String, monthlyBudget: Double, themeMode: String, upiQrUrl: String?) {
        viewModelScope.launch {
            val prof = repository.updateProfile(name, upiId, monthlyBudget, themeMode, upiQrUrl)
            _profile.value = prof
        }
    }

    // Helper to filter transactions by selected month (matches DD/MM/YYYY where MM/YYYY matches selectedMonthYear)
    fun getTransactionsForSelectedMonth(): List<Transaction> {
        val sel = _selectedMonthYear.value // e.g. "12/2026"
        return _transactions.value.filter { tx ->
            // tx.date format is DD/MM/YYYY or similar, e.g. "02/12/2026" -> parts[1]/parts[2] is MM/YYYY
            val parts = tx.date.split("/")
            if (parts.size == 3) {
                "${parts[1]}/${parts[2]}" == sel
            } else {
                true // fallback include if date format differs
            }
        }
    }
}
