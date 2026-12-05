package com.example.nfab

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST

data class LoginRequest(
    val email: String,
    val password: String
)

data class LoginResponse(
    val user: UserInfo,
    val token: TokenInfo
)

data class UserInfo(
    val firstname: String,
    val email: String
)

data class TokenInfo(
    val access_token: String,
    val token_type: String
)

interface AuthApi {
    @POST("api/auth/login")
    suspend fun login(@Body request: LoginRequest): LoginResponse
}

// Instance unique de Retrofit prête à l'emploi
object RetrofitClient {
    private const val BASE_URL = "http://152.228.141.99:8000/"

    val authApi: AuthApi by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(AuthApi::class.java)
    }
}