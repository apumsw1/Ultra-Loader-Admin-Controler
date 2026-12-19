package com.ultraloader.admin.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ultraloader.admin.data.repository.ApiResult
import com.ultraloader.admin.data.repository.UltraLoaderRepository
import com.ultraloader.admin.security.SessionManager
import com.ultraloader.admin.security.UserRole
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class AuthUiState(
    val loading: Boolean = false,
    val error: String? = null,
    val rememberSession: Boolean = true
)

class AuthViewModel(
    private val repository: UltraLoaderRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    val session = sessionManager.session

    fun setRememberSession(remember: Boolean) {
        _uiState.value = _uiState.value.copy(rememberSession = remember)
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }

    fun updateBaseUrl(url: String) {
        sessionManager.updateBaseUrl(url)
    }

    private fun registerFcmToken() {
        try {
            com.google.firebase.messaging.FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val token = task.result
                    if (!token.isNullOrBlank()) {
                        viewModelScope.launch {
                            runCatching { repository.registerDeviceToken(token) }
                        }
                    }
                }
            }
        } catch (e: Exception) {
            // Firebase not initialized or unavailable - safely ignore so login never crashes
        }
    }

    fun loginAsAdmin(password: String, onSuccess: () -> Unit) {
        if (password.isBlank()) {
            _uiState.value = _uiState.value.copy(error = "Enter admin password")
            return
        }
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(loading = true, error = null)
            when (val res = repository.adminLogin(password)) {
                is ApiResult.Success -> {
                    val token = res.data.token.orEmpty()
                    sessionManager.startSession(token, UserRole.ADMIN, _uiState.value.rememberSession)
                    _uiState.value = _uiState.value.copy(loading = false)
                    registerFcmToken()
                    onSuccess()
                }
                is ApiResult.Error -> {
                    _uiState.value = _uiState.value.copy(loading = false, error = res.message)
                }
            }
        }
    }

    fun loginAsSubadmin(username: String, password: String, onSuccess: () -> Unit) {
        if (username.isBlank()) {
            _uiState.value = _uiState.value.copy(error = "Enter subadmin username")
            return
        }
        if (password.isEmpty()) {
            _uiState.value = _uiState.value.copy(error = "Enter subadmin password")
            return
        }
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(loading = true, error = null)
            when (val res = repository.subadminLogin(username.trim(), password)) {
                is ApiResult.Success -> {
                    val token = res.data.token.orEmpty()
                    sessionManager.startSession(token, UserRole.SUBADMIN, _uiState.value.rememberSession)
                    _uiState.value = _uiState.value.copy(loading = false)
                    registerFcmToken()
                    onSuccess()
                }
                is ApiResult.Error -> {
                    _uiState.value = _uiState.value.copy(loading = false, error = res.message)
                }
            }
        }
    }

    fun logout() {
        sessionManager.logout()
    }
}
