package com.example.dhankhata.data.model

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class Profile(
    val id: String = "",
    @Json(name = "user_id") val userId: String = "default_user",
    val name: String = "My Profile",
    @Json(name = "upi_id") val upiId: String = "9876543210@paytm",
    @Json(name = "upi_qr_url") val upiQrUrl: String? = null,
    @Json(name = "monthly_budget") val monthlyBudget: Double = 50000.0,
    @Json(name = "theme_mode") val themeMode: String = "system" // "light", "dark", "system"
)

@JsonClass(generateAdapter = true)
data class Person(
    val id: String = "",
    val name: String,
    val phone: String? = null,
    @Json(name = "avatar_url") val avatarUrl: String? = null,
    @Json(name = "created_at") val createdAt: String? = null
)

@JsonClass(generateAdapter = true)
data class KhataEntry(
    val id: String = "",
    @Json(name = "person_id") val personId: String,
    val type: String, // "given" (I Gave) or "took" (I Took)
    @Json(name = "category_type") val categoryType: String = "friend", // "friend" or "loan"
    val amount: Double,
    @Json(name = "issue_date") val issueDate: String, // DD/MM/YYYY or YYYY-MM-DD
    @Json(name = "expected_return_date") val expectedReturnDate: String? = null,
    val purpose: String,
    val status: String = "pending", // "pending" or "settled"
    @Json(name = "proof_url") val proofUrl: String? = null,
    @Json(name = "reminder_tone") val reminderTone: String = "soft", // "soft" (Soft & friendly) or "firm" (Firm & formal)
    @Json(name = "created_at") val createdAt: String? = null
)

@JsonClass(generateAdapter = true)
data class Transaction(
    val id: String = "",
    val type: String, // "income" or "expense"
    val title: String,
    val amount: Double,
    val date: String, // DD/MM/YYYY
    val category: String, // e.g. "Food", "Salary"
    val source: String? = null, // for income
    val account: String = "Bank Account",
    @Json(name = "payment_method") val paymentMethod: String = "UPI",
    @Json(name = "is_recurring") val isRecurring: Boolean = false,
    @Json(name = "need_want") val needWant: String = "need", // "need" or "want"
    @Json(name = "tax_deduction") val taxDeduction: Double = 0.0,
    val notes: String? = null,
    @Json(name = "proof_url") val proofUrl: String? = null,
    @Json(name = "created_at") val createdAt: String? = null
)

@JsonClass(generateAdapter = true)
data class CategoryBudget(
    val id: String = "",
    val category: String,
    @Json(name = "limit_amount") val limitAmount: Double,
    @Json(name = "month_year") val monthYear: String // MM/YYYY
)

@JsonClass(generateAdapter = true)
data class IncomeSource(
    val id: String = "",
    val name: String
)

@JsonClass(generateAdapter = true)
data class CategoryItem(
    val id: String = "",
    val name: String
)

@JsonClass(generateAdapter = true)
data class PaymentMethodItem(
    val id: String = "",
    val name: String
)
