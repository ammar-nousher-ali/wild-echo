package com.origo.wildecho.data

/** Coordinates Animal Community Feed HTTP requests with the local auth session token. */
class FeedRepository(
    private val apiClient: FeedApiClient,
    private val sessionStore: AuthSessionStore,
) {
    suspend fun listPosts(
        category: FeedCategory? = null,
        query: String = "",
    ): FeedResult<List<FeedPost>> = apiClient.listPosts(
        category = category,
        query = query,
        token = sessionStore.load()?.token,
    )

    suspend fun createPost(
        category: FeedCategory,
        animalName: String,
        petName: String,
        title: String,
        body: String,
        treatmentNotes: String,
    ): FeedResult<FeedPost> {
        val token = sessionStore.load()?.token
            ?: return FeedResult.Error("Please sign in to share a post.", unauthorized = true)
        return apiClient.createPost(
            token = token,
            category = category,
            animalName = animalName,
            petName = petName,
            title = title,
            body = body,
            treatmentNotes = treatmentNotes,
        )
    }

    suspend fun deletePost(postId: String): FeedResult<Unit> {
        val token = sessionStore.load()?.token
            ?: return FeedResult.Error("Please sign in to delete posts.", unauthorized = true)
        return apiClient.deletePost(token = token, postId = postId)
    }

    suspend fun toggleLike(postId: String): FeedResult<LikeUpdate> {
        val token = sessionStore.load()?.token
            ?: return FeedResult.Error("Please sign in to like posts.", unauthorized = true)
        return apiClient.toggleLike(token = token, postId = postId)
    }

    suspend fun listComments(postId: String): FeedResult<List<FeedComment>> =
        apiClient.listComments(postId = postId)

    suspend fun addComment(
        postId: String,
        body: String,
    ): FeedResult<FeedComment> {
        val token = sessionStore.load()?.token
            ?: return FeedResult.Error("Please sign in to comment.", unauthorized = true)
        return apiClient.addComment(token = token, postId = postId, body = body)
    }
}
