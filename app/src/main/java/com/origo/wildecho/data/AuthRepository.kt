package com.origo.wildecho.data

/** Coordinates network authentication calls with local offline session persistence. */
class AuthRepository(
    private val apiClient: AuthApiClient,
    private val sessionStore: AuthSessionStore,
) {
    fun loadCachedSession(): AuthSession? = sessionStore.load()

    suspend fun signUp(
        name: String,
        email: String,
        password: String,
    ): AuthResult<AuthUser> = when (val result = apiClient.signUp(name, email, password)) {
        is AuthResult.Success -> {
            sessionStore.save(result.data)
            AuthResult.Success(result.data.user)
        }
        is AuthResult.Error -> result
    }

    suspend fun signIn(
        email: String,
        password: String,
    ): AuthResult<AuthUser> = when (val result = apiClient.signIn(email, password)) {
        is AuthResult.Success -> {
            sessionStore.save(result.data)
            AuthResult.Success(result.data.user)
        }
        is AuthResult.Error -> result
    }

    suspend fun refreshCurrentUser(): AuthResult<AuthUser> {
        val cached = sessionStore.load() ?: return AuthResult.Error("Not signed in", unauthorized = true)
        return when (val result = apiClient.fetchCurrentUser(cached.token)) {
            is AuthResult.Success -> {
                sessionStore.save(cached.copy(user = result.data))
                result
            }
            is AuthResult.Error -> {
                if (result.unauthorized) {
                    sessionStore.clear()
                }
                result
            }
        }
    }

    suspend fun signOut() {
        val cached = sessionStore.load()
        sessionStore.clear()
        if (cached != null) {
            apiClient.signOut(cached.token)
        }
    }
}
