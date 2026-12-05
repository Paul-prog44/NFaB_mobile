package com.example.nfab.api

import retrofit2.http.Body
import retrofit2.http.POST

data class LoginRequest(
    val email: String,
    val password: String
)

data class UserInfo(
    val id: Int,
    val email: String,
    val firstname: String,
    val lastname: String,
    val role_id: Int,
    val date_of_birth: String,
    val created_at: String
)

data class TokenInfo(
    val access_token: String,
    val token_type: String
)

data class LoginResponse(
    val user: UserInfo,
    val token: TokenInfo
)

data class RegisterRequest(
    val email: String,
    val password: String,
    val firstname: String,
    val lastname: String,
    val date_of_birth: String,
    val role_id: Int = 1
)



interface AuthApi {
    @POST("api/auth/login")
    suspend fun login(@Body request: LoginRequest): LoginResponse

    @POST("api/auth/register")
    suspend fun register(@Body request: RegisterRequest): LoginResponse
}

