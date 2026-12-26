package com.origo.wildecho.data

import com.origo.wildecho.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

/**
 * Lightweight HTTP client for the Wild Echo Go authentication backend using standard HttpURLConnection.
 */
class AuthApiClient(
    baseUrl: String = BuildConfig.AUTH_BASE_URL,
) {
    private val normalizedBaseUrl = baseUrl.trimEnd('/')

    suspend fun signUp(
        name: String,
        email: String,
        password: String,
    ): AuthResult<AuthSession> {
        val body = JSONObject().apply {
            put("name", name)
            put("email", email)
            put("password", password)
        }.toString()

        return request(
            method = "POST",
            path = "/api/v1/auth/signup",
            body = body,
            token = null,
            parser = ::parseAuthSession,
        )
    }

    suspend fun signIn(
        email: String,
        password: String,
    ): AuthResult<AuthSession> {
        val body = JSONObject().apply {
            put("email", email)
            put("password", password)
        }.toString()

        return request(
            method = "POST",
            path = "/api/v1/auth/signin",
            body = body,
            token = null,
            parser = ::parseAuthSession,
        )
    }

    suspend fun fetchCurrentUser(token: String): AuthResult<AuthUser> =
        request(
            method = "GET",
            path = "/api/v1/auth/me",
            body = null,
            token = token,
            parser = { json -> parseUser(json.getJSONObject("user")) },
        )

    suspend fun signOut(token: String): AuthResult<Unit> =
        request(
            method = "POST",
            path = "/api/v1/auth/signout",
            body = null,
            token = token,
            parser = { Unit },
        )

    private suspend fun <T> request(
        method: String,
        path: String,
        body: String?,
        token: String?,
        parser: (JSONObject) -> T,
    ): AuthResult<T> = withContext(Dispatchers.IO) {
        var connection: HttpURLConnection? = null
        try {
            val url = URL("$normalizedBaseUrl$path")
            connection = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = method
                connectTimeout = CONNECT_TIMEOUT_MS
                readTimeout = READ_TIMEOUT_MS
                setRequestProperty("Accept", "application/json")
                if (!token.isNullOrBlank()) {
                    setRequestProperty("Authorization", "Bearer $token")
                }
                if (body != null) {
                    doOutput = true
                    setRequestProperty("Content-Type", "application/json; charset=utf-8")
                    outputStream.use { out ->
                        out.write(body.toByteArray(Charsets.UTF_8))
                    }
                }
            }

            val status = connection.responseCode
            val stream = if (status in 200..299) connection.inputStream else connection.errorStream
            val responseText = stream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }.orEmpty()

            if (status in 200..299) {
                val json = if (responseText.isBlank()) JSONObject() else JSONObject(responseText)
                AuthResult.Success(parser(json))
            } else {
                val serverMessage = extractErrorMessage(responseText)
                val fallback = when (status) {
                    HttpURLConnection.HTTP_UNAUTHORIZED -> "Your session expired. Please sign in again."
                    HttpURLConnection.HTTP_CONFLICT -> "An account with this email already exists."
                    else -> "Something went wrong (error $status). Please try again."
                }
                AuthResult.Error(
                    message = serverMessage ?: fallback,
                    unauthorized = status == HttpURLConnection.HTTP_UNAUTHORIZED,
                )
            }
        } catch (_: IOException) {
            AuthResult.Error(
                message = "Could not reach the Wild Echo server. You can keep exploring offline and try again later.",
            )
        } catch (_: Exception) {
            AuthResult.Error(message = "Unexpected response from server. Please try again.")
        } finally {
            connection?.disconnect()
        }
    }

    private fun parseAuthSession(json: JSONObject): AuthSession = AuthSession(
        token = json.getString("token"),
        expiresAt = json.optString("expires_at", ""),
        user = parseUser(json.getJSONObject("user")),
    )

    private fun parseUser(json: JSONObject): AuthUser = AuthUser(
        id = json.getString("id"),
        name = json.getString("name"),
        email = json.getString("email"),
        createdAt = json.optString("created_at", ""),
    )

    private fun extractErrorMessage(responseText: String): String? = runCatching {
        if (responseText.isBlank()) return null
        JSONObject(responseText).optString("error").takeIf { it.isNotBlank() }
    }.getOrNull()

    private companion object {
        const val CONNECT_TIMEOUT_MS = 8_000
        const val READ_TIMEOUT_MS = 10_000
    }
}
