package com.ultraloader.admin.data.repository

import com.google.gson.Gson
import com.ultraloader.admin.data.api.RetrofitClient
import com.ultraloader.admin.data.models.*
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import retrofit2.HttpException
import java.io.IOException
import java.util.UUID

sealed class ApiResult<out T> {
    data class Success<T>(val data: T) : ApiResult<T>()
    data class Error(val message: String, val isUnauthorized: Boolean = false) : ApiResult<Nothing>()
}

private data class ServerErrorBody(
    val error: String? = null,
    val detail: String? = null
)

class UltraLoaderRepository(private val client: RetrofitClient) {
    private val gson = Gson()

    private suspend fun <T> safeCall(block: suspend () -> T): ApiResult<T> {
        return try {
            ApiResult.Success(block())
        } catch (e: HttpException) {
            val raw = e.response()?.errorBody()?.string().orEmpty()
            val parsed = runCatching { gson.fromJson(raw, ServerErrorBody::class.java) }.getOrNull()
            val msg = when {
                !parsed?.error.isNullOrBlank() && !parsed?.detail.isNullOrBlank() ->
                    "${parsed?.error}: ${parsed?.detail}"
                !parsed?.error.isNullOrBlank() -> parsed?.error!!
                !parsed?.detail.isNullOrBlank() -> parsed?.detail!!
                else -> "Server error (HTTP ${e.code()})"
            }
            ApiResult.Error(msg, isUnauthorized = e.code() == 401 || e.code() == 403)
        } catch (e: IOException) {
            ApiResult.Error("Network error: ${e.localizedMessage ?: "Check internet connection"}")
        } catch (e: Exception) {
            ApiResult.Error(e.localizedMessage ?: "Unexpected error")
        }
    }

    suspend fun adminLogin(password: String): ApiResult<LoginResponse> = safeCall {
        val res = client.api().adminLogin(AdminLoginRequest(password))
        if (!res.ok || res.token.isNullOrBlank()) {
            throw IllegalStateException(res.error ?: res.detail ?: "Admin login failed")
        }
        res
    }

    suspend fun subadminLogin(username: String, password: String): ApiResult<LoginResponse> = safeCall {
        val res = client.api().subadminLogin(SubadminLoginRequest(username, password))
        if (!res.ok || res.token.isNullOrBlank()) {
            throw IllegalStateException(res.error ?: res.detail ?: "Subadmin login failed")
        }
        res
    }

    // Admin
    suspend fun getAdminKeys() = safeCall { client.api().getAdminKeys().keys }

    suspend fun generateAdminKey(
        planId: String? = null,
        durationMinutes: Int? = null,
        expiresAt: String? = null,
        maxDevices: Int,
        customSuffix: String?
    ) = safeCall {
        client.api().generateAdminKey(
            GenerateAdminKeyRequest(
                planId = planId,
                durationMinutes = durationMinutes,
                expiresAt = expiresAt,
                maxDevices = maxDevices,
                customSuffix = customSuffix?.takeIf { it.isNotBlank() },
                requestId = UUID.randomUUID().toString()
            )
        )
    }

    suspend fun setAdminKeyStatus(key: String, revoked: Boolean) = safeCall {
        client.api().setAdminKeyStatus(KeyStatusRequest(key, revoked))
    }

    suspend fun upgradeOrResetAdminKey(
        key: String,
        action: String,
        planId: String? = null,
        durationMinutes: Int? = null
    ) = safeCall {
        val req = KeyUpgradeOrResetRequest(
            key = key,
            requestId = UUID.randomUUID().toString(),
            planId = planId,
            durationMinutes = durationMinutes
        )
        if (action == "UPGRADE") client.api().upgradeAdminKey(req) else client.api().resetAdminKey(req)
    }

    suspend fun deleteAdminKey(key: String) = safeCall {
        client.api().deleteAdminKey(KeyDeleteRequest(key))
    }

    suspend fun getDevices() = safeCall { client.api().getDevices().devices }

    suspend fun getSubadmins() = safeCall { client.api().getSubadmins().subadmins }

    suspend fun createSubadmin(username: String, password: String) = safeCall {
        client.api().createSubadmin(CreateSubadminRequest(username, password))
    }

    suspend fun updateSubadminBalance(
        subadminId: String,
        type: String,
        amount: Int,
        note: String
    ) = safeCall {
        client.api().updateSubadminBalance(
            SubadminBalanceRequest(
                subadminId = subadminId,
                type = type,
                amount = amount,
                note = note,
                requestId = UUID.randomUUID().toString()
            )
        )
    }

