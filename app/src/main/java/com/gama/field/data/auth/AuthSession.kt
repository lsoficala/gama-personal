package com.gama.field.data.auth

data class AuthSession(
    val token: String,
    val username: String,
    val role: String,
    val firstName: String,
    val lastName: String,
    val offlinePolicyDays: Int,
    val lastOnlineAuthAtMillis: Long
)
