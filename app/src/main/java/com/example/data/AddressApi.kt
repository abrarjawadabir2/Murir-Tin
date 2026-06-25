package com.example.data

import retrofit2.http.*
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory

data class SaveAddressResponse(
    val message: String?,
    val address: UserAddress?
)

data class GeneralMessageResponse(
    val message: String?
)

interface AddressService {
    @POST("api/users/addresses")
    suspend fun createAddress(
        @Header("Authorization") token: String,
        @Body address: UserAddress
    ): SaveAddressResponse

    @GET("api/users/addresses")
    suspend fun getAddresses(
        @Header("Authorization") token: String
    ): List<UserAddress>

    @GET("api/users/addresses/{id}")
    suspend fun getAddressById(
        @Header("Authorization") token: String,
        @Path("id") id: String
    ): UserAddress

    @PUT("api/users/addresses/{id}")
    suspend fun updateAddress(
        @Header("Authorization") token: String,
        @Path("id") id: String,
        @Body address: UserAddress
    ): SaveAddressResponse

    @DELETE("api/users/addresses/{id}")
    suspend fun deleteAddress(
        @Header("Authorization") token: String,
        @Path("id") id: String
    ): GeneralMessageResponse

    @PUT("api/users/addresses/{id}/default")
    suspend fun setDefaultAddress(
        @Header("Authorization") token: String,
        @Path("id") id: String
    ): SaveAddressResponse
}

object AddressRetrofitClient {
    private val moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()

    val service: AddressService
        get() = Retrofit.Builder()
            .baseUrl(DynamicApiConfig.baseUrl)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(AddressService::class.java)
}

// 7. Core Authentication DTO payloads
data class LoginRequest(
    val identifier: String,
    val password: String
)

data class LoginResponse(
    val message: String?,
    val accessToken: String?,
    val refreshToken: String?,
    val role: String?,
    val userId: String?
)

data class RegisterRequest(
    val phone_number: String,
    val password: String,
    val full_name: String,
    val email: String,                     // Email is mandatory
    val username: String,                  // Username is mandatory
    val role: String = "passenger"
)

data class RegisterResponse(
    val message: String?,
    val userId: String?,
    val role: String?
)

// New REST request/response declarations for robust security requirements
data class SendLoginOtpRequest(val destination: String)
data class VerifyLoginOtpRequest(val destination: String, val code: String)
data class SendOtpRequest(val email: String? = null, val phone_number: String? = null, val purpose: String)
data class VerifyOtpRequest(val email: String? = null, val phone_number: String? = null, val code: String, val purpose: String)
data class ForgotPasswordRequest(val email: String? = null, val phone_number: String? = null)
data class ResetPasswordRequest(val email: String? = null, val phone_number: String? = null, val code: String, val new_password: String)

data class IdentityDocumentRequest(
    val document_type: String, // "nid" or "passport"
    val document_number: String,
    val full_name: String,
    val nationality: String? = null,
    val date_of_birth: String? = null,
    val passport_expiry_date: String? = null,
    val document_image_url: String? = null
)

data class IdentityDocumentResponse(
    val id: Long,
    val user_id: String,
    val document_type: String,
    val document_number_encrypted: String,
    val full_name_encrypted: String?,
    val verification_status: String,
    val message: String? = null
)

data class UpdateStatusRequest(val status: String)
data class UpdateAdSettingsRequest(val is_enabled: Boolean, val placement_name: String? = null)

data class AdSettingsResponse(
    val id: Long,
    val placement_name: String,
    val platform: String,
    val ad_provider: String,
    val ad_unit_id: String,
    val is_enabled: Boolean
)

data class PublicConfigResponse(val api_version: String, val is_unrestricted_global: Boolean)
data class RegionResponse(val id: String, val region_name: String, val country: String)
data class LocationModeResponse(val mode: String, val timezone: String)

interface AuthService {
    @POST("api/auth/login")
    suspend fun login(@Body request: LoginRequest): LoginResponse

    @POST("api/auth/send-login-otp")
    suspend fun sendLoginOtp(@Body request: SendLoginOtpRequest): GeneralMessageResponse

    @POST("api/auth/verify-login-otp")
    suspend fun verifyLoginOtp(@Body request: VerifyLoginOtpRequest): LoginResponse

    @POST("api/auth/register")
    suspend fun register(@Body request: RegisterRequest): RegisterResponse

    // Email verification
    @POST("api/auth/send-email-otp")
    suspend fun sendEmailOtp(@Body request: SendOtpRequest): GeneralMessageResponse

    @POST("api/auth/verify-email-otp")
    suspend fun verifyEmailOtp(@Body request: VerifyOtpRequest): GeneralMessageResponse

    // Phone verification
    @POST("api/auth/send-sms-otp")
    suspend fun sendSmsOtp(@Body request: SendOtpRequest): GeneralMessageResponse

    @POST("api/auth/verify-sms-otp")
    suspend fun verifySmsOtp(@Body request: VerifyOtpRequest): GeneralMessageResponse

    // Forgot password
    @POST("api/auth/forgot-password")
    suspend fun forgotPassword(@Body request: ForgotPasswordRequest): GeneralMessageResponse

    @POST("api/auth/verify-reset-otp")
    suspend fun verifyResetOtp(@Body request: VerifyOtpRequest): GeneralMessageResponse

    @POST("api/auth/reset-password")
    suspend fun resetPassword(@Body request: ResetPasswordRequest): GeneralMessageResponse

    // Identity documents
    @POST("api/users/identity-document")
    suspend fun createIdentityDocument(@Header("Authorization") token: String, @Body request: IdentityDocumentRequest): IdentityDocumentResponse

    @GET("api/users/identity-document")
    suspend fun getIdentityDocuments(@Header("Authorization") token: String): List<IdentityDocumentResponse>

    @DELETE("api/users/identity-document/{id}")
    suspend fun deleteIdentityDocument(@Header("Authorization") token: String, @Path("id") id: Long): GeneralMessageResponse

    @GET("api/admin/identity-documents")
    suspend fun getAdminIdentityDocuments(@Header("Authorization") token: String): List<IdentityDocumentResponse>

    @PUT("api/admin/identity-documents/{id}/status")
    suspend fun updateAdminIdentityDocumentStatus(@Header("Authorization") token: String, @Path("id") id: Long, @Body request: UpdateStatusRequest): IdentityDocumentResponse

    // Ads
    @GET("api/ads/settings")
    suspend fun getAdSettings(): List<AdSettingsResponse>

    @PUT("api/admin/ads/settings/{id}")
    suspend fun updateAdSettings(@Header("Authorization") token: String, @Path("id") id: Long, @Body request: UpdateAdSettingsRequest): AdSettingsResponse

    // Global access
    @GET("api/app/public-config")
    suspend fun getPublicConfig(): PublicConfigResponse

    @GET("api/app/supported-regions")
    suspend fun getSupportedRegions(): List<RegionResponse>

    @GET("api/app/location-mode")
    suspend fun getLocationMode(): LocationModeResponse
}

object AuthRetrofitClient {
    private val moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()

    val service: AuthService
        get() = Retrofit.Builder()
            .baseUrl(DynamicApiConfig.baseUrl)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(AuthService::class.java)
}