    suspend fun resetSubadminPassword(subadminId: String, password: String) = safeCall {
        client.api().resetSubadminPassword(SubadminPasswordRequest(subadminId, password))
    }

    suspend fun setSubadminStatus(subadminId: String, active: Boolean) = safeCall {
        client.api().setSubadminStatus(SubadminStatusRequest(subadminId, active))
    }

    suspend fun deleteSubadmin(subadminId: String) = safeCall {
        client.api().deleteSubadmin(SubadminDeleteRequest(subadminId))
    }

    suspend fun getPricing() = safeCall { client.api().getPricing() }

    suspend fun savePlan(
        id: String? = null,
        name: String,
        durationDays: Int,
        price: Double,
        active: Boolean
    ) = safeCall {
        client.api().savePlan(SavePlanRequest(id, name, durationDays, price, active))
    }

    suspend fun setPlanStatus(id: String, active: Boolean) = safeCall {
        client.api().setPlanStatus(PlanStatusRequest(id, active))
    }

    suspend fun saveSubadminRate(
        subadminId: String,
        planId: String,
        price: Double? = null,
        active: Boolean? = null,
        remove: Boolean? = null
    ) = safeCall {
        client.api().saveSubadminRate(
            SaveSubadminRateRequest(subadminId, planId, price, active, remove)
        )
    }

    suspend fun getAdminWalletTransactions(subadminId: String? = null) = safeCall {
        client.api().getAdminWalletTransactions(subadminId).transactions
    }

    suspend fun getAdminKeyTransactions() = safeCall {
        client.api().getAdminKeyTransactions().transactions
    }

    suspend fun getAppUpdate() = safeCall { client.api().getAppUpdate() }

    suspend fun saveAppUpdate(config: AppUpdateDto) = safeCall {
        client.api().saveAppUpdate(config)
    }

    suspend fun getFlashConfig() = safeCall { client.api().getFlashConfig() }

    suspend fun saveFlashConfig(config: FlashConfigDto) = safeCall {
        client.api().saveFlashConfig(config)
    }

    suspend fun uploadFlashFile(fileName: String, bytes: ByteArray, mimeType: String?) = safeCall {
        val body = bytes.toRequestBody((mimeType ?: "application/octet-stream").toMediaTypeOrNull())
        val part = MultipartBody.Part.createFormData("file", fileName, body)
        client.api().uploadFlashFile(part)
    }

    // Subadmin
    suspend fun getSubadminMe() = safeCall { client.api().getSubadminMe() }

    suspend fun getSubadminKeys() = safeCall { client.api().getSubadminKeys().keys }

    suspend fun generateSubadminKey(
        planId: String? = null,
        durationMinutes: Int? = null,
        expiresAt: String? = null,
        customSuffix: String?
    ) = safeCall {
        client.api().generateSubadminKey(
            GenerateSubadminKeyRequest(
                planId = planId,
                durationMinutes = durationMinutes,
                expiresAt = expiresAt,
                customSuffix = customSuffix?.takeIf { it.isNotBlank() },
                requestId = UUID.randomUUID().toString()
            )
        )
    }

    suspend fun previewSubadminPricing(
        key: String,
        action: String,
        planId: String? = null,
        durationMinutes: Int? = null
    ) = safeCall {
        client.api().previewSubadminPricing(key, action, planId, durationMinutes)
    }

    suspend fun upgradeOrResetSubadminKey(
        key: String,
        action: String,
        planId: String? = null,
        durationMinutes: Int? = null
    ) = safeCall {
        val req = KeyUpgradeOrResetRequest(
            key = key,
            requestId = UUID.randomUUID().toString(),
            planId = planId,
            durationMinutes = durationMinutes
        )
        if (action == "UPGRADE") client.api().upgradeSubadminKey(req) else client.api().resetSubadminKey(req)
    }

    suspend fun setSubadminKeyStatus(key: String, revoked: Boolean) = safeCall {
        client.api().setSubadminKeyStatus(KeyStatusRequest(key, revoked))
    }

    suspend fun deleteSubadminKey(key: String) = safeCall {
        client.api().deleteSubadminKey(KeyDeleteRequest(key))
    }

    suspend fun getSubadminWalletTransactions() = safeCall {
        client.api().getSubadminWalletTransactions().transactions
    }

    suspend fun getSubadminKeyTransactions() = safeCall {
        client.api().getSubadminKeyTransactions().transactions
    }

    suspend fun registerDeviceToken(token: String) = safeCall {
        client.api().registerDeviceToken(DeviceTokenRequest(token, android.os.Build.MODEL))
    }
}
