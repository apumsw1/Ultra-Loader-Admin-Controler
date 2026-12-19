package com.ultraloader.admin.data.api

import com.ultraloader.admin.data.models.*
import okhttp3.MultipartBody
import retrofit2.http.*

interface UltraLoaderApiService {

    // Authentication
    @POST("api/admin/login")
    suspend fun adminLogin(@Body request: AdminLoginRequest): LoginResponse

    @POST("api/subadmin/login")
    suspend fun subadminLogin(@Body request: SubadminLoginRequest): LoginResponse

    // Admin Activation Keys
    @GET("api/admin/keys")
    suspend fun getAdminKeys(): KeysListResponse

    @POST("api/admin/keys/generate")
    suspend fun generateAdminKey(@Body request: GenerateAdminKeyRequest): GenerateAdminKeyResponse

    @POST("api/admin/keys/status")
    suspend fun setAdminKeyStatus(@Body request: KeyStatusRequest): GenericMutationResponse

    @POST("api/admin/keys/upgrade")
    suspend fun upgradeAdminKey(@Body request: KeyUpgradeOrResetRequest): KeyMutationResult

    @POST("api/admin/keys/reset")
    suspend fun resetAdminKey(@Body request: KeyUpgradeOrResetRequest): KeyMutationResult

    @POST("api/admin/keys/delete")
    suspend fun deleteAdminKey(@Body request: KeyDeleteRequest): GenericMutationResponse

    // Admin Devices
    @GET("api/admin/devices")
    suspend fun getDevices(): DevicesListResponse

    // Admin Subadmins
    @GET("api/admin/subadmins")
    suspend fun getSubadmins(): SubadminsListResponse

    @POST("api/admin/subadmins")
    suspend fun createSubadmin(@Body request: CreateSubadminRequest): GenericMutationResponse

    @POST("api/admin/subadmins/balance")
    suspend fun updateSubadminBalance(@Body request: SubadminBalanceRequest): GenericMutationResponse

    @POST("api/admin/subadmins/password")
    suspend fun resetSubadminPassword(@Body request: SubadminPasswordRequest): GenericMutationResponse

    @POST("api/admin/subadmins/status")
    suspend fun setSubadminStatus(@Body request: SubadminStatusRequest): GenericMutationResponse

    @POST("api/admin/subadmins/delete")
    suspend fun deleteSubadmin(@Body request: SubadminDeleteRequest): GenericMutationResponse

    // Admin Pricing
    @GET("api/admin/pricing")
    suspend fun getPricing(): PricingResponse

    @POST("api/admin/pricing/plan")
    suspend fun savePlan(@Body request: SavePlanRequest): GenericMutationResponse

    @POST("api/admin/pricing/plan/status")
    suspend fun setPlanStatus(@Body request: PlanStatusRequest): GenericMutationResponse

    @POST("api/admin/pricing/subadmin")
    suspend fun saveSubadminRate(@Body request: SaveSubadminRateRequest): GenericMutationResponse

    // Admin History
    @GET("api/admin/wallet/transactions")
    suspend fun getAdminWalletTransactions(
        @Query("subadminId") subadminId: String? = null
    ): WalletTransactionsResponse

    @GET("api/admin/key-transactions")
    suspend fun getAdminKeyTransactions(): KeyTransactionsResponse

    // App Update
    @GET("api/admin/update")
    suspend fun getAppUpdate(): AppUpdateDto

    @POST("api/admin/update")
    suspend fun saveAppUpdate(@Body request: AppUpdateDto): GenericMutationResponse

    // Flash Pop-up
    @GET("api/admin/flash")
    suspend fun getFlashConfig(): FlashConfigDto

    @POST("api/admin/flash")
    suspend fun saveFlashConfig(@Body request: FlashConfigDto): FlashConfigDto

    @Multipart
    @POST("api/admin/flash/upload")
    suspend fun uploadFlashFile(@Part file: MultipartBody.Part): FlashUploadResponse

    // Subadmin Endpoints
    @GET("api/subadmin/me")
    suspend fun getSubadminMe(): SubadminMeResponse

    @GET("api/subadmin/keys")
    suspend fun getSubadminKeys(): KeysListResponse

    @POST("api/subadmin/keys/generate")
    suspend fun generateSubadminKey(@Body request: GenerateSubadminKeyRequest): GenerateSubadminKeyResponse

    @GET("api/subadmin/pricing/preview")
    suspend fun previewSubadminPricing(
        @Query("key") key: String,
        @Query("action") action: String,
        @Query("planId") planId: String? = null,
        @Query("durationMinutes") durationMinutes: Int? = null
    ): SubadminPricingPreviewResponse

    @POST("api/subadmin/keys/upgrade")
    suspend fun upgradeSubadminKey(@Body request: KeyUpgradeOrResetRequest): KeyMutationResult

    @POST("api/subadmin/keys/reset")
    suspend fun resetSubadminKey(@Body request: KeyUpgradeOrResetRequest): KeyMutationResult

    @POST("api/subadmin/keys/status")
    suspend fun setSubadminKeyStatus(@Body request: KeyStatusRequest): GenericMutationResponse

    @POST("api/subadmin/keys/delete")
    suspend fun deleteSubadminKey(@Body request: KeyDeleteRequest): GenericMutationResponse

    @GET("api/subadmin/wallet/transactions")
    suspend fun getSubadminWalletTransactions(): WalletTransactionsResponse

    @GET("api/subadmin/key-transactions")
    suspend fun getSubadminKeyTransactions(): KeyTransactionsResponse

    @POST("api/admin/devices/token")
    suspend fun registerDeviceToken(@Body request: DeviceTokenRequest): GenericMutationResponse
}
