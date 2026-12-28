/*
 * Copyright (c) 2026 cybernhl.
 *
 * SPDX-License-Identifier: AGPL-3.0-only
 */

package cybernhl.matrix.shadow.ui.loginpassword

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

/**
 * Presenter shape moved from Element X features/login LoginPasswordPresenter.
 * Metro/DI and the Matrix authentication service stay on the fork side: the
 * caller injects [login] (normal password login, or the server token entry)
 * and supplies the current [serverName] on each presentation.
 */
class LoginPasswordPresenter(
    private val initialLogin: String,
    private val login: suspend (username: String, password: String) -> Result<Unit>,
) {
    @Composable
    fun present(serverName: String): LoginPasswordState {
        val localCoroutineScope = rememberCoroutineScope()
        val loginState = rememberTextFieldState(initialLogin)
        // Note: not using rememberTextFieldState() to avoid saving the password in the saved instance state
        val passwordState = remember { TextFieldState() }
        val loginActionState = remember { mutableStateOf<LoginAction>(LoginAction.Uninitialized) }

        fun handleEvent(event: LoginPasswordEvent) {
            when (event) {
                LoginPasswordEvent.Submit -> localCoroutineScope.submit(loginState, passwordState, loginActionState)
                LoginPasswordEvent.ClearError -> loginActionState.value = LoginAction.Uninitialized
            }
        }

        return LoginPasswordState(
            serverName = serverName,
            login = loginState,
            password = passwordState,
            loginAction = loginActionState.value,
            eventSink = ::handleEvent,
        )
    }

    private fun CoroutineScope.submit(
        loginState: TextFieldState,
        passwordState: TextFieldState,
        loggedInState: MutableState<LoginAction>,
    ) = launch {
        loggedInState.value = LoginAction.Loading
        login(loginState.text.toString().trim(), passwordState.text.toString())
            .onSuccess { loggedInState.value = LoginAction.Success }
            .onFailure { failure -> loggedInState.value = LoginAction.Failure(failure) }
    }
}
