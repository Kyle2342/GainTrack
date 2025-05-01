package com.example.gaintrackrefactoring.ui.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp


//Dynamically switches between modes based on viewModel.isRegistering.
@Composable
fun AuthScreen(
    viewModel: AuthViewModel,
    onLoginSuccess: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val (emailTf, passwordTf) = remember { FocusRequester.createRefs() }
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current


    LaunchedEffect(true) {
        emailTf.requestFocus()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .clickable(
                indication = null, // No ripple animation
                interactionSource = remember { MutableInteractionSource() }
            ) {
                focusManager.clearFocus()  // <-- This clears typing focus!
            }
    ) {

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = if (viewModel.isRegistering) "Register" else "Login",
                fontSize = 36.sp,
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.padding(16.dp).focusRequester(emailTf)
            )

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

            Button(
                onClick = {
                    focusManager.clearFocus()
                    viewModel.authenticate { userId ->
                        if (userId != null) onLoginSuccess(userId)
                    }
                },
                modifier = Modifier.padding(8.dp)
            ) {
                Text(if (viewModel.isRegistering) "Register" else "Login")
            }

            TextButton(
                onClick = {
                    viewModel.toggleMode()
                    emailTf.requestFocus() },
                modifier = Modifier.padding(4.dp)
            ) {
                Text(
                    if (viewModel.isRegistering) "Already have an account? Log in"
                    else "No account? Register"
                )
            }

            viewModel.errorMessage?.let {
                Text(
                    text = it,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(16.dp)
                )
            }
        }

        if (viewModel.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background.copy(alpha = 0.7f)),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }
    }
}
