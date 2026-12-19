package com.ultraloader.admin.data.models

import com.google.gson.annotations.SerializedName

data class AdminLoginRequest(
    val password: String
)

data class SubadminLoginRequest(
    val username: String,
    val password: String
)

data class LoginResponse(
    val ok: Boolean = false,
    val token: String? = null,
    val error: String? = null,
    val detail: String? = null
)

data class GenericMutationResponse(
    val ok: Boolean = false,
    val error: String? = null,
    val detail: String? = null
)

data class ActivationKeyDto(
    @SerializedName("key_hint") val keyHint: String = "",
    val status: String = "",
    @SerializedName("device_count") val deviceCount: Int = 0,
    @SerializedName("max_devices") val maxDevices: Int = 1,
    @SerializedName("paid_amount") val paidAmount: Double = 0.0,
    @SerializedName("duration_days") val durationDays: Int = 0,
    @SerializedName("creator_type") val creatorType: String? = null,
    @SerializedName("creator_username") val creatorUsername: String? = null,
    @SerializedName("owner_id") val ownerId: String? = null,
    @SerializedName("activated_at") val activatedAt: String? = null,
    @SerializedName("expires_at") val expiresAt: String = ""
)

data class KeysListResponse(
    val keys: List<ActivationKeyDto> = emptyList()
)

data class GenerateAdminKeyRequest(
    val planId: String? = null,
    val durationMinutes: Int? = null,
    val expiresAt: String? = null,
    val maxDevices: Int,
    val customSuffix: String? = null,
    val requestId: String
)

data class GenerateAdminKeyResponse(
    val key: String = "",
    val expiresAt: String = "",
    val planName: String = "",
    val planPrice: Double = 0.0
)

data class GenerateSubadminKeyRequest(
    val planId: String? = null,
    val durationMinutes: Int? = null,
    val expiresAt: String? = null,
    val customSuffix: String? = null,
    val requestId: String
)

data class GenerateSubadminKeyResponse(
    val key: String = "",
    val planName: String = "",
    val expiresAt: String = "",
    val charged: Double = 0.0,
    val balanceAfter: Double = 0.0
)

data class KeyStatusRequest(
    val key: String,
    val revoked: Boolean
)

data class KeyDeleteRequest(
    val key: String
)

data class KeyUpgradeOrResetRequest(
    val key: String,
    val requestId: String,
    val planId: String? = null,
    val durationMinutes: Int? = null
)

data class KeyMutationResult(
    val charged: Double = 0.0,
    val expiresAt: String = ""
)

data class ConnectedDeviceDto(
    @SerializedName("device_id") val deviceId: String = "",
    @SerializedName("device_name") val deviceName: String? = null,
    @SerializedName("device_model") val deviceModel: String? = null,
    @SerializedName("os_version") val osVersion: String? = null,
    @SerializedName("app_version") val appVersion: String? = null,
    @SerializedName("key_hint") val keyHint: String? = null,
    @SerializedName("creator_type") val creatorType: String? = null,
    @SerializedName("creator_username") val creatorUsername: String? = null,
    @SerializedName("owner_id") val ownerId: String? = null,
    @SerializedName("created_at") val createdAt: String? = null,
    @SerializedName("last_seen") val lastSeen: String? = null
)

data class DevicesListResponse(
    val devices: List<ConnectedDeviceDto> = emptyList()
)

data class SubadminDto(
    val id: String = "",
    val username: String = "",
    val balance: Double = 0.0,
    @SerializedName("total_keys") val totalKeys: Int = 0,
    val active: Boolean = true
)

data class SubadminsListResponse(
    val subadmins: List<SubadminDto> = emptyList()
)

data class CreateSubadminRequest(
    val username: String,
    val password: String
)

data class SubadminBalanceRequest(
    val subadminId: String,
    val type: String,
    val amount: Int,
    val note: String,
    val requestId: String
)

data class SubadminPasswordRequest(
    val subadminId: String,
    val password: String
)

