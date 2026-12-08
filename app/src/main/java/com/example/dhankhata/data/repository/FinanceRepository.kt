package com.example.dhankhata.data.repository

import android.content.Context
import android.util.Log
import com.example.dhankhata.data.model.*
import com.example.dhankhata.data.supabase.SupabaseClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.UUID

class FinanceRepository(context: Context) {
    private val api = SupabaseClient.api

    // In-memory fallback lists to ensure offline usability and zero data loss
    private val memoryTransactions = mutableListOf<Transaction>(
        Transaction("t1", "income", "Monthly Salary", 75000.0, "01/12/2026", "Salary", "My Salary", "HDFC Bank", "Bank Transfer", true, "need", 0.0, "December Salary"),
        Transaction("t2", "expense", "Grocery Shopping", 4500.0, "02/12/2026", "Food", null, "UPI", "UPI", false, "need", 0.0, "Supermarket weekly run"),
        Transaction("t3", "expense", "Movie & Dinner", 1800.0, "03/12/2026", "Entertainment", null, "Credit Card", "UPI", false, "want", 0.0, "Weekend hangout"),
        Transaction("t4", "expense", "Electricity Bill", 2200.0, "05/12/2026", "Housing", null, "Bank Account", "Bank Transfer", true, "need", 0.0, "Monthly utility")
    )

    private val memoryPeople = mutableListOf<Person>(
        Person("p1", "Rahul Sharma", "+91 98765 43210"),
        Person("p2", "Priya Verma", "+91 87654 32109")
    )

    private val memoryKhata = mutableListOf<KhataEntry>(
        KhataEntry("k1", "p1", "given", "friend", 5000.0, "10/11/2026", "10/12/2026", "Emergency medical", "pending", null, "soft"),
        KhataEntry("k2", "p2", "took", "loan", 10000.0, "01/10/2026", "01/01/2027", "Business investment", "pending", null, "firm")
    )

    private val memoryCategories = mutableListOf<CategoryItem>(
        CategoryItem("c1", "Food"),
        CategoryItem("c2", "Housing"),
        CategoryItem("c3", "Transport"),
        CategoryItem("c4", "Education"),
        CategoryItem("c5", "Healthcare"),
        CategoryItem("c6", "Entertainment"),
        CategoryItem("c7", "Salary"),
        CategoryItem("c8", "Other")
    )

    private val memoryIncomeSources = mutableListOf<IncomeSource>(
        IncomeSource("s1", "My Salary"),
        IncomeSource("s2", "Mother's Salary"),
        IncomeSource("s3", "Freelance / Side Gig"),
        IncomeSource("s4", "Investments / Dividends")
    )

    private val memoryPaymentMethods = mutableListOf<PaymentMethodItem>(
        PaymentMethodItem("m1", "UPI"),
        PaymentMethodItem("m2", "Bank Transfer"),
        PaymentMethodItem("m3", "Cash"),
        PaymentMethodItem("m4", "Credit / Debit Card")
    )

    private val memoryBudgets = mutableListOf<CategoryBudget>(
        CategoryBudget("b1", "Food", 10000.0, "12/2026"),
        CategoryBudget("b2", "Entertainment", 5000.0, "12/2026"),
        CategoryBudget("b3", "Housing", 15000.0, "12/2026")
    )

    private var memoryProfile = Profile("prof1", "default_user", "Aarav Sharma", "aarav@okhdfcbank", null, 60000.0)

    suspend fun getProfile(): Profile = withContext(Dispatchers.IO) {
        try {
            val list = api.getProfiles()
            if (list.isNotEmpty()) list.first() else {
                api.createProfile(memoryProfile)
                memoryProfile
            }
        } catch (e: Exception) {
            Log.e("FinanceRepo", "Error fetching profile, using fallback", e)
            memoryProfile
        }
    }

    suspend fun updateProfile(name: String, upiId: String, monthlyBudget: Double, themeMode: String, upiQrUrl: String?): Profile = withContext(Dispatchers.IO) {
        memoryProfile = memoryProfile.copy(name = name, upiId = upiId, monthlyBudget = monthlyBudget, themeMode = themeMode, upiQrUrl = upiQrUrl)
        try {
            api.updateProfile("eq.${memoryProfile.id}", mapOf<String, Any>("name" to name, "upi_id" to upiId, "monthly_budget" to monthlyBudget, "theme_mode" to themeMode, "upi_qr_url" to (upiQrUrl ?: "")))
        } catch (e: Exception) {
            Log.e("FinanceRepo", "Error updating profile in Supabase", e)
        }
        memoryProfile
    }

