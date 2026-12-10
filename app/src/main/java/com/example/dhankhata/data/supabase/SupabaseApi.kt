package com.example.dhankhata.data.supabase

import com.example.dhankhata.data.model.*
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.*

const val SUPABASE_URL = "https://jauxzwphhiywqppgilql.supabase.co/rest/v1/"
const val SUPABASE_ANON_KEY = "sb_publishable_zrBY-MxAnC_rqPrkIvaJeg_7m9Bo_Wy"

@JsonClass(generateAdapter = true)
data class AuthRequest(val email: String, val password: String)

@JsonClass(generateAdapter = true)
data class SupabaseUser(val id: String, val email: String?)

@JsonClass(generateAdapter = true)
data class AuthResponse(
    @Json(name = "access_token") val accessToken: String?,
    val user: SupabaseUser?
)

@JsonClass(generateAdapter = true)
data class RecoverRequest(val email: String)

interface SupabaseApiService {

    @POST("https://jauxzwphhiywqppgilql.supabase.co/auth/v1/signup")
    suspend fun signUp(@Body request: AuthRequest): AuthResponse

    @POST("https://jauxzwphhiywqppgilql.supabase.co/auth/v1/token?grant_type=password")
    suspend fun signIn(@Body request: AuthRequest): AuthResponse

    @POST("https://jauxzwphhiywqppgilql.supabase.co/auth/v1/recover")
    suspend fun recoverPassword(@Body request: RecoverRequest): retrofit2.Response<Void>

    // Profiles: Note in profiles table, primary key is 'id' which equals user's auth UID
    @GET("profiles")
    suspend fun getProfiles(@Query("id") idEq: String): List<Profile>

    @POST("profiles")
    @Headers("Prefer: return=representation")
    suspend fun createProfile(@Body profile: Profile): List<Profile>

    @PATCH("profiles")
    @Headers("Prefer: return=representation")
    suspend fun updateProfile(@Query("id") idEq: String, @Body profile: Map<String, @JvmSuppressWildcards Any>): List<Profile>

    // People
    @GET("people")
    suspend fun getPeople(@Query("user_id") userIdEq: String, @Query("select") select: String = "*"): List<Person>

    @POST("people")
    @Headers("Prefer: return=representation")
    suspend fun createPerson(@Body person: Person): List<Person>

    @PATCH("people")
    @Headers("Prefer: return=representation")
    suspend fun updatePerson(@Query("id") idEq: String, @Body person: Map<String, @JvmSuppressWildcards Any>): List<Person>

    @DELETE("people")
    suspend fun deletePerson(@Query("id") idEq: String): retrofit2.Response<Void>

    // Khata Entries
    @GET("khata_entries")
    suspend fun getKhataEntries(@Query("user_id") userIdEq: String, @Query("select") select: String = "*"): List<KhataEntry>

    @POST("khata_entries")
    @Headers("Prefer: return=representation")
    suspend fun createKhataEntry(@Body entry: KhataEntry): List<KhataEntry>

    @PATCH("khata_entries")
    @Headers("Prefer: return=representation")
    suspend fun updateKhataEntry(@Query("id") idEq: String, @Body entry: Map<String, @JvmSuppressWildcards Any>): List<KhataEntry>

    @DELETE("khata_entries")
    suspend fun deleteKhataEntry(@Query("id") idEq: String): retrofit2.Response<Void>

    // Transactions
    @GET("transactions")
    suspend fun getTransactions(@Query("user_id") userIdEq: String, @Query("select") select: String = "*"): List<Transaction>

    @POST("transactions")
    @Headers("Prefer: return=representation")
    suspend fun createTransaction(@Body transaction: Transaction): List<Transaction>

    @PATCH("transactions")
    @Headers("Prefer: return=representation")
    suspend fun updateTransaction(@Query("id") idEq: String, @Body transaction: Map<String, @JvmSuppressWildcards Any>): List<Transaction>

