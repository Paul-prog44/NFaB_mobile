package com.example.nfab

import android.content.Context
import coil.ImageLoader
import com.example.nfab.api.AuthApi
import com.example.nfab.api.FriendsApi
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {
    public const val BASE_URL = "http://152.228.141.99:8000/"
    private val authInterceptor = Interceptor { chain ->
        val token = SessionManager.session.value?.token?.access_token
        val request = if (!token.isNullOrBlank()) {
            chain.request().newBuilder()
                .addHeader("Authorization", "Bearer $token")
                .build()
        } else {
            chain.request()
        }
        chain.proceed(request)
    }

    private val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .addInterceptor(authInterceptor)
            .build()
    }

    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    val authApi: AuthApi by lazy {
        retrofit.create(AuthApi::class.java)
    }

    val friendsApi: FriendsApi by lazy {
        retrofit.create(FriendsApi::class.java)
    }

    fun imageLoader(context: Context): ImageLoader =
        ImageLoader.Builder(context)
            .okHttpClient(okHttpClient)
            .build()
}