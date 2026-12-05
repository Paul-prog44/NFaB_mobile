package com.example.nfab

import com.example.nfab.api.TokenInfo
import com.example.nfab.api.UserInfo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class UserSession(
    val user: UserInfo,
    val token: TokenInfo
)
object SessionManager {
    private val _session = MutableStateFlow<UserSession?>(null)
    val session: StateFlow<UserSession?> = _session.asStateFlow()

    fun login(user: UserInfo, token: TokenInfo) {
        _session.value = UserSession(
            user = user,
            token = token
        )
    }

    fun logout() {
        _session.value = null
    }
}