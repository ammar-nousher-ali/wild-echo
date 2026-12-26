package com.origo.wildecho.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.origo.wildecho.BuildConfig
import com.origo.wildecho.data.AuthMode
import com.origo.wildecho.viewmodel.AuthUiState

@Composable
fun AuthScreen(
    state: AuthUiState,
    onSelectMode: (AuthMode) -> Unit,
    onNameChanged: (String) -> Unit,
    onEmailChanged: (String) -> Unit,
    onPasswordChanged: (String) -> Unit,
    onConfirmPasswordChanged: (String) -> Unit,
    onTogglePasswordVisibility: () -> Unit,
    onFillDebugSample: () -> Unit = {},
    onSubmit: () -> Unit,
    onBack: () -> Unit,
) {
    val isSignUp = state.mode == AuthMode.SIGN_UP
    val fieldColors = OutlinedTextFieldDefaults.colors(
        unfocusedContainerColor = SoftSurface,
        focusedContainerColor = SoftSurface,
        unfocusedBorderColor = Hairline,
        focusedBorderColor = Forest,
    )

    AdaptiveCenteredContainer(maxWidth = 560.dp) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onBack, enabled = !state.isLoading) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                }
                Text(
                    text = "PARENT ACCOUNT",
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                    fontSize = 11.sp,
                    letterSpacing = 2.sp,
                    fontWeight = FontWeight.Bold,
                    color = Muted,
                )
                Spacer(Modifier.size(48.dp))
            }

            Spacer(Modifier.height(12.dp))

            Heading(
                title = if (isSignUp) "Create a parent account." else "Welcome back.",
                subtitle = if (isSignUp) {
                    "Set up your Wild Echo family account. Core sounds and starter stories always stay offline."
                } else {
                    "Sign in to your Wild Echo parent account."
                },
            )

            Spacer(Modifier.height(22.dp))

            AuthModeSwitcher(
                selected = state.mode,
                enabled = !state.isLoading,
                onSelect = onSelectMode,
            )

            if (BuildConfig.DEBUG) {
                Spacer(Modifier.height(12.dp))
                FilledTonalButton(
                    onClick = onFillDebugSample,
                    enabled = !state.isLoading,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoFixHigh,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (isSignUp) "Fill Sample Sign-Up Data (Debug)" else "Fill Sample Login (Debug)",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                    )
                }
            }

            Spacer(Modifier.height(18.dp))

            ElevatedCard(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.elevatedCardColors(containerColor = SurfaceCard),
                elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    if (isSignUp) {
                        OutlinedTextField(
                            value = state.name,
                            onValueChange = onNameChanged,
                            enabled = !state.isLoading,
                            label = { Text("Parent or Family Name") },
                            placeholder = { Text("e.g. Maya") },
                            leadingIcon = { Icon(Icons.Rounded.Person, contentDescription = null, tint = Muted) },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            colors = fieldColors,
                            keyboardOptions = KeyboardOptions(
                                capitalization = KeyboardCapitalization.Words,
                                imeAction = ImeAction.Next,
                            ),
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }

                    OutlinedTextField(
                        value = state.email,
                        onValueChange = onEmailChanged,
                        enabled = !state.isLoading,
                        label = { Text("Email address") },
                        placeholder = { Text("parent@example.com") },
                        leadingIcon = { Icon(Icons.Rounded.Email, contentDescription = null, tint = Muted) },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        colors = fieldColors,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Email,
                            imeAction = ImeAction.Next,
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    )

                    OutlinedTextField(
                        value = state.password,
                        onValueChange = onPasswordChanged,
                        enabled = !state.isLoading,
                        label = { Text("Password") },
                        placeholder = { Text(if (isSignUp) "At least 8 characters" else "Enter password") },
                        leadingIcon = { Icon(Icons.Rounded.Lock, contentDescription = null, tint = Muted) },
                        trailingIcon = {
                            IconButton(onClick = onTogglePasswordVisibility) {
                                Icon(
                                    imageVector = if (state.passwordVisible) {
                                        Icons.Rounded.VisibilityOff
                                    } else {
                                        Icons.Rounded.Visibility
                                    },
                                    contentDescription = if (state.passwordVisible) "Hide password" else "Show password",
                                    tint = Muted,
                                )
                            }
                        },
                        visualTransformation = if (state.passwordVisible) {
                            VisualTransformation.None
                        } else {
                            PasswordVisualTransformation()
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        colors = fieldColors,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Password,
                            imeAction = if (isSignUp) ImeAction.Next else ImeAction.Done,
                        ),
                        keyboardActions = KeyboardActions(
                            onDone = { if (!isSignUp) onSubmit() },
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    )

                    if (isSignUp) {
                        OutlinedTextField(
                            value = state.confirmPassword,
                            onValueChange = onConfirmPasswordChanged,
                            enabled = !state.isLoading,
                            label = { Text("Confirm password") },
                            placeholder = { Text("Re-enter password") },
                            leadingIcon = { Icon(Icons.Rounded.Lock, contentDescription = null, tint = Muted) },
                            visualTransformation = if (state.passwordVisible) {
                                VisualTransformation.None
                            } else {
                                PasswordVisualTransformation()
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            colors = fieldColors,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Password,
                                imeAction = ImeAction.Done,
                            ),
                            keyboardActions = KeyboardActions(
                                onDone = { onSubmit() },
                            ),
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }

                    if (!state.errorMessage.isNullOrBlank()) {
                        Surface(
                            color = WildEchoPalette.errorSurface,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, WildEchoPalette.errorBorder),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ErrorOutline,
                                    contentDescription = null,
                                    tint = WildEchoPalette.errorInk,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    text = state.errorMessage,
                                    color = WildEchoPalette.errorInk,
                                    fontSize = 13.sp,
                                    lineHeight = 18.sp,
                                )
                            }
                        }
                    }

                    Button(
                        onClick = onSubmit,
                        enabled = !state.isLoading,
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Forest,
                            contentColor = OnForest,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp),
                    ) {
                        if (state.isLoading) {
                            CircularProgressIndicator(
                                color = OnForest,
                                strokeWidth = 2.5.dp,
                                modifier = Modifier.size(22.dp),
                            )
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = if (isSignUp) "Creating account…" else "Signing in…",
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                            )
                        } else {
                            Text(
                                text = if (isSignUp) "Create Account" else "Sign In",
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp),
                contentAlignment = Alignment.Center,
            ) {
                TextButton(
                    enabled = !state.isLoading,
                    onClick = {
                        onSelectMode(if (isSignUp) AuthMode.SIGN_IN else AuthMode.SIGN_UP)
                    },
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Text(
                        text = if (isSignUp) {
                            "Already have an account? Sign in"
                        } else {
                            "New to Wild Echo? Create an account"
                        },
                        color = Forest,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
                    )
                }
            }
        }
    }
}

@Composable
private fun AuthModeSwitcher(
    selected: AuthMode,
    enabled: Boolean,
    onSelect: (AuthMode) -> Unit,
) {
    Surface(
        color = TintedSurface,
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            listOf(
                AuthMode.SIGN_IN to "Sign In",
                AuthMode.SIGN_UP to "Sign Up",
            ).forEach { (mode, label) ->
                val isSelected = selected == mode
                Surface(
                    onClick = { if (enabled) onSelect(mode) },
                    shape = RoundedCornerShape(14.dp),
                    color = if (isSelected) Forest else Color.Transparent,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = label,
                            color = if (isSelected) OnForest else Ink,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                        )
                    }
                }
            }
        }
    }
}
