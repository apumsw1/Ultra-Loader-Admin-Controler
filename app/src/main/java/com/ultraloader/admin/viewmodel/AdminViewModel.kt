package com.ultraloader.admin.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ultraloader.admin.data.models.*
import com.ultraloader.admin.data.repository.ApiResult
import com.ultraloader.admin.data.repository.UltraLoaderRepository
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class AdminUiState(
    val loading: Boolean = false,
    val error: String? = null,
    val statusMessage: String? = null,
    val keys: List<ActivationKeyDto> = emptyList(),
    val devices: List<ConnectedDeviceDto> = emptyList(),
    val subadmins: List<SubadminDto> = emptyList(),
    val plans: List<PricingPlanDto> = emptyList(),
    val subadminRates: List<SubadminRateDto> = emptyList(),
    val walletTransactions: List<WalletTransactionDto> = emptyList(),
    val keyTransactions: List<KeyTransactionDto> = emptyList(),
    val appUpdate: AppUpdateDto = AppUpdateDto(),
    val flashConfig: FlashConfigDto = FlashConfigDto(),
    val generatedKeyOutput: String? = null
) {
    val totalKeys: Int get() = keys.size
    val activeKeys: Int get() = keys.count { it.status.equals("active", ignoreCase = true) }
    val revokedKeys: Int get() = keys.count {
        it.status.equals("revoked", ignoreCase = true) || it.status.equals("disabled", ignoreCase = true)
    }
    val expiredKeys: Int get() = keys.count { it.status.equals("expired", ignoreCase = true) }
}

class AdminViewModel(private val repository: UltraLoaderRepository) : ViewModel() {

    private val _state = MutableStateFlow(AdminUiState())
    val state: StateFlow<AdminUiState> = _state.asStateFlow()

    fun clearMessages() {
        _state.value = _state.value.copy(error = null, statusMessage = null)
    }

    fun loadAll(onUnauthorized: () -> Unit = {}) {
        viewModelScope.launch {
            _state.value = _state.value.copy(loading = true, error = null)
            val keysDef = async { repository.getAdminKeys() }
            val devicesDef = async { repository.getDevices() }
            val subsDef = async { repository.getSubadmins() }
            val pricingDef = async { repository.getPricing() }
            val updateDef = async { repository.getAppUpdate() }
            val flashDef = async { repository.getFlashConfig() }
            val walletDef = async { repository.getAdminWalletTransactions() }
            val keyTxDef = async { repository.getAdminKeyTransactions() }

            val keysRes = keysDef.await()
            val devicesRes = devicesDef.await()
            val subsRes = subsDef.await()
            val pricingRes = pricingDef.await()
            val updateRes = updateDef.await()
            val flashRes = flashDef.await()
            val walletRes = walletDef.await()
            val keyTxRes = keyTxDef.await()

            val firstError = listOf(keysRes, devicesRes, subsRes, pricingRes, updateRes, flashRes, walletRes, keyTxRes)
                .filterIsInstance<ApiResult.Error>()
                .firstOrNull()

            if (firstError?.isUnauthorized == true) {
                onUnauthorized()
                return@launch
            }

            _state.value = _state.value.copy(
                loading = false,
                error = firstError?.message,
                keys = (keysRes as? ApiResult.Success)?.data ?: _state.value.keys,
                devices = (devicesRes as? ApiResult.Success)?.data ?: _state.value.devices,
                subadmins = (subsRes as? ApiResult.Success)?.data ?: _state.value.subadmins,
                plans = (pricingRes as? ApiResult.Success)?.data?.plans ?: _state.value.plans,
                subadminRates = (pricingRes as? ApiResult.Success)?.data?.subadminRates ?: _state.value.subadminRates,
                appUpdate = (updateRes as? ApiResult.Success)?.data ?: _state.value.appUpdate,
                flashConfig = (flashRes as? ApiResult.Success)?.data ?: _state.value.flashConfig,
                walletTransactions = (walletRes as? ApiResult.Success)?.data ?: _state.value.walletTransactions,
                keyTransactions = (keyTxRes as? ApiResult.Success)?.data ?: _state.value.keyTransactions
            )
        }
    }

