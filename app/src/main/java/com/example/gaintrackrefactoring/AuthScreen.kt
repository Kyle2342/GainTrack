package com.example.gaintrackrefactoring

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.FocusRequester.Companion.FocusRequesterFactory.component1
import androidx.compose.ui.focus.FocusRequester.Companion.FocusRequesterFactory.component2
import androidx.compose.ui.focus.FocusRequester.Companion.FocusRequesterFactory.component3
import androidx.compose.ui.focus.FocusRequester.Companion.FocusRequesterFactory.component4
import androidx.compose.ui.focus.FocusRequester.Companion.FocusRequesterFactory.component5
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * UI for login/register screen.
 * Dynamically switches between modes based on viewModel.isRegistering.
 */
@Composable
fun AuthScreen(
    viewModel: AuthViewModel,
    onLoginSuccess: (Int) -> Unit
) {
    // to handle moving focus between TextFields
    val (emailTf, passwordTf) = remember { FocusRequester.createRefs() }
    val keyboardController = LocalSoftwareKeyboardController.current
    LaunchedEffect(true) {
        emailTf.requestFocus()
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxSize()
    ) {
        Text(
            text = if (viewModel.isRegistering) "Register" else "Login",
            fontSize = 36.sp,
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.padding(16.dp).focusRequester(emailTf)
        )

        // Email and Password fields (only when not loading)
        if (!viewModel.isLoading) {
            OutlinedTextField(
                value = viewModel.email,
                onValueChange = { viewModel.email = it },
                placeholder = { Text("Email") },
                singleLine = true,
                modifier = Modifier.padding(16.dp).focusRequester(emailTf),
                label = { Text("Email") },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next, keyboardType = KeyboardType.Text),
                keyboardActions = KeyboardActions(onNext = { passwordTf.requestFocus() })
            )

            OutlinedTextField(
                value = viewModel.password,
                onValueChange = { viewModel.password = it },
                placeholder = { Text("Password") },
                singleLine = true,
                modifier = Modifier.padding(16.dp).focusRequester(passwordTf),
                label = { Text("Password") },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done, keyboardType = KeyboardType.Text),
                keyboardActions = KeyboardActions(onDone = { keyboardController?.hide() })
            )

        }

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
                modifier = Modifier.padding(8.dp)
            ) {
                Text(if (viewModel.isRegistering) "Register" else "Login")
            }
        }

        // Toggle login/register
        TextButton(onClick = { viewModel.toggleMode() },
            modifier = Modifier.padding(4.dp)
        ) {
            Text(
                if (viewModel.isRegistering) "Already have an account? Log in"
                else "No account? Register"
            )
        }

        // Error message
        viewModel.errorMessage?.let {
            Text(text = it, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(16.dp))
        }
    }
}