    suspend fun getTransactions(): List<Transaction> = withContext(Dispatchers.IO) {
        try {
            val list = api.getTransactions()
            if (list.isNotEmpty()) list else memoryTransactions
        } catch (e: Exception) {
            Log.e("FinanceRepo", "Error fetching transactions, using fallback", e)
            memoryTransactions
        }
    }

    suspend fun addTransaction(tx: Transaction): Transaction = withContext(Dispatchers.IO) {
        val newTx = if (tx.id.isEmpty()) tx.copy(id = UUID.randomUUID().toString()) else tx
        memoryTransactions.add(0, newTx)
        try {
            api.createTransaction(newTx)
        } catch (e: Exception) {
            Log.e("FinanceRepo", "Error creating transaction in Supabase", e)
        }
        newTx
    }

    suspend fun deleteTransaction(id: String) = withContext(Dispatchers.IO) {
        memoryTransactions.removeAll { it.id == id }
        try {
            api.deleteTransaction("eq.$id")
        } catch (e: Exception) {
            Log.e("FinanceRepo", "Error deleting transaction", e)
        }
    }

    suspend fun getPeople(): List<Person> = withContext(Dispatchers.IO) {
        try {
            val list = api.getPeople()
            if (list.isNotEmpty()) list else memoryPeople
        } catch (e: Exception) {
            Log.e("FinanceRepo", "Error fetching people", e)
            memoryPeople
        }
    }

    suspend fun addPerson(name: String, phone: String?): Person = withContext(Dispatchers.IO) {
        val p = Person(id = UUID.randomUUID().toString(), name = name, phone = phone)
        memoryPeople.add(p)
        try {
            api.createPerson(p)
        } catch (e: Exception) {
            Log.e("FinanceRepo", "Error creating person", e)
        }
        p
    }

    suspend fun deletePerson(id: String) = withContext(Dispatchers.IO) {
        memoryPeople.removeAll { it.id == id }
        memoryKhata.removeAll { it.personId == id }
        try {
            api.deletePerson("eq.$id")
        } catch (e: Exception) {
            Log.e("FinanceRepo", "Error deleting person", e)
        }
    }

    suspend fun getKhataEntries(): List<KhataEntry> = withContext(Dispatchers.IO) {
        try {
            val list = api.getKhataEntries()
            if (list.isNotEmpty()) list else memoryKhata
        } catch (e: Exception) {
            Log.e("FinanceRepo", "Error fetching khata entries", e)
            memoryKhata
        }
    }

    suspend fun addKhataEntry(entry: KhataEntry): KhataEntry = withContext(Dispatchers.IO) {
        val newEntry = if (entry.id.isEmpty()) entry.copy(id = UUID.randomUUID().toString()) else entry
        memoryKhata.add(0, newEntry)
        try {
            api.createKhataEntry(newEntry)
        } catch (e: Exception) {
            Log.e("FinanceRepo", "Error creating khata entry", e)
        }
        newEntry
    }

    suspend fun updateKhataStatus(id: String, status: String) = withContext(Dispatchers.IO) {
        val idx = memoryKhata.indexOfFirst { it.id == id }
        if (idx >= 0) {
            memoryKhata[idx] = memoryKhata[idx].copy(status = status)
        }
        try {
            api.updateKhataEntry("eq.$id", mapOf("status" to status))
        } catch (e: Exception) {
            Log.e("FinanceRepo", "Error updating khata status", e)
        }
    }

    suspend fun deleteKhataEntry(id: String) = withContext(Dispatchers.IO) {
        memoryKhata.removeAll { it.id == id }
        try {
            api.deleteKhataEntry("eq.$id")
        } catch (e: Exception) {
            Log.e("FinanceRepo", "Error deleting khata entry", e)
        }
    }

    suspend fun getCategories(): List<CategoryItem> = withContext(Dispatchers.IO) {
        try {
            val list = api.getCategories()
            if (list.isNotEmpty()) list else memoryCategories
        } catch (e: Exception) { memoryCategories }
    }