data class SubadminStatusRequest(
    val subadminId: String,
    val active: Boolean
)

data class SubadminDeleteRequest(
    val subadminId: String
)

data class PricingPlanDto(
    val id: String = "",
    val name: String = "",
    val durationDays: Int = 0,
    val price: Double = 0.0,
    val active: Boolean = true
)

data class SubadminRateDto(
    @SerializedName("subadmin_id") val subadminId: String = "",
    @SerializedName("subadmin_username") val subadminUsername: String? = null,
    @SerializedName("plan_id") val planId: String = "",
    @SerializedName("plan_name") val planName: String? = null,
    val price: Double = 0.0,
    val active: Boolean = true
)

data class PricingResponse(
    val plans: List<PricingPlanDto> = emptyList(),
    val subadminRates: List<SubadminRateDto> = emptyList()
)

data class SavePlanRequest(
    val id: String? = null,
    val name: String,
    val durationDays: Int,
    val price: Double,
    val active: Boolean
)

data class PlanStatusRequest(
    val id: String,
    val active: Boolean
)

data class SaveSubadminRateRequest(
    val subadminId: String,
    val planId: String,
    val price: Double? = null,
    val active: Boolean? = null,
    val remove: Boolean? = null
)

data class WalletTransactionDto(
    val username: String? = null,
    @SerializedName("subadmin_id") val subadminId: String? = null,
    val type: String = "",
    val amount: Double = 0.0,
    @SerializedName("balance_before") val balanceBefore: Double = 0.0,
    @SerializedName("balance_after") val balanceAfter: Double = 0.0,
    @SerializedName("created_at") val createdAt: String = "",
    @SerializedName("key_hint") val keyHint: String? = null,
    val note: String? = null
)

data class WalletTransactionsResponse(
    val transactions: List<WalletTransactionDto> = emptyList()
)

data class KeyTransactionDto(
    @SerializedName("action_type") val actionType: String = "",
    @SerializedName("key_hint") val keyHint: String = "",
    @SerializedName("owner_name") val ownerName: String? = null,
    @SerializedName("owner_id") val ownerId: String? = null,
    @SerializedName("plan_name") val planName: String = "",
    @SerializedName("plan_price") val planPrice: Double = 0.0,
    @SerializedName("previous_paid_amount") val previousPaidAmount: Double = 0.0,
    @SerializedName("charged_amount") val chargedAmount: Double = 0.0,
    @SerializedName("new_total_paid") val newTotalPaid: Double = 0.0,
    @SerializedName("previous_expires_at") val previousExpiresAt: String? = null,
    @SerializedName("new_expires_at") val newExpiresAt: String = "",
    @SerializedName("created_at") val createdAt: String = "",
    val note: String? = null
)

data class KeyTransactionsResponse(
    val transactions: List<KeyTransactionDto> = emptyList()
)

data class AppUpdateDto(
    val versionCode: Int = 0,
    val versionName: String = "",
    val downloadUrl: String = "",
    val message: String = "",
    val forceUpdate: Boolean = false
)

data class FlashConfigDto(
    val active: Boolean = false,
    val title: String = "",
    val message: String = "",
    val fileUrl: String = "",
    val fileName: String = ""
)

data class FlashUploadResponse(
    val fileUrl: String = "",
    val fileName: String = ""
)

data class SubadminMeResponse(
    val username: String = "",
    val balance: Double = 0.0,
    val plans: List<PricingPlanDto> = emptyList()
)

data class SubadminPricingPreviewResponse(
    val sufficientBalance: Boolean = false,
    val additionalCharge: Double = 0.0,
    val planName: String = "",
    val planPrice: Double = 0.0,
    val previouslyPaid: Double = 0.0,
    val availableBalance: Double = 0.0
)

data class DeviceTokenRequest(
    @SerializedName("fcm_token") val fcmToken: String,
    @SerializedName("device_name") val deviceName: String? = null
)

