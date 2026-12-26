package com.origo.wildecho.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.origo.wildecho.data.FeedCategory
import com.origo.wildecho.data.FeedComment
import com.origo.wildecho.data.FeedPost
import com.origo.wildecho.data.FeedRepository
import com.origo.wildecho.data.FeedResult
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class FeedUiState(
    val posts: List<FeedPost> = emptyList(),
    val selectedCategory: FeedCategory? = null,
    val searchQuery: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isComposerOpen: Boolean = false,
    val composerCategory: FeedCategory = FeedCategory.PET_STORY,
    val composerAnimalName: String = "Dog",
    val composerPetName: String = "",
    val composerTitle: String = "",
    val composerBody: String = "",
    val composerTreatmentNotes: String = "",
    val isSubmittingPost: Boolean = false,
    val composerError: String? = null,
    val activeCommentsPost: FeedPost? = null,
    val comments: List<FeedComment> = emptyList(),
    val isLoadingComments: Boolean = false,
    val commentDraft: String = "",
    val isSubmittingComment: Boolean = false,
    val commentsError: String? = null,
)

/** Pure MVVM ViewModel for the Animal Community Feed with zero Android Context or UI references. */
class FeedViewModel(
    private val repository: FeedRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(FeedUiState())
    val uiState: StateFlow<FeedUiState> = _uiState.asStateFlow()

    private var searchJob: Job? = null
    private var hasLoadedOnce = false

    fun ensureLoaded() {
        if (!hasLoadedOnce && !_uiState.value.isLoading) {
            refresh()
        }
    }

    fun refresh() {
        hasLoadedOnce = true
        val state = _uiState.value
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }

        viewModelScope.launch {
            when (val result = repository.listPosts(state.selectedCategory, state.searchQuery)) {
                is FeedResult.Success -> {
                    _uiState.update {
                        it.copy(
                            posts = result.data,
                            isLoading = false,
                            errorMessage = null,
                        )
                    }
                }
                is FeedResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = result.message,
                        )
                    }
                }
            }
        }
    }

    fun selectCategory(category: FeedCategory?) {
        if (_uiState.value.selectedCategory == category) return
        _uiState.update { it.copy(selectedCategory = category) }
        refresh()
    }

    fun onSearchQueryChanged(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(320L)
            refresh()
        }
    }

    fun openComposer(initialCategory: FeedCategory? = null) {
        _uiState.update {
            it.copy(
                isComposerOpen = true,
                composerCategory = initialCategory ?: it.selectedCategory ?: FeedCategory.PET_STORY,
                composerError = null,
            )
        }
    }

    fun closeComposer() {
        _uiState.update {
            it.copy(
                isComposerOpen = false,
                composerError = null,
            )
        }
    }

    fun onComposerCategoryChanged(category: FeedCategory) {
        _uiState.update { it.copy(composerCategory = category, composerError = null) }
    }

    fun onComposerAnimalNameChanged(value: String) {
        _uiState.update { it.copy(composerAnimalName = value, composerError = null) }
    }

    fun onComposerPetNameChanged(value: String) {
        _uiState.update { it.copy(composerPetName = value, composerError = null) }
    }

    fun onComposerTitleChanged(value: String) {
        _uiState.update { it.copy(composerTitle = value, composerError = null) }
    }

    fun onComposerBodyChanged(value: String) {
        _uiState.update { it.copy(composerBody = value, composerError = null) }
    }

    fun onComposerTreatmentNotesChanged(value: String) {
        _uiState.update { it.copy(composerTreatmentNotes = value, composerError = null) }
    }

    fun submitPost(onRequireAuth: () -> Unit = {}) {
        val state = _uiState.value
        if (state.isSubmittingPost) return

        val animalName = state.composerAnimalName.trim()
        val petName = state.composerPetName.trim()
        val title = state.composerTitle.trim()
        val body = state.composerBody.trim()
        val treatment = state.composerTreatmentNotes.trim()

        val validationError = when {
            animalName.length < 2 -> "Please pick or enter an animal (e.g. Dog, Cat, Owl)."
            title.length < 3 -> "Please add a short title (at least 3 characters)."
            body.length < 10 -> "Please share a bit more detail (at least 10 characters)."
            else -> null
        }
        if (validationError != null) {
            _uiState.update { it.copy(composerError = validationError) }
            return
        }

        _uiState.update { it.copy(isSubmittingPost = true, composerError = null) }

        viewModelScope.launch {
            val result = repository.createPost(
                category = state.composerCategory,
                animalName = animalName,
                petName = petName,
                title = title,
                body = body,
                treatmentNotes = treatment,
            )
            when (result) {
                is FeedResult.Success -> {
                    val created = result.data
                    _uiState.update { current ->
                        val matchesFilter = current.selectedCategory == null || current.selectedCategory == created.category
                        val updatedPosts = if (matchesFilter) listOf(created) + current.posts else current.posts
                        current.copy(
                            posts = updatedPosts,
                            isComposerOpen = false,
                            composerPetName = "",
                            composerTitle = "",
                            composerBody = "",
                            composerTreatmentNotes = "",
                            isSubmittingPost = false,
                            composerError = null,
                            errorMessage = null,
                        )
                    }
                }
                is FeedResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isSubmittingPost = false,
                            composerError = result.message,
                        )
                    }
                    if (result.unauthorized) onRequireAuth()
                }
            }
        }
    }

    fun toggleLike(post: FeedPost, onRequireAuth: () -> Unit = {}) {
        val previous = post
        val optimisticLiked = !post.likedByMe
        val optimisticCount = (post.likeCount + if (optimisticLiked) 1 else -1).coerceAtLeast(0)

        updatePostInState(post.id) {
            it.copy(likedByMe = optimisticLiked, likeCount = optimisticCount)
        }

        viewModelScope.launch {
            when (val result = repository.toggleLike(post.id)) {
                is FeedResult.Success -> {
                    updatePostInState(post.id) {
                        it.copy(
                            likedByMe = result.data.liked,
                            likeCount = result.data.likeCount,
                        )
                    }
                }
                is FeedResult.Error -> {
                    updatePostInState(post.id) { previous }
                    if (result.unauthorized) {
                        onRequireAuth()
                    } else {
                        _uiState.update { it.copy(errorMessage = result.message) }
                    }
                }
            }
        }
    }

    fun deletePost(postId: String, onRequireAuth: () -> Unit = {}) {
        viewModelScope.launch {
            when (val result = repository.deletePost(postId)) {
                is FeedResult.Success -> {
                    _uiState.update { current ->
                        current.copy(
                            posts = current.posts.filterNot { it.id == postId },
                            activeCommentsPost = current.activeCommentsPost?.takeUnless { it.id == postId },
                        )
                    }
                }
                is FeedResult.Error -> {
                    if (result.unauthorized) {
                        onRequireAuth()
                    } else {
                        _uiState.update { it.copy(errorMessage = result.message) }
                    }
                }
            }
        }
    }

    fun openComments(post: FeedPost) {
        _uiState.update {
            it.copy(
                activeCommentsPost = post,
                comments = emptyList(),
                isLoadingComments = true,
                commentDraft = "",
                commentsError = null,
            )
        }
        viewModelScope.launch {
            when (val result = repository.listComments(post.id)) {
                is FeedResult.Success -> {
                    _uiState.update {
                        it.copy(
                            comments = result.data,
                            isLoadingComments = false,
                            commentsError = null,
                        )
                    }
                }
                is FeedResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isLoadingComments = false,
                            commentsError = result.message,
                        )
                    }
                }
            }
        }
    }

    fun closeComments() {
        _uiState.update {
            it.copy(
                activeCommentsPost = null,
                comments = emptyList(),
                commentDraft = "",
                commentsError = null,
            )
        }
    }

    fun onCommentDraftChanged(value: String) {
        _uiState.update { it.copy(commentDraft = value, commentsError = null) }
    }

    fun submitComment(onRequireAuth: () -> Unit = {}) {
        val state = _uiState.value
        val targetPost = state.activeCommentsPost ?: return
        if (state.isSubmittingComment) return

        val body = state.commentDraft.trim()
        if (body.isEmpty()) {
            _uiState.update { it.copy(commentsError = "Write a comment first.") }
            return
        }

        _uiState.update { it.copy(isSubmittingComment = true, commentsError = null) }

        viewModelScope.launch {
            when (val result = repository.addComment(targetPost.id, body)) {
                is FeedResult.Success -> {
                    val created = result.data
                    _uiState.update { current ->
                        current.copy(
                            comments = current.comments + created,
                            commentDraft = "",
                            isSubmittingComment = false,
                            commentsError = null,
                        )
                    }
                    updatePostInState(targetPost.id) { it.copy(commentCount = it.commentCount + 1) }
                }
                is FeedResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isSubmittingComment = false,
                            commentsError = result.message,
                        )
                    }
                    if (result.unauthorized) onRequireAuth()
                }
            }
        }
    }

    private fun updatePostInState(postId: String, transform: (FeedPost) -> FeedPost) {
        _uiState.update { current ->
            val updatedPosts = current.posts.map { if (it.id == postId) transform(it) else it }
            val updatedActive = current.activeCommentsPost?.let {
                if (it.id == postId) transform(it) else it
            }
            current.copy(posts = updatedPosts, activeCommentsPost = updatedActive)
        }
    }

    override fun onCleared() {
        super.onCleared()
        searchJob?.cancel()
    }
}