    @DELETE("transactions")
    suspend fun deleteTransaction(@Query("id") idEq: String): retrofit2.Response<Void>

    // Category Budgets
    @GET("category_budgets")
    suspend fun getBudgets(@Query("user_id") userIdEq: String, @Query("select") select: String = "*"): List<CategoryBudget>

    @POST("category_budgets")
    @Headers("Prefer: return=representation")
    suspend fun createBudget(@Body budget: CategoryBudget): List<CategoryBudget>

    @PATCH("category_budgets")
    @Headers("Prefer: return=representation")
    suspend fun updateBudget(@Query("id") idEq: String, @Body budget: Map<String, @JvmSuppressWildcards Any>): List<CategoryBudget>

    @DELETE("category_budgets")
    suspend fun deleteBudget(@Query("id") idEq: String): retrofit2.Response<Void>

    // Income Sources
    @GET("income_sources")
    suspend fun getIncomeSources(@Query("user_id") userIdEq: String, @Query("select") select: String = "*"): List<IncomeSource>

    @POST("income_sources")
    @Headers("Prefer: return=representation")
    suspend fun createIncomeSource(@Body source: IncomeSource): List<IncomeSource>

    @DELETE("income_sources")
    suspend fun deleteIncomeSource(@Query("id") idEq: String): retrofit2.Response<Void>

    @PATCH("income_sources")
    @Headers("Prefer: return=representation")
    suspend fun updateIncomeSource(@Query("id") idEq: String, @Body source: Map<String, @JvmSuppressWildcards Any>): List<IncomeSource>

    // Categories
    @GET("categories")
    suspend fun getCategories(@Query("user_id") userIdEq: String, @Query("select") select: String = "*"): List<CategoryItem>

    @POST("categories")
    @Headers("Prefer: return=representation")
    suspend fun createCategory(@Body category: CategoryItem): List<CategoryItem>

    @DELETE("categories")
    suspend fun deleteCategory(@Query("id") idEq: String): retrofit2.Response<Void>

    @PATCH("categories")
    @Headers("Prefer: return=representation")
    suspend fun updateCategory(@Query("id") idEq: String, @Body category: Map<String, @JvmSuppressWildcards Any>): List<CategoryItem>

    // Payment Methods
    @GET("payment_methods")
    suspend fun getPaymentMethods(@Query("user_id") userIdEq: String, @Query("select") select: String = "*"): List<PaymentMethodItem>

    @POST("payment_methods")
    @Headers("Prefer: return=representation")
    suspend fun createPaymentMethod(@Body method: PaymentMethodItem): List<PaymentMethodItem>

    @DELETE("payment_methods")
    suspend fun deletePaymentMethod(@Query("id") idEq: String): retrofit2.Response<Void>

    @PATCH("payment_methods")
    @Headers("Prefer: return=representation")
    suspend fun updatePaymentMethod(@Query("id") idEq: String, @Body method: Map<String, @JvmSuppressWildcards Any>): List<PaymentMethodItem>
}

object SupabaseClient {
    @Volatile
    var authToken: String? = null

    val api: SupabaseApiService by lazy {
        val authInterceptor = Interceptor { chain ->
            val original = chain.request()
            val token = authToken ?: SUPABASE_ANON_KEY
            val requestBuilder = original.newBuilder()
                .header("apikey", SUPABASE_ANON_KEY)
                .header("Authorization", "Bearer $token")
                .header("Content-Type", "application/json")
            val request = requestBuilder.build()
            chain.proceed(request)
        }

        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }

        val client = OkHttpClient.Builder()
            .addInterceptor(authInterceptor)
            .addInterceptor(logging)
            .build()

        Retrofit.Builder()
            .baseUrl(SUPABASE_URL)
            .client(client)
            .addConverterFactory(MoshiConverterFactory.create())
            .build()
            .create(SupabaseApiService::class.java)
    }
}
