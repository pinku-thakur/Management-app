package com.example.dhankhata.data.model

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class Profile(
    val id: String = "",
    @Json(name = "full_name") val name: String = "My Profile",
    @Json(name = "mobile_number") val phone: String? = null,
    @Json(name = "upi_id") val upiId: String = "",
    @Json(name = "upi_qr_url") val upiQrUrl: String? = null,
    @Json(name = "monthly_budget") val monthlyBudget: Double = 50000.0,
    @Json(name = "theme_mode") val themeMode: String = "system",
    @Json(name = "created_at") val createdAt: String? = null
)

@JsonClass(generateAdapter = true)
data class Person(
    val id: String = "",
    @Json(name = "user_id") val userId: String = "",
    val name: String,
    val phone: String? = null,
    val notes: String? = null,
    @Json(name = "created_at") val createdAt: String? = null
)

@JsonClass(generateAdapter = true)
data class KhataEntry(
    val id: String = "",
    @Json(name = "user_id") val userId: String = "",
    @Json(name = "person_id") val personId: String,
    @Json(name = "direction") val type: String, // "gave", "took", "repayment"
    val amount: Double,
    @Json(name = "entry_date") val issueDate: String, // "YYYY-MM-DD" or "DD/MM/YYYY"
    @Json(name = "due_date") val expectedReturnDate: String? = null,
    val purpose: String,
    @Json(name = "is_settled") val isSettled: Boolean = false,
    @Json(name = "entry_type") val categoryType: String? = "friend", // "friend" or "loan"
    @Json(name = "reminder_tone") val reminderTone: String? = "soft", // "soft" or "formal"
    @Json(name = "interest_rate") val interestRate: Double? = null,
    @Json(name = "proof_url") val proofUrl: String? = null,
    @Json(name = "created_at") val createdAt: String? = null
) {
    val status: String
        get() = if (isSettled) "settled" else "pending"

    val isGiven: Boolean
        get() = type.equals("gave", ignoreCase = true) || type.equals("given", ignoreCase = true)

    val isTook: Boolean
        get() = type.equals("took", ignoreCase = true)

    val isRepayment: Boolean
        get() = type.equals("repayment", ignoreCase = true)
}

@JsonClass(generateAdapter = true)
data class Transaction(
    val id: String = "",
    @Json(name = "user_id") val userId: String = "",
    @Json(name = "txn_type") val type: String, // "income" or "expense"
    val title: String,
    val amount: Double,
    @Json(name = "txn_date") val date: String, // "YYYY-MM-DD" or "DD/MM/YYYY"
    val category: String,
    @Json(name = "payment_method") val paymentMethod: String = "UPI",
    @Json(name = "account_type") val account: String? = "Bank Account",
    @Json(name = "is_recurring") val isRecurring: Boolean = false,
    val notes: String? = null,
    @Json(name = "proof_url") val proofUrl: String? = null,
    val status: String? = "Paid", // "Paid" or "Pending"
    @Json(name = "spend_tag") val spendTag: String? = "need", // "need" or "want"
    @Json(name = "created_at") val createdAt: String? = null
) {
    val needWant: String
        get() = spendTag ?: if (notes?.contains("[Want]", ignoreCase = true) == true) "want" else "need"
}

@JsonClass(generateAdapter = true)
data class CategoryBudget(
    val id: String = "",
    @Json(name = "user_id") val userId: String = "",
    val category: String,
    @Json(name = "monthly_limit") val limitAmount: Double = 0.0,
    @Json(name = "created_at") val createdAt: String? = null
)

@JsonClass(generateAdapter = true)
data class IncomeSource(
    val id: String = "",
    @Json(name = "user_id") val userId: String = "",
    val name: String,
    @Json(name = "created_at") val createdAt: String? = null
)

@JsonClass(generateAdapter = true)
data class CategoryItem(
    val id: String = "",
    @Json(name = "user_id") val userId: String = "",
    val name: String,
    @Json(name = "created_at") val createdAt: String? = null
)

@JsonClass(generateAdapter = true)
data class PaymentMethodItem(
    val id: String = "",
    @Json(name = "user_id") val userId: String = "",
    val name: String,
    @Json(name = "created_at") val createdAt: String? = null
)