    fun generateKey(
        planId: String? = null,
        durationMinutes: Int? = null,
        expiresAt: String? = null,
        maxDevices: Int,
        customSuffix: String?
    ) {
        viewModelScope.launch {
            _state.value = _state.value.copy(loading = true, error = null)
            when (val res = repository.generateAdminKey(planId, durationMinutes, expiresAt, maxDevices, customSuffix)) {
                is ApiResult.Success -> {
                    val d = res.data
                    _state.value = _state.value.copy(
                        loading = false,
                        generatedKeyOutput = "${d.key}\nExpires: ${d.expiresAt}\nPlan: ${d.planName} ($${d.planPrice})",
                        statusMessage = "Activation key created"
                    )
                    loadAll()
                }
                is ApiResult.Error -> _state.value = _state.value.copy(loading = false, error = res.message)
            }
        }
    }

    fun setKeyStatus(key: String, revoked: Boolean) {
        viewModelScope.launch {
            when (val res = repository.setAdminKeyStatus(key, revoked)) {
                is ApiResult.Success -> {
                    _state.value = _state.value.copy(statusMessage = if (revoked) "Key disabled" else "Key enabled")
                    loadAll()
                }
                is ApiResult.Error -> _state.value = _state.value.copy(error = res.message)
            }
        }
    }

    fun upgradeOrResetKey(key: String, action: String, days: Int) {
        viewModelScope.launch {
            val activePlans = _state.value.plans.filter { it.active }
            val matchedPlan = activePlans.find { it.durationDays == days }
            val res = repository.upgradeOrResetAdminKey(
                key = key,
                action = action,
                planId = matchedPlan?.id,
                durationMinutes = if (matchedPlan == null) days * 1440 else null
            )
            when (res) {
                is ApiResult.Success -> {
                    _state.value = _state.value.copy(
                        statusMessage = "${if (action == "UPGRADE") "Key upgraded" else "Key reset"} (Charged: $${res.data.charged})"
                    )
                    loadAll()
                }
                is ApiResult.Error -> _state.value = _state.value.copy(error = res.message)
            }
        }
    }

    fun deleteKey(key: String) {
        viewModelScope.launch {
            when (val res = repository.deleteAdminKey(key)) {
                is ApiResult.Success -> {
                    _state.value = _state.value.copy(statusMessage = "Key permanently deleted")
                    loadAll()
                }
                is ApiResult.Error -> _state.value = _state.value.copy(error = res.message)
            }
        }
    }

    fun createSubadmin(username: String, password: String) {
        viewModelScope.launch {
            when (val res = repository.createSubadmin(username, password)) {
                is ApiResult.Success -> {
                    _state.value = _state.value.copy(statusMessage = "Subadmin created")
                    loadAll()
                }
                is ApiResult.Error -> _state.value = _state.value.copy(error = res.message)
            }
        }
    }

    fun updateSubadminBalance(subadminId: String, type: String, amount: Int, note: String) {
        viewModelScope.launch {
            when (val res = repository.updateSubadminBalance(subadminId, type, amount, note)) {
                is ApiResult.Success -> {
                    _state.value = _state.value.copy(statusMessage = "Wallet updated")
                    loadAll()
                }
                is ApiResult.Error -> _state.value = _state.value.copy(error = res.message)
            }
        }
    }

    fun resetSubadminPassword(subadminId: String, password: String) {
        viewModelScope.launch {
            when (val res = repository.resetSubadminPassword(subadminId, password)) {
                is ApiResult.Success -> _state.value = _state.value.copy(statusMessage = "Subadmin password reset")
                is ApiResult.Error -> _state.value = _state.value.copy(error = res.message)
            }
        }
    }

    fun setSubadminStatus(subadminId: String, active: Boolean) {
        viewModelScope.launch {
            when (val res = repository.setSubadminStatus(subadminId, active)) {
                is ApiResult.Success -> {
                    _state.value = _state.value.copy(statusMessage = if (active) "Subadmin enabled" else "Subadmin disabled")
                    loadAll()
                }
                is ApiResult.Error -> _state.value = _state.value.copy(error = res.message)
            }
        }
    }

