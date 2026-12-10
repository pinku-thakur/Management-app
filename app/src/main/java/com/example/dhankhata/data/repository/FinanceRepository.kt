package com.example.dhankhata.data.repository

import android.content.Context
import android.util.Log
import com.example.dhankhata.data.model.*
import com.example.dhankhata.data.supabase.AuthRequest
import com.example.dhankhata.data.supabase.AuthResponse
import com.example.dhankhata.data.supabase.RecoverRequest
import com.example.dhankhata.data.supabase.SupabaseClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import retrofit2.HttpException
import java.io.IOException
import java.util.UUID

class FinanceRepository(private val context: Context) {
    private val api = SupabaseClient.api
    private val prefs = context.getSharedPreferences("dhankhata_session", Context.MODE_PRIVATE)

    var currentUserId: String? = null
    var currentUserEmail: String? = null

    init {
        // Restore persistent session on launch (like Amazon)
        currentUserId = prefs.getString("user_id", null)
        currentUserEmail = prefs.getString("user_email", null)
        val token = prefs.getString("access_token", null)
        if (!token.isNullOrBlank()) {
            SupabaseClient.authToken = token
        }
    }

    fun hasActiveSession(): Boolean {
        return !currentUserId.isNullOrBlank() && !SupabaseClient.authToken.isNullOrBlank()
    }

    private fun saveSession(userId: String, email: String?, accessToken: String?) {
        currentUserId = userId
        currentUserEmail = email
        if (!accessToken.isNullOrBlank()) {
            SupabaseClient.authToken = accessToken
        }
        prefs.edit()
            .putString("user_id", userId)
            .putString("user_email", email)
            .putString("access_token", accessToken)
            .apply()
    }

    suspend fun signUp(
        email: String,
        pass: String,
        fullName: String,
        phone: String,
        upiId: String,
        upiQrUrl: String?
    ): Result<AuthResponse> = withContext(Dispatchers.IO) {
        try {
            val res = api.signUp(AuthRequest(email, pass))
            if (res.user != null) {
                if (!res.accessToken.isNullOrBlank()) {
                    saveSession(res.user.id, res.user.email, res.accessToken)
                }
                initializeNewUser(res.user.id, fullName, phone, upiId, upiQrUrl)
            }
            Result.success(res)
        } catch (e: Exception) {
            val userMsg = formatErrorMessage(e, "Sign up failed. Please check your credentials.")
            Result.failure(Exception(userMsg))
        }
    }

    suspend fun signIn(email: String, pass: String): Result<AuthResponse> = withContext(Dispatchers.IO) {
        try {
            val res = api.signIn(AuthRequest(email, pass))
            if (res.user != null && !res.accessToken.isNullOrBlank()) {
                saveSession(res.user.id, res.user.email, res.accessToken)
            }
            Result.success(res)
        } catch (e: Exception) {
            val userMsg = formatErrorMessage(e, "Invalid email or password. Please try again.")
            Result.failure(Exception(userMsg))
        }
    }

