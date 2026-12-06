package com.example.nfab

object AppRoutes {
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val HOME = "home"
    const val ADD_FRIEND = "add_friend"
    const val BIRTHDAYS = "birthdays"
    const val FRIEND_DETAIL = "friend_detail/{friendId}"

    fun friendDetail(friendId: Int) = "friend_detail/$friendId"
}