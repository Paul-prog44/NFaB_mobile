package com.example.nfab.api

import okhttp3.MultipartBody
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.Path

data class CreateFriendRequest(
    val firstname: String,
    val lastname: String,
    val email: String,
    val date_of_birth: String,
    val notification_active: Boolean = true,
    val auto_send_email: Boolean = false
)

data class FriendResponse(
    val id: Int,
    val user_id: Int,
    val firstname: String,
    val lastname: String,
    val email: String,
    val date_of_birth: String,
    val created_at: String? = null,
    val notification_active: Boolean = false,
    val auto_send_email: Boolean = false,
    val photo_path: String? = null
)

interface FriendsApi {
    @POST("api/friends/")
    suspend fun createFriend(@Body request: CreateFriendRequest): FriendResponse

    @GET("api/friends/")
    suspend fun getFriends(): List<FriendResponse>

    @GET("api/friends/{friend_id}")
    suspend fun getFriendById(@Path("friend_id") friendId: Int): FriendResponse

    @PATCH("api/friends/{friend_id}")
    suspend fun updateFriend(
        @Path("friend_id") friendId: Int,
        @Body request: CreateFriendRequest
    ): FriendResponse

    @DELETE("api/friends/{friend_id}")
    suspend fun deleteFriend(@Path("friend_id") friendId: Int)

    @Multipart
    @POST("api/friends/{friend_id}/photo")
    suspend fun uploadFriendPhoto(
        @Path("friend_id") friendId: Int,
            @Part file: MultipartBody.Part
    ): FriendResponse

}
