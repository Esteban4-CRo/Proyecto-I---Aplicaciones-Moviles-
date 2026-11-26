package com.dogapp.data.remote

interface AuthDataSource {
    val currentUserUid: String?

    suspend fun signIn(email: String, password: String)

    suspend fun signUp(email: String, password: String)

    fun signOut()
}
