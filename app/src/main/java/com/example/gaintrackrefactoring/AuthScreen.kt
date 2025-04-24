package com.example.gaintrackrefactoring

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/**
 * UI for login/register screen.
 * Dynamically switches between modes based on viewModel.isRegistering.
 */
@Composable
fun AuthScreen(
    viewModel: AuthViewModel,
    onLoginSuccess: (Int) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = if (viewModel.isRegistering) "Register" else "Login",
            style = MaterialTheme.typography.headlineSmall
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Email and Password fields (only when not loading)
        if (!viewModel.isLoading) {
            OutlinedTextField(
                value = viewModel.email,
                onValueChange = { viewModel.email = it },
                label = { Text("Email") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = viewModel.password,
                onValueChange = { viewModel.password = it },
                label = { Text("Password") },
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Submit button OR loading spinner
        if (viewModel.isLoading) {
            CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
        } else {
            Button(
                onClick = {
                    viewModel.authenticate { userId ->
                        if (userId != null) onLoginSuccess(userId)
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (viewModel.isRegistering) "Register" else "Login")
            }
        }

        // Toggle login/register
        TextButton(onClick = { viewModel.toggleMode() }) {
            Text(
                if (viewModel.isRegistering) "Already have an account? Log in"
                else "No account? Register"
            )
        }

        // Error message
        viewModel.errorMessage?.let {
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = it, color = MaterialTheme.colorScheme.error)
        }
    }
}
