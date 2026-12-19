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

data class SubadminUiState(
    val loading: Boolean = false,
    val error: String? = null,
    val statusMessage: String? = null,
    val username: String = "",
    val balance: Double = 0.0,
    val plans: List<PricingPlanDto> = emptyList(),
    val keys: List<ActivationKeyDto> = emptyList(),
    val walletTransactions: List<WalletTransactionDto> = emptyList(),
    val keyTransactions: List<KeyTransactionDto> = emptyList(),
    val generatedKeyOutput: String? = null,
    val pricingPreview: SubadminPricingPreviewResponse? = null
)

class SubadminViewModel(private val repository: UltraLoaderRepository) : ViewModel() {

    private val _state = MutableStateFlow(SubadminUiState())
    val state: StateFlow<SubadminUiState> = _state.asStateFlow()

    fun clearMessages() {
        _state.value = _state.value.copy(error = null, statusMessage = null)
    }

    fun clearPreview() {
        _state.value = _state.value.copy(pricingPreview = null)
    }

    fun loadAll(onUnauthorized: () -> Unit = {}) {
        viewModelScope.launch {
            _state.value = _state.value.copy(loading = true, error = null)
            val meDef = async { repository.getSubadminMe() }
            val keysDef = async { repository.getSubadminKeys() }
            val walletDef = async { repository.getSubadminWalletTransactions() }
            val keyTxDef = async { repository.getSubadminKeyTransactions() }

            val meRes = meDef.await()
            val keysRes = keysDef.await()
            val walletRes = walletDef.await()
            val keyTxRes = keyTxDef.await()

            val firstErr = listOf(meRes, keysRes, walletRes, keyTxRes)
                .filterIsInstance<ApiResult.Error>()
                .firstOrNull()

            if (firstErr?.isUnauthorized == true) {
                onUnauthorized()
                return@launch
            }

            val me = (meRes as? ApiResult.Success)?.data
            _state.value = _state.value.copy(
                loading = false,
                error = firstErr?.message,
                username = me?.username ?: _state.value.username,
                balance = me?.balance ?: _state.value.balance,
                plans = me?.plans ?: _state.value.plans,
                keys = (keysRes as? ApiResult.Success)?.data ?: _state.value.keys,
                walletTransactions = (walletRes as? ApiResult.Success)?.data ?: _state.value.walletTransactions,
                keyTransactions = (keyTxRes as? ApiResult.Success)?.data ?: _state.value.keyTransactions
            )
        }
    }

    fun generateKey(
        planId: String? = null,
        durationMinutes: Int? = null,
        expiresAt: String? = null,
        customSuffix: String?
    ) {
        viewModelScope.launch {
            _state.value = _state.value.copy(loading = true, error = null)
            when (val res = repository.generateSubadminKey(planId, durationMinutes, expiresAt, customSuffix)) {
                is ApiResult.Success -> {
                    val d = res.data
                    _state.value = _state.value.copy(
                        loading = false,
                        generatedKeyOutput = "${d.key}\nPlan: ${d.planName}\nExpires: ${d.expiresAt}\nCharged: $${d.charged}\nBalance Left: $${d.balanceAfter}",
                        statusMessage = "Activation key purchased"
                    )
                    loadAll()
                }
                is ApiResult.Error -> _state.value = _state.value.copy(loading = false, error = res.message)
            }
        }
    }

    fun previewPricing(key: String, action: String, days: Int) {
        viewModelScope.launch {
            val activePlans = _state.value.plans.filter { it.active }
            val matchedPlan = activePlans.find { it.durationDays == days }
            val res = repository.previewSubadminPricing(
                key = key,
                action = action,
                planId = matchedPlan?.id,
                durationMinutes = if (matchedPlan == null) days * 1440 else null
            )
            when (res) {
                is ApiResult.Success -> _state.value = _state.value.copy(pricingPreview = res.data, error = null)
                is ApiResult.Error -> _state.value = _state.value.copy(pricingPreview = null, error = res.message)
            }
        }
    }

    fun upgradeOrResetKey(key: String, action: String, days: Int) {
        viewModelScope.launch {
            val activePlans = _state.value.plans.filter { it.active }
            val matchedPlan = activePlans.find { it.durationDays == days }
            val res = repository.upgradeOrResetSubadminKey(
                key = key,
                action = action,
                planId = matchedPlan?.id,
                durationMinutes = if (matchedPlan == null) days * 1440 else null
            )
            when (res) {
                is ApiResult.Success -> {
                    _state.value = _state.value.copy(
                        pricingPreview = null,
                        statusMessage = "${if (action == "UPGRADE") "Key upgraded" else "Key reset"} (Charged: $${res.data.charged})"
                    )
                    loadAll()
                }
                is ApiResult.Error -> _state.value = _state.value.copy(error = res.message)
            }
        }
    }

    fun setKeyStatus(key: String, revoked: Boolean) {
        viewModelScope.launch {
            when (val res = repository.setSubadminKeyStatus(key, revoked)) {
                is ApiResult.Success -> {
                    _state.value = _state.value.copy(statusMessage = if (revoked) "Key disabled" else "Key enabled")
                    loadAll()
                }
                is ApiResult.Error -> _state.value = _state.value.copy(error = res.message)
            }
        }
    }

    fun deleteKey(key: String) {
        viewModelScope.launch {
            when (val res = repository.deleteSubadminKey(key)) {
                is ApiResult.Success -> {
                    _state.value = _state.value.copy(statusMessage = "Key deleted")
                    loadAll()
                }
                is ApiResult.Error -> _state.value = _state.value.copy(error = res.message)
            }
        }
    }
}