    fun deleteSubadmin(subadminId: String) {
        viewModelScope.launch {
            when (val res = repository.deleteSubadmin(subadminId)) {
                is ApiResult.Success -> {
                    _state.value = _state.value.copy(statusMessage = "Subadmin deleted")
                    loadAll()
                }
                is ApiResult.Error -> _state.value = _state.value.copy(error = res.message)
            }
        }
    }

    fun filterWalletTransactionsBySubadmin(subadminId: String?) {
        viewModelScope.launch {
            when (val res = repository.getAdminWalletTransactions(subadminId)) {
                is ApiResult.Success -> _state.value = _state.value.copy(walletTransactions = res.data)
                is ApiResult.Error -> _state.value = _state.value.copy(error = res.message)
            }
        }
    }

    fun savePlan(id: String? = null, name: String, durationDays: Int, price: Double, active: Boolean) {
        viewModelScope.launch {
            when (val res = repository.savePlan(id, name, durationDays, price, active)) {
                is ApiResult.Success -> {
                    _state.value = _state.value.copy(statusMessage = "Plan saved: $name")
                    loadAll()
                }
                is ApiResult.Error -> _state.value = _state.value.copy(error = res.message)
            }
        }
    }

    fun setPlanStatus(id: String, active: Boolean) {
        viewModelScope.launch {
            when (val res = repository.setPlanStatus(id, active)) {
                is ApiResult.Success -> {
                    _state.value = _state.value.copy(statusMessage = if (active) "Plan enabled" else "Plan disabled")
                    loadAll()
                }
                is ApiResult.Error -> _state.value = _state.value.copy(error = res.message)
            }
        }
    }

    fun saveSubadminRate(subadminId: String, planId: String, price: Double?, active: Boolean?, remove: Boolean?) {
        viewModelScope.launch {
            when (val res = repository.saveSubadminRate(subadminId, planId, price, active, remove)) {
                is ApiResult.Success -> {
                    _state.value = _state.value.copy(
                        statusMessage = if (remove == true) "Reset to global price" else "Subadmin custom rate saved"
                    )
                    loadAll()
                }
                is ApiResult.Error -> _state.value = _state.value.copy(error = res.message)
            }
        }
    }

    fun saveAppUpdate(config: AppUpdateDto) {
        viewModelScope.launch {
            when (val res = repository.saveAppUpdate(config)) {
                is ApiResult.Success -> {
                    _state.value = _state.value.copy(appUpdate = config, statusMessage = "Update settings saved")
                }
                is ApiResult.Error -> _state.value = _state.value.copy(error = res.message)
            }
        }
    }

    fun saveFlashConfig(config: FlashConfigDto) {
        viewModelScope.launch {
            when (val res = repository.saveFlashConfig(config)) {
                is ApiResult.Success -> {
                    _state.value = _state.value.copy(
                        flashConfig = res.data,
                        statusMessage = if (res.data.active) "Flash pop-up saved & active" else "Flash pop-up saved (disabled)"
                    )
                }
                is ApiResult.Error -> _state.value = _state.value.copy(error = res.message)
            }
        }
    }

    fun uploadFlashFile(fileName: String, bytes: ByteArray, mimeType: String?) {
        viewModelScope.launch {
            _state.value = _state.value.copy(loading = true, error = null)
            when (val res = repository.uploadFlashFile(fileName, bytes, mimeType)) {
                is ApiResult.Success -> {
                    _state.value = _state.value.copy(
                        loading = false,
                        flashConfig = _state.value.flashConfig.copy(
                            fileUrl = res.data.fileUrl,
                            fileName = res.data.fileName
                        ),
                        statusMessage = "Uploaded to GitHub Releases. Save Flash Pop-up to publish."
                    )
                }
                is ApiResult.Error -> _state.value = _state.value.copy(loading = false, error = res.message)
            }
        }
    }
}
