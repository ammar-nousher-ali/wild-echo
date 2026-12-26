package com.origo.wildecho.data

enum class AuthMode {
    SIGN_IN,
    SIGN_UP,
}

data class AuthUser(
    val id: String,
    val name: String,
    val email: String,
    val createdAt: String,
)

data class AuthSession(
    val token: String,
    val expiresAt: String,
    val user: AuthUser,
)

sealed interface AuthResult<out T> {
    data class Success<T>(val data: T) : AuthResult<T>
    data class Error(
        val message: String,
        val unauthorized: Boolean = false,
    ) : AuthResult<Nothing>
}
