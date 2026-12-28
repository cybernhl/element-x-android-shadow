/*
 * Copyright (c) 2026 cybernhl.
 *
 * SPDX-License-Identifier: AGPL-3.0-only
 */

package cybernhl.matrix.shadow.ui.loginpassword

import androidx.compose.foundation.text.input.TextFieldState

/** Login action state, replacing Element X AsyncData<SessionId> in commonMain. */
sealed interface LoginAction {
    data object Uninitialized : LoginAction
    data object Loading : LoginAction
    data object Success : LoginAction
    data class Failure(val error: Throwable) : LoginAction
}

/**
 * State shape moved from Element X features/login LoginPasswordState.
 * The Android-only AccountProvider becomes a plain server name string and
 * AsyncData<SessionId> becomes [LoginAction], so this lives in commonMain.
 */
data class LoginPasswordState(
    val serverName: String,
    val login: TextFieldState,
    val password: TextFieldState,
    val loginAction: LoginAction,
    val eventSink: (LoginPasswordEvent) -> Unit,
) {
    val submitEnabled: Boolean
        get() = loginAction !is LoginAction.Failure &&
            login.text.isNotEmpty() &&
            password.text.isNotEmpty()
}
