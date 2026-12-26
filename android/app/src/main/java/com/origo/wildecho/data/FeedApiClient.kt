package com.origo.wildecho.data

import com.origo.wildecho.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

/**
 * Lightweight HTTP client for the Wild Echo Animal Community Feed API using HttpURLConnection.
 */
class FeedApiClient(
    baseUrl: String = BuildConfig.AUTH_BASE_URL,
) {
    private val normalizedBaseUrl = baseUrl.trimEnd('/')

    suspend fun listPosts(
        category: FeedCategory?,
        query: String,
        token: String?,
    ): FeedResult<List<FeedPost>> {
        val params = buildList {
            if (category != null) {
                add("category=${encode(category.apiValue)}")
            }
            if (query.isNotBlank()) {
                add("q=${encode(query.trim())}")
            }
        }
        val path = if (params.isEmpty()) {
            "/api/v1/feed/posts"
        } else {
            "/api/v1/feed/posts?${params.joinToString("&")}"
        }

        return request(
            method = "GET",
            path = path,
            body = null,
            token = token,
            parser = { json ->
                val arr = json.optJSONArray("posts") ?: JSONArray()
                List(arr.length()) { index -> parsePost(arr.getJSONObject(index)) }
            },
        )
    }

    suspend fun createPost(
        token: String,
        category: FeedCategory,
        animalName: String,
        petName: String,
        title: String,
        body: String,
        treatmentNotes: String,
    ): FeedResult<FeedPost> {
        val payload = JSONObject().apply {
            put("category", category.apiValue)
            put("animal_name", animalName)
            put("pet_name", petName)
            put("title", title)
            put("body", body)
            put("treatment_notes", treatmentNotes)
        }.toString()

        return request(
            method = "POST",
            path = "/api/v1/feed/posts",
            body = payload,
            token = token,
            parser = { json -> parsePost(json.getJSONObject("post")) },
        )
    }

    suspend fun deletePost(
        token: String,
        postId: String,
    ): FeedResult<Unit> = request(
        method = "DELETE",
        path = "/api/v1/feed/posts/${encode(postId)}",
        body = null,
        token = token,
        parser = { Unit },
    )

    suspend fun toggleLike(
        token: String,
        postId: String,
    ): FeedResult<LikeUpdate> = request(
        method = "POST",
        path = "/api/v1/feed/posts/${encode(postId)}/like",
        body = null,
        token = token,
        parser = { json ->
            LikeUpdate(
                liked = json.optBoolean("liked", false),
                likeCount = json.optInt("like_count", 0),
            )
        },
    )

    suspend fun listComments(postId: String): FeedResult<List<FeedComment>> = request(
        method = "GET",
        path = "/api/v1/feed/posts/${encode(postId)}/comments",
        body = null,
        token = null,
        parser = { json ->
            val arr = json.optJSONArray("comments") ?: JSONArray()
            List(arr.length()) { index -> parseComment(arr.getJSONObject(index)) }
        },
    )

    suspend fun addComment(
        token: String,
        postId: String,
        body: String,
    ): FeedResult<FeedComment> {
        val payload = JSONObject().apply {
            put("body", body)
        }.toString()

        return request(
            method = "POST",
            path = "/api/v1/feed/posts/${encode(postId)}/comments",
            body = payload,
            token = token,
            parser = { json -> parseComment(json.getJSONObject("comment")) },
        )
    }

    private suspend fun <T> request(
        method: String,
        path: String,
        body: String?,
        token: String?,
        parser: (JSONObject) -> T,
    ): FeedResult<T> = withContext(Dispatchers.IO) {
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
                FeedResult.Success(parser(json))
            } else {
                val serverMessage = extractErrorMessage(responseText)
                val fallback = when (status) {
                    HttpURLConnection.HTTP_UNAUTHORIZED -> "Please sign in to interact with the community."
                    HttpURLConnection.HTTP_FORBIDDEN -> "You can only modify your own posts."
                    HttpURLConnection.HTTP_NOT_FOUND -> "This post could not be found."
                    else -> "Something went wrong (error $status). Please try again."
                }
                FeedResult.Error(
                    message = serverMessage ?: fallback,
                    unauthorized = status == HttpURLConnection.HTTP_UNAUTHORIZED,
                )
            }
        } catch (_: IOException) {
            FeedResult.Error(
                message = "Could not reach the Wild Echo server. Offline animal sounds and stories are still ready to explore.",
            )
        } catch (_: Exception) {
            FeedResult.Error(message = "Unexpected response from server. Please try again.")
        } finally {
            connection?.disconnect()
        }
    }

    private fun parsePost(json: JSONObject): FeedPost = FeedPost(
        id = json.getString("id"),
        authorId = json.getString("author_id"),
        authorName = json.optString("author_name", "Wild Echo Parent"),
        category = FeedCategory.fromApiValue(json.optString("category", "")),
        animalName = json.optString("animal_name", "Dog"),
        petName = json.optString("pet_name", ""),
        title = json.optString("title", ""),
        body = json.optString("body", ""),
        treatmentNotes = json.optString("treatment_notes", ""),
        likeCount = json.optInt("like_count", 0),
        commentCount = json.optInt("comment_count", 0),
        likedByMe = json.optBoolean("liked_by_me", false),
        createdAt = json.optString("created_at", ""),
    )

    private fun parseComment(json: JSONObject): FeedComment = FeedComment(
        id = json.getString("id"),
        postId = json.getString("post_id"),
        authorId = json.getString("author_id"),
        authorName = json.optString("author_name", "Wild Echo Parent"),
        body = json.optString("body", ""),
        createdAt = json.optString("created_at", ""),
    )

    private fun extractErrorMessage(responseText: String): String? = runCatching {
        if (responseText.isBlank()) return null
        JSONObject(responseText).optString("error").takeIf { it.isNotBlank() }
    }.getOrNull()

    private fun encode(value: String): String = URLEncoder.encode(value, "UTF-8")

    private companion object {
        const val CONNECT_TIMEOUT_MS = 8_000
        const val READ_TIMEOUT_MS = 10_000
    }
}