    suspend fun resetPassword(email: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            api.recoverPassword(RecoverRequest(email))
            Result.success(Unit)
        } catch (e: Exception) {
            val userMsg = formatErrorMessage(e, "Failed to send reset link. Please verify your email.")
            Result.failure(Exception(userMsg))
        }
    }

    fun signOut() {
        currentUserId = null
        currentUserEmail = null
        SupabaseClient.authToken = null
        prefs.edit().clear().apply()
    }

    private suspend fun initializeNewUser(
        userId: String,
        fullName: String,
        phone: String,
        upiId: String,
        upiQrUrl: String?
    ) {
        try {
            val profile = Profile(
                id = userId,
                name = fullName.ifBlank { "New User" },
                phone = phone.ifBlank { null },
                upiId = upiId,
                upiQrUrl = upiQrUrl,
                monthlyBudget = 50000.0
            )
            api.createProfile(profile)

            val defaultCats = listOf("Food", "Housing", "Transport", "Education", "Healthcare", "Entertainment", "Salary", "Other")
            defaultCats.forEach { catName ->
                try {
                    api.createCategory(CategoryItem(id = UUID.randomUUID().toString(), userId = userId, name = catName))
                } catch (e: Exception) {
                    Log.w("FinanceRepo", "Skipped inserting category $catName", e)
                }
            }

            val defaultSources = listOf("My Salary", "Freelance", "Investments", "Business")
            defaultSources.forEach { srcName ->
                try {
                    api.createIncomeSource(IncomeSource(id = UUID.randomUUID().toString(), userId = userId, name = srcName))
                } catch (e: Exception) {
                    Log.w("FinanceRepo", "Skipped inserting source $srcName", e)
                }
            }

            val defaultMethods = listOf("UPI", "Bank Transfer", "Cash", "Credit Card")
            defaultMethods.forEach { methodName ->
                try {
                    api.createPaymentMethod(PaymentMethodItem(id = UUID.randomUUID().toString(), userId = userId, name = methodName))
                } catch (e: Exception) {
                    Log.w("FinanceRepo", "Skipped inserting method $methodName", e)
                }
            }
        } catch (e: Exception) {
            Log.e("FinanceRepo", "Error initializing new user data", e)
        }
    }

    private fun getUid(): String {
        return currentUserId ?: prefs.getString("user_id", null) ?: "default_user"
    }

    suspend fun getProfile(): Profile = withContext(Dispatchers.IO) {
        val uid = getUid()
        try {
            val list = api.getProfiles("eq.$uid")
            if (list.isNotEmpty()) {
                list.first()
            } else {
                val p = Profile(id = uid, name = "My Account")
                try {
                    api.createProfile(p)
                } catch (ex: Exception) {
                    Log.w("FinanceRepo", "Could not create initial profile on fetch", ex)
                }
                p
            }
        } catch (e: Exception) {
            Log.e("FinanceRepo", "Error fetching profile", e)
            Profile(id = uid, name = "My Account")
        }
    }

    suspend fun updateProfile(
        name: String,
        upiId: String,
        monthlyBudget: Double,
        themeMode: String,
        upiQrUrl: String?
    ): Profile = withContext(Dispatchers.IO) {
        val uid = getUid()
        val prof = Profile(
            id = uid,
            name = name,
            upiId = upiId,
            monthlyBudget = monthlyBudget,
            themeMode = themeMode,
            upiQrUrl = upiQrUrl
        )
        try {
            val updateMap = mutableMapOf<String, Any>(
                "full_name" to name,
                "upi_id" to upiId,
                "monthly_budget" to monthlyBudget,
                "theme_mode" to themeMode
            )
            if (upiQrUrl != null) {
                updateMap["upi_qr_url"] = upiQrUrl
            }
            api.updateProfile("eq.$uid", updateMap)
        } catch (e: Exception) {
            try {
                api.createProfile(prof)
            } catch (ex: Exception) {
                Log.e("FinanceRepo", "Error updating/creating profile", ex)
            }
        }
        prof
    }

    suspend fun getTransactions(): List<Transaction> = withContext(Dispatchers.IO) {
        val uid = getUid()
        try {
            api.getTransactions("eq.$uid")
        } catch (e: Exception) {
            Log.e("FinanceRepo", "Error fetching transactions", e)
            emptyList()
        }
    }

    suspend fun addTransaction(tx: Transaction): Transaction = withContext(Dispatchers.IO) {
        val uid = getUid()
        val newTx = tx.copy(
            id = UUID.randomUUID().toString(),
            userId = uid
        )
        try {
            val res = api.createTransaction(newTx)
            if (res.isEmpty()) {
                throw Exception("Transaction was not saved. Please try again.")
            }
            newTx
        } catch (e: Exception) {
            val msg = formatErrorMessage(e, "Failed to save transaction")
            throw Exception(msg)
        }
    }

    suspend fun deleteTransaction(id: String) = withContext(Dispatchers.IO) {
        try {
            api.deleteTransaction("eq.$id")
        } catch (e: Exception) {
            val msg = formatErrorMessage(e, "Failed to delete transaction")
            throw Exception(msg)
        }
    }

    suspend fun getPeople(): List<Person> = withContext(Dispatchers.IO) {
        val uid = getUid()
        try {
            api.getPeople("eq.$uid")
        } catch (e: Exception) {
            Log.e("FinanceRepo", "Error fetching people", e)
            emptyList()
        }
    }

    suspend fun addPerson(name: String, phone: String?): Person = withContext(Dispatchers.IO) {
        val uid = getUid()
        val p = Person(
            id = UUID.randomUUID().toString(),
            userId = uid,
            name = name.trim(),
            phone = phone?.trim()?.ifBlank { null }
        )
        try {
            val res = api.createPerson(p)
            if (res.isEmpty()) {
                throw Exception("Person was not saved.")
            }
            p
        } catch (e: Exception) {
            val msg = formatErrorMessage(e, "Failed to save person")
            throw Exception(msg)
        }
    }

    suspend fun updatePerson(id: String, name: String, phone: String?, notes: String? = null) = withContext(Dispatchers.IO) {
        try {
            val map = mutableMapOf<String, Any>("name" to name.trim())
            if (phone != null) map["phone"] = phone.trim()
            if (notes != null) map["notes"] = notes.trim()
            api.updatePerson("eq.$id", map)
        } catch (e: Exception) {
            val msg = formatErrorMessage(e, "Failed to update person")
            throw Exception(msg)
        }
    }

    suspend fun deletePerson(id: String) = withContext(Dispatchers.IO) {
        try {
            try {
                val entries = api.getKhataEntries("eq.${getUid()}")
                entries.filter { it.personId == id }.forEach { k ->
                    try { api.deleteKhataEntry("eq.${k.id}") } catch (_: Exception) {}
                }
            } catch (ex: Exception) {
                Log.w("FinanceRepo", "Could not cleanup khata entries for person $id", ex)
            }
            api.deletePerson("eq.$id")
        } catch (e: Exception) {
            val msg = formatErrorMessage(e, "Failed to delete person")
            throw Exception(msg)
        }
    }

    suspend fun getKhataEntries(): List<KhataEntry> = withContext(Dispatchers.IO) {
        val uid = getUid()
        try {
            api.getKhataEntries("eq.$uid")
        } catch (e: Exception) {
            Log.e("FinanceRepo", "Error fetching khata entries", e)
            emptyList()
        }
    }

    suspend fun addKhataEntry(entry: KhataEntry): KhataEntry = withContext(Dispatchers.IO) {
        val uid = getUid()
        val newEntry = entry.copy(
            id = UUID.randomUUID().toString(),
            userId = uid
        )
        try {
            val res = api.createKhataEntry(newEntry)
            if (res.isEmpty()) {
                throw Exception("Khata entry was not saved.")
            }
            newEntry
        } catch (e: Exception) {
            val msg = formatErrorMessage(e, "Failed to save khata entry")
            throw Exception(msg)
        }
    }

    suspend fun updateKhataStatus(id: String, status: String) = withContext(Dispatchers.IO) {
        try {
            val map = if (status == "settled") {
                mapOf("is_settled" to true)
            } else {
                mapOf("is_settled" to false)
            }
            api.updateKhataEntry("eq.$id", map)
        } catch (e: Exception) {
            Log.e("FinanceRepo", "Failed to update khata status", e)
        }
    }

    suspend fun deleteKhataEntry(id: String) = withContext(Dispatchers.IO) {
        try {
            api.deleteKhataEntry("eq.$id")
        } catch (e: Exception) {
            val msg = formatErrorMessage(e, "Failed to delete khata entry")
            throw Exception(msg)
        }
    }

    suspend fun getCategories(): List<CategoryItem> = withContext(Dispatchers.IO) {
        val uid = getUid()
        try {
            api.getCategories("eq.$uid")
        } catch (e: Exception) {
            Log.e("FinanceRepo", "Error fetching categories", e)
            emptyList()
        }
    }

    suspend fun addCategory(name: String): CategoryItem = withContext(Dispatchers.IO) {
        val uid = getUid()
        val item = CategoryItem(id = UUID.randomUUID().toString(), userId = uid, name = name.trim())
        try {
            api.createCategory(item)
            item
        } catch (e: Exception) {
            val msg = formatErrorMessage(e, "Failed to add category")
            throw Exception(msg)
        }
    }

    suspend fun updateCategory(id: String, newName: String) = withContext(Dispatchers.IO) {
        try {
            api.updateCategory("eq.$id", mapOf("name" to newName.trim()))
        } catch (e: Exception) {
            val msg = formatErrorMessage(e, "Failed to update category")
            throw Exception(msg)
        }
    }

    suspend fun deleteCategory(id: String) = withContext(Dispatchers.IO) {
        try {
            api.deleteCategory("eq.$id")
        } catch (e: Exception) {
            val msg = formatErrorMessage(e, "Failed to delete category")
            throw Exception(msg)
        }
    }

    suspend fun getIncomeSources(): List<IncomeSource> = withContext(Dispatchers.IO) {
        val uid = getUid()
        try {
            api.getIncomeSources("eq.$uid")
        } catch (e: Exception) {
            Log.e("FinanceRepo", "Error fetching income sources", e)
            emptyList()
        }
    }

    suspend fun addIncomeSource(name: String): IncomeSource = withContext(Dispatchers.IO) {
        val uid = getUid()
        val item = IncomeSource(id = UUID.randomUUID().toString(), userId = uid, name = name.trim())
        try {
            api.createIncomeSource(item)
            item
        } catch (e: Exception) {
            val msg = formatErrorMessage(e, "Failed to add income source")
            throw Exception(msg)
        }
    }

    suspend fun updateIncomeSource(id: String, newName: String) = withContext(Dispatchers.IO) {
        try {
            api.updateIncomeSource("eq.$id", mapOf("name" to newName.trim()))
        } catch (e: Exception) {
            val msg = formatErrorMessage(e, "Failed to update income source")
            throw Exception(msg)
        }
    }

    suspend fun deleteIncomeSource(id: String) = withContext(Dispatchers.IO) {
        try {
            api.deleteIncomeSource("eq.$id")
        } catch (e: Exception) {
            val msg = formatErrorMessage(e, "Failed to delete income source")
            throw Exception(msg)
        }
    }

    suspend fun getPaymentMethods(): List<PaymentMethodItem> = withContext(Dispatchers.IO) {
        val uid = getUid()
        try {
            api.getPaymentMethods("eq.$uid")
        } catch (e: Exception) {
            Log.e("FinanceRepo", "Error fetching payment methods", e)
            emptyList()
        }
    }

    suspend fun addPaymentMethod(name: String): PaymentMethodItem = withContext(Dispatchers.IO) {
        val uid = getUid()
        val item = PaymentMethodItem(id = UUID.randomUUID().toString(), userId = uid, name = name.trim())
        try {
            api.createPaymentMethod(item)
            item
        } catch (e: Exception) {
            val msg = formatErrorMessage(e, "Failed to add payment method")
            throw Exception(msg)
        }
    }

    suspend fun updatePaymentMethod(id: String, newName: String) = withContext(Dispatchers.IO) {
        try {
            api.updatePaymentMethod("eq.$id", mapOf("name" to newName.trim()))
        } catch (e: Exception) {
            val msg = formatErrorMessage(e, "Failed to update payment method")
            throw Exception(msg)
        }
    }

    suspend fun deletePaymentMethod(id: String) = withContext(Dispatchers.IO) {
        try {
            api.deletePaymentMethod("eq.$id")
        } catch (e: Exception) {
            val msg = formatErrorMessage(e, "Failed to delete payment method")
            throw Exception(msg)
        }
    }

    suspend fun getBudgets(): List<CategoryBudget> = withContext(Dispatchers.IO) {
        val uid = getUid()
        try {
            api.getBudgets("eq.$uid")
        } catch (e: Exception) {
            Log.e("FinanceRepo", "Error fetching budgets", e)
            emptyList()
        }
    }

    suspend fun saveBudget(category: String, limit: Double): CategoryBudget = withContext(Dispatchers.IO) {
        val uid = getUid()
        val budget = CategoryBudget(
            id = UUID.randomUUID().toString(),
            userId = uid,
            category = category,
            limitAmount = limit
        )
        try {
            api.createBudget(budget)
            budget
        } catch (e: Exception) {
            val msg = formatErrorMessage(e, "Failed to save category budget")
            throw Exception(msg)
        }
    }

    private fun formatErrorMessage(e: Exception, defaultMsg: String): String {
        Log.e("FinanceRepo", defaultMsg, e)
        if (e is HttpException) {
            val code = e.code()
            val errorBody = try {
                e.response()?.errorBody()?.string()
            } catch (_: Exception) {
                null
            }
            Log.e("FinanceRepo", "Supabase HTTP $code error: $errorBody")
            if (code == 401 || code == 403) {
                return "Session expired or access denied. Please sign in again."
            }
            if (code == 429) {
                return "Too many requests. Please wait a few moments and try again."
            }
            if (code in 500..599) {
                return "Server is temporarily unavailable. Please try again shortly."
            }
            if (!errorBody.isNullOrBlank()) {
                try {
                    val json = JSONObject(errorBody)
                    val rawMsg = json.optString("message", json.optString("msg", ""))
                    if (rawMsg.isNotBlank()) {
                        return when {
                            rawMsg.contains("row-level security", ignoreCase = true) ->
                                "Access denied by security policy. Please ensure you are logged in."
                            rawMsg.contains("does not exist", ignoreCase = true) ->
                                "Database schema mismatch. Please contact support."
                            rawMsg.contains("rate limit", ignoreCase = true) ->
                                "Email rate limit exceeded. Please wait a bit before requesting another email."
                            else -> rawMsg
                        }
                    }
                } catch (_: Exception) {}
            }
        }
        if (e is IOException) {
            return "Network connection issue. Please check your internet connection."
        }
        return e.localizedMessage ?: defaultMsg
    }
}