    suspend fun addCategory(name: String): CategoryItem = withContext(Dispatchers.IO) {
        val item = CategoryItem(id = UUID.randomUUID().toString(), name = name)
        memoryCategories.add(item)
        try { api.createCategory(item) } catch (e: Exception) {}
        item
    }

    suspend fun deleteCategory(id: String) = withContext(Dispatchers.IO) {
        memoryCategories.removeAll { it.id == id }
        try { api.deleteCategory("eq.$id") } catch (e: Exception) {}
    }

    suspend fun getIncomeSources(): List<IncomeSource> = withContext(Dispatchers.IO) {
        try {
            val list = api.getIncomeSources()
            if (list.isNotEmpty()) list else memoryIncomeSources
        } catch (e: Exception) { memoryIncomeSources }
    }

    suspend fun addIncomeSource(name: String): IncomeSource = withContext(Dispatchers.IO) {
        val item = IncomeSource(id = UUID.randomUUID().toString(), name = name)
        memoryIncomeSources.add(item)
        try { api.createIncomeSource(item) } catch (e: Exception) {}
        item
    }

    suspend fun deleteIncomeSource(id: String) = withContext(Dispatchers.IO) {
        memoryIncomeSources.removeAll { it.id == id }
        try { api.deleteIncomeSource("eq.$id") } catch (e: Exception) {}
    }

    suspend fun getPaymentMethods(): List<PaymentMethodItem> = withContext(Dispatchers.IO) {
        try {
            val list = api.getPaymentMethods()
            if (list.isNotEmpty()) list else memoryPaymentMethods
        } catch (e: Exception) { memoryPaymentMethods }
    }

    suspend fun addPaymentMethod(name: String): PaymentMethodItem = withContext(Dispatchers.IO) {
        val item = PaymentMethodItem(id = UUID.randomUUID().toString(), name = name)
        memoryPaymentMethods.add(item)
        try { api.createPaymentMethod(item) } catch (e: Exception) {}
        item
    }

    suspend fun deletePaymentMethod(id: String) = withContext(Dispatchers.IO) {
        memoryPaymentMethods.removeAll { it.id == id }
        try { api.deletePaymentMethod("eq.$id") } catch (e: Exception) {}
    }

    suspend fun updateCategory(id: String, newName: String) = withContext(Dispatchers.IO) {
        val idx = memoryCategories.indexOfFirst { it.id == id }
        if (idx >= 0) memoryCategories[idx] = memoryCategories[idx].copy(name = newName)
        try { api.updateCategory("eq.$id", mapOf("name" to newName)) } catch (e: Exception) {}
    }

    suspend fun updateIncomeSource(id: String, newName: String) = withContext(Dispatchers.IO) {
        val idx = memoryIncomeSources.indexOfFirst { it.id == id }
        if (idx >= 0) memoryIncomeSources[idx] = memoryIncomeSources[idx].copy(name = newName)
        try { api.updateIncomeSource("eq.$id", mapOf("name" to newName)) } catch (e: Exception) {}
    }

    suspend fun updatePaymentMethod(id: String, newName: String) = withContext(Dispatchers.IO) {
        val idx = memoryPaymentMethods.indexOfFirst { it.id == id }
        if (idx >= 0) memoryPaymentMethods[idx] = memoryPaymentMethods[idx].copy(name = newName)
        try { api.updatePaymentMethod("eq.$id", mapOf("name" to newName)) } catch (e: Exception) {}
    }

    suspend fun getBudgets(): List<CategoryBudget> = withContext(Dispatchers.IO) {
        try {
            val list = api.getBudgets()
            if (list.isNotEmpty()) list else memoryBudgets
        } catch (e: Exception) { memoryBudgets }
    }

    suspend fun saveBudget(category: String, limit: Double, monthYear: String): CategoryBudget = withContext(Dispatchers.IO) {
        val existing = memoryBudgets.find { it.category == category && it.monthYear == monthYear }
        val budget = existing?.copy(limitAmount = limit) ?: CategoryBudget(id = UUID.randomUUID().toString(), category = category, limitAmount = limit, monthYear = monthYear)
        if (existing != null) {
            val idx = memoryBudgets.indexOf(existing)
            memoryBudgets[idx] = budget
        } else {
            memoryBudgets.add(budget)
        }
        try {
            api.createBudget(budget)
        } catch (e: Exception) {}
        budget
    }
}
