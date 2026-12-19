package com.ultraloader.admin.security

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class UserRole(val rawValue: String) {
    ADMIN("admin"),
    SUBADMIN("subadmin");

    companion object {
        fun fromRaw(raw: String?): UserRole? = entries.find { it.rawValue == raw }
    }
}

data class SessionState(
    val token: String = "",
    val role: UserRole? = null,
    val baseUrl: String = ""
) {
    val isAuthenticated: Boolean get() = token.isNotBlank() && role != null
}

class SessionManager(private val secureStorage: SecureStorage) {
    private val _session = MutableStateFlow(
        if (secureStorage.isRemembered()) {
            SessionState(
                token = secureStorage.getToken().orEmpty(),
                role = UserRole.fromRaw(secureStorage.getRole()),
                baseUrl = secureStorage.getBaseUrl()
            )
        } else {
            SessionState(baseUrl = secureStorage.getBaseUrl())
        }
    )
    val session: StateFlow<SessionState> = _session.asStateFlow()

    fun currentToken(): String = _session.value.token

    fun currentBaseUrl(): String = _session.value.baseUrl

    fun startSession(token: String, role: UserRole, rememberSession: Boolean) {
        if (rememberSession) {
            secureStorage.saveSession(token, role.rawValue, true)
        } else {
            secureStorage.clearSession()
        }
        _session.value = _session.value.copy(token = token, role = role)
    }

    fun updateBaseUrl(url: String) {
        val normalized = if (url.endsWith("/")) url else "$url/"
        secureStorage.saveBaseUrl(normalized)
        _session.value = _session.value.copy(baseUrl = normalized)
    }

    fun logout() {
        secureStorage.clearSession()
        _session.value = SessionState(baseUrl = secureStorage.getBaseUrl())
    }
}
