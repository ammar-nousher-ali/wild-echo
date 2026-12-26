package com.origo.wildecho.data

import android.content.SharedPreferences

/** Persists the active parent account session locally so sign-in survives app restarts. */
class AuthSessionStore(private val prefs: SharedPreferences) {

    fun load(): AuthSession? {
        val token = prefs.getString(KEY_TOKEN, null)?.takeIf { it.isNotBlank() } ?: return null
        val userId = prefs.getString(KEY_USER_ID, null)?.takeIf { it.isNotBlank() } ?: return null
        val userName = prefs.getString(KEY_USER_NAME, null)?.takeIf { it.isNotBlank() } ?: return null
        val userEmail = prefs.getString(KEY_USER_EMAIL, null)?.takeIf { it.isNotBlank() } ?: return null
        val expiresAt = prefs.getString(KEY_EXPIRES_AT, "").orEmpty()
        val createdAt = prefs.getString(KEY_CREATED_AT, "").orEmpty()

        return AuthSession(
            token = token,
            expiresAt = expiresAt,
            user = AuthUser(
                id = userId,
                name = userName,
                email = userEmail,
                createdAt = createdAt,
            ),
        )
    }

    fun save(session: AuthSession) {
        prefs.edit()
            .putString(KEY_TOKEN, session.token)
            .putString(KEY_EXPIRES_AT, session.expiresAt)
            .putString(KEY_USER_ID, session.user.id)
            .putString(KEY_USER_NAME, session.user.name)
            .putString(KEY_USER_EMAIL, session.user.email)
            .putString(KEY_CREATED_AT, session.user.createdAt)
            .apply()
    }

    fun clear() {
        prefs.edit()
            .remove(KEY_TOKEN)
            .remove(KEY_EXPIRES_AT)
            .remove(KEY_USER_ID)
            .remove(KEY_USER_NAME)
            .remove(KEY_USER_EMAIL)
            .remove(KEY_CREATED_AT)
            .apply()
    }

    private companion object {
        const val KEY_TOKEN = "auth_token"
        const val KEY_EXPIRES_AT = "auth_expires_at"
        const val KEY_USER_ID = "auth_user_id"
        const val KEY_USER_NAME = "auth_user_name"
        const val KEY_USER_EMAIL = "auth_user_email"
        const val KEY_CREATED_AT = "auth_user_created_at"
    }
}
