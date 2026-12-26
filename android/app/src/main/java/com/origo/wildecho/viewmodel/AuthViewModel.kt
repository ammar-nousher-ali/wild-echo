package com.origo.wildecho.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.origo.wildecho.BuildConfig
import com.origo.wildecho.data.AuthMode
import com.origo.wildecho.data.AuthRepository
import com.origo.wildecho.data.AuthResult
import com.origo.wildecho.data.AuthUser
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AuthUiState(
    val mode: AuthMode = AuthMode.SIGN_IN,
    val name: String = "",
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val passwordVisible: Boolean = false,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val currentUser: AuthUser? = null,
) {
    val isSignedIn: Boolean get() = currentUser != null
}

/** Pure MVVM ViewModel with zero Android Context or UI references. */
class AuthViewModel(
    private val repository: AuthRepository,
    private val isDebugBuild: Boolean = BuildConfig.DEBUG,
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        AuthUiState(currentUser = repository.loadCachedSession()?.user),
    )
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    init {
        if (_uiState.value.currentUser != null) {
            refreshSession()
        }
    }

    fun openFlow(initialMode: AuthMode) {
        if (isDebugBuild && initialMode == AuthMode.SIGN_IN) {
            _uiState.update {
                it.copy(
                    mode = initialMode,
                    email = DEBUG_SAMPLE_EMAIL,
                    password = DEBUG_SAMPLE_PASSWORD,
                    confirmPassword = "",
                    passwordVisible = false,
                    errorMessage = null,
                )
            }
        } else {
            _uiState.update {
                it.copy(
                    mode = initialMode,
                    password = "",
                    confirmPassword = "",
                    passwordVisible = false,
                    errorMessage = null,
                )
            }
        }
    }

    fun fillDebugSampleData() {
        if (!isDebugBuild) return
        _uiState.update { current ->
            when (current.mode) {
                AuthMode.SIGN_IN -> current.copy(
                    email = DEBUG_SAMPLE_EMAIL,
                    password = DEBUG_SAMPLE_PASSWORD,
                    errorMessage = null,
                )
                AuthMode.SIGN_UP -> current.copy(
                    name = DEBUG_SAMPLE_NAME,
                    email = DEBUG_SAMPLE_EMAIL,
                    password = DEBUG_SAMPLE_PASSWORD,
                    confirmPassword = DEBUG_SAMPLE_PASSWORD,
                    errorMessage = null,
                )
            }
        }
    }

    fun selectMode(mode: AuthMode) {
        _uiState.update {
            it.copy(
                mode = mode,
                password = "",
                confirmPassword = "",
                errorMessage = null,
            )
        }
    }

    fun onNameChanged(value: String) {
        _uiState.update { it.copy(name = value, errorMessage = null) }
    }

    fun onEmailChanged(value: String) {
        _uiState.update { it.copy(email = value, errorMessage = null) }
    }

    fun onPasswordChanged(value: String) {
        _uiState.update { it.copy(password = value, errorMessage = null) }
    }

    fun onConfirmPasswordChanged(value: String) {
        _uiState.update { it.copy(confirmPassword = value, errorMessage = null) }
    }

    fun togglePasswordVisibility() {
        _uiState.update { it.copy(passwordVisible = !it.passwordVisible) }
    }

    fun submit(onSuccess: () -> Unit = {}) {
        val state = _uiState.value
        if (state.isLoading) return

        val trimmedName = state.name.trim()
        val trimmedEmail = state.email.trim()
        val validationError = validateForm(
            mode = state.mode,
            name = trimmedName,
            email = trimmedEmail,
            password = state.password,
            confirmPassword = state.confirmPassword,
        )
        if (validationError != null) {
            _uiState.update { it.copy(errorMessage = validationError) }
            return
        }

        _uiState.update { it.copy(isLoading = true, errorMessage = null) }

        viewModelScope.launch {
            val result = when (state.mode) {
                AuthMode.SIGN_UP -> repository.signUp(
                    name = trimmedName,
                    email = trimmedEmail,
                    password = state.password,
                )
                AuthMode.SIGN_IN -> repository.signIn(
                    email = trimmedEmail,
                    password = state.password,
                )
            }

            when (result) {
                is AuthResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            currentUser = result.data,
                            name = "",
                            email = "",
                            password = "",
                            confirmPassword = "",
                            passwordVisible = false,
                            errorMessage = null,
                        )
                    }
                    onSuccess()
                }
                is AuthResult.Error -> {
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

    fun signOut() {
        if (_uiState.value.isLoading) return
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }

        viewModelScope.launch {
            repository.signOut()
            _uiState.update {
                it.copy(
                    isLoading = false,
                    currentUser = null,
                    password = "",
                    confirmPassword = "",
                    errorMessage = null,
                )
            }
        }
    }

    fun refreshSession() {
        viewModelScope.launch {
            when (val result = repository.refreshCurrentUser()) {
                is AuthResult.Success -> {
                    _uiState.update { it.copy(currentUser = result.data) }
                }
                is AuthResult.Error -> {
                    if (result.unauthorized) {
                        _uiState.update { it.copy(currentUser = null) }
                    }
                }
            }
        }
    }

    private fun validateForm(
        mode: AuthMode,
        name: String,
        email: String,
        password: String,
        confirmPassword: String,
    ): String? {
        if (mode == AuthMode.SIGN_UP && name.length < 2) {
            return "Please enter a name (at least 2 characters)."
        }
        if (email.isBlank() || !EMAIL_REGEX.matches(email)) {
            return "Please enter a valid email address."
        }
        if (password.length < 8) {
            return "Password must be at least 8 characters."
        }
        if (mode == AuthMode.SIGN_UP && password != confirmPassword) {
            return "Passwords do not match."
        }
        return null
    }

    private companion object {
        val EMAIL_REGEX = Regex("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")
        const val DEBUG_SAMPLE_NAME = "Maya Explorer"
        const val DEBUG_SAMPLE_EMAIL = "parent@wildecho.dev"
        const val DEBUG_SAMPLE_PASSWORD = "wildecho123"
    }
}
