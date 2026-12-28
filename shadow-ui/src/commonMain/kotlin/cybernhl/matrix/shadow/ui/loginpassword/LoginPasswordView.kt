/*
 * Copyright (c) 2026 cybernhl.
 *
 * SPDX-License-Identifier: AGPL-3.0-only
 */

package cybernhl.matrix.shadow.ui.loginpassword

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.TextFieldBuffer
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextObfuscationMode
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.SecureTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

/** Test tags kept identical to Element X TestTags for the login screen. */
object LoginPasswordTestTags {
    const val loginEmailUsername = "login-email_username"
    const val loginPassword = "login-password"
    const val loginContinue = "login-continue"
}

/**
 * All user-visible strings, supplied by the caller so Android keeps its
 * localized resources and other platforms bring their own.
 */
data class LoginPasswordLabels(
    val title: String,
    val subtitle: String,
    val loginHeader: String,
    val usernamePlaceholder: String,
    val passwordPlaceholder: String,
    val continueText: String,
    val backText: String,
    val clearText: String,
    val showPasswordText: String,
    val hidePasswordText: String,
    val errorTitle: String,
    val errorText: String,
)

/**
 * View shape moved from Element X features/login LoginPasswordView.
 * Android resources, Compound/designsystem components, autofill and
 * BackHandler stay on the fork side; this commonMain version uses
 * material3 and caller-supplied labels.
 */
@Composable
fun LoginPasswordView(
    state: LoginPasswordState,
    labels: LoginPasswordLabels,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isLoading = state.loginAction is LoginAction.Loading
    val focusManager = LocalFocusManager.current

    fun submit() {
        focusManager.clearFocus(force = true)
        state.eventSink(LoginPasswordEvent.Submit)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .imePadding()
            .verticalScroll(state = rememberScrollState())
            .padding(start = 20.dp, end = 20.dp, bottom = 20.dp),
    ) {
        TextButton(onClick = onBackClick) {
            Text(labels.backText)
        }
        Text(
            text = labels.title,
            modifier = Modifier.padding(top = 20.dp, start = 16.dp, end = 16.dp),
        )
        Text(
            text = labels.subtitle,
            modifier = Modifier.padding(top = 8.dp, start = 16.dp, end = 16.dp),
        )
        Spacer(Modifier.height(40.dp))
        LoginForm(
            state = state,
            labels = labels,
            isLoading = isLoading,
            onSubmit = ::submit,
        )
        Spacer(Modifier.height(24.dp))
        Spacer(modifier = Modifier.weight(1f))
        Box(modifier = Modifier.padding(horizontal = 16.dp)) {
            Button(
                onClick = ::submit,
                enabled = state.submitEnabled || isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag(LoginPasswordTestTags.loginContinue),
            ) {
                if (isLoading) {
                    CircularProgressIndicator()
                } else {
                    Text(labels.continueText)
                }
            }
        }
        Spacer(Modifier.height(48.dp))

        if (state.loginAction is LoginAction.Failure) {
            AlertDialog(
                onDismissRequest = { state.eventSink(LoginPasswordEvent.ClearError) },
                title = { Text(labels.errorTitle) },
                text = { Text(labels.errorText) },
                confirmButton = {
                    TextButton(onClick = { state.eventSink(LoginPasswordEvent.ClearError) }) {
                        Text(labels.continueText)
                    }
                },
            )
        }
    }
}

@Composable
private fun LoginForm(
    state: LoginPasswordState,
    labels: LoginPasswordLabels,
    isLoading: Boolean,
    onSubmit: () -> Unit,
) {
    val focusManager = LocalFocusManager.current

    Column {
        TextField(
            state = state.login,
            label = { Text(labels.loginHeader) },
            placeholder = { Text(labels.usernamePlaceholder) },
            enabled = !isLoading,
            modifier = Modifier
                .fillMaxWidth()
                .testTag(LoginPasswordTestTags.loginEmailUsername),
            inputTransformation = StripLineSeparatorsInputTransformation,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Email,
                imeAction = ImeAction.Next,
            ),
            onKeyboardAction = {
                focusManager.moveFocus(FocusDirection.Down)
            },
            lineLimits = TextFieldLineLimits.SingleLine,
            trailingIcon = if (state.login.text.isNotEmpty()) {
                {
                    TextButton(
                        onClick = { state.login.clearText() },
                        modifier = Modifier.semantics { contentDescription = labels.clearText },
                    ) {
                        Text("×")
                    }
                }
            } else {
                null
            },
        )
        var passwordVisible by remember { mutableStateOf(false) }
        if (state.loginAction is LoginAction.Loading) {
            // Ensure password is hidden when user submits the form
            passwordVisible = false
        }
        Spacer(Modifier.height(20.dp))
        SecureTextField(
            state = state.password,
            placeholder = { Text(labels.passwordPlaceholder) },
            enabled = !isLoading,
            modifier = Modifier
                .fillMaxWidth()
                .testTag(LoginPasswordTestTags.loginPassword),
            inputTransformation = StripLineSeparatorsInputTransformation,
            textObfuscationMode = if (passwordVisible) TextObfuscationMode.Visible else TextObfuscationMode.Hidden,
            trailingIcon = {
                val toggleText = if (passwordVisible) labels.hidePasswordText else labels.showPasswordText
                TextButton(
                    onClick = { passwordVisible = !passwordVisible },
                    modifier = Modifier.semantics { contentDescription = toggleText },
                ) {
                    Text(if (passwordVisible) "Hide" else "Show")
                }
            },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password,
                imeAction = ImeAction.Done,
            ),
            onKeyboardAction = { onSubmit() },
        )
    }
}

/** Same behaviour as the designsystem StripLineSeparatorsInputTransformation. */
private object StripLineSeparatorsInputTransformation : InputTransformation {
    override fun TextFieldBuffer.transformInput() {
        for (index in length - 1 downTo 0) {
            val char = charAt(index)
            if (char == '\n' || char == '\r') {
                replace(index, index + 1, "")
            }
        }
    }
}
