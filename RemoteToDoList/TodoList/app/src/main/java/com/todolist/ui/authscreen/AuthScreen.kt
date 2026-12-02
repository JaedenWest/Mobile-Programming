package com.todolist.ui.authscreen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
//connects the login screen to the viewmodel
@Composable
fun AuthScreenRoot(
    viewModel: AuthScreenViewModel = hiltViewModel(),
    onAuthSuccess: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    AuthScreen(
        uiState = uiState,
        onEmailChange = viewModel::onEmailChanged,
        onPasswordChange = viewModel::onPasswordChanged,
        onToggleMode = viewModel::toggleAuthMode,
        onSubmit = viewModel::performEmailAuth
    )
}

@Composable
fun AuthScreen(
    uiState: AuthUiState,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onToggleMode: () -> Unit,
    onSubmit: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = if (uiState.isSignUpMode) "Create Account" else "Welcome Back",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(24.dp))

        OutlinedTextField(
            value = uiState.email,
            onValueChange = onEmailChange,
            label = { Text("Email") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = uiState.pass,
            onValueChange = onPasswordChange,
            label = { Text("Password") },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            modifier = Modifier.fillMaxWidth()
        )

        if (uiState.errorMessage != null) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = uiState.errorMessage,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        if (uiState.isLoading) {
            CircularProgressIndicator()
        } else {
            Button(
                onClick = onSubmit,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (uiState.isSignUpMode) "Sign Up" else "Sign In")
            }

            Spacer(modifier = Modifier.height(16.dp))

            TextButton(onClick = onToggleMode) {
                Text(
                    if (uiState.isSignUpMode) "Already have an account? Sign In"
                    else "Don't have an account? Sign Up"
                )
            }
        }
    }
}

@Preview(name = "Sign In State", showBackground = true)
@Composable
fun AuthScreenSignInPreview() {
    MaterialTheme {
        Surface {
            AuthScreen(
                uiState = AuthUiState(
                    email = "user@example.com",
                    pass = "password123",
                    isSignUpMode = false,
                    isLoading = false,
                    errorMessage = null
                ),
                onEmailChange = {},
                onPasswordChange = {},
                onToggleMode = {},
                onSubmit = {}
            )
        }
    }
}

@Preview(name = "Sign Up State", showBackground = true)
@Composable
fun AuthScreenSignUpPreview() {
    MaterialTheme {
        Surface {
            AuthScreen(
                uiState = AuthUiState(
                    email = "newuser@example.com",
                    pass = "",
                    isSignUpMode = true,
                    isLoading = false,
                    errorMessage = null
                ),
                onEmailChange = {},
                onPasswordChange = {},
                onToggleMode = {},
                onSubmit = {}
            )
        }
    }
}

@Preview(name = "Error State", showBackground = true)
@Composable
fun AuthScreenErrorPreview() {
    MaterialTheme {
        Surface {
            AuthScreen(
                uiState = AuthUiState(
                    email = "invalid@example",
                    pass = "123",
                    isSignUpMode = false,
                    isLoading = false,
                    errorMessage = "Invalid credentials provided."
                ),
                onEmailChange = {},
                onPasswordChange = {},
                onToggleMode = {},
                onSubmit = {}
            )
        }
    }
}

@Preview(name = "Loading State", showBackground = true)
@Composable
fun AuthScreenLoadingPreview() {
    MaterialTheme {
        Surface {
            AuthScreen(
                uiState = AuthUiState(
                    email = "user@example.com",
                    pass = "password123",
                    isLoading = true
                ),
                onEmailChange = {},
                onPasswordChange = {},
                onToggleMode = {},
                onSubmit = {}
            )
        }
    }
}