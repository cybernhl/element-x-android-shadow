/*
 * Copyright (c) 2026 cybernhl.
 *
 * SPDX-License-Identifier: AGPL-3.0-only
 */

package cybernhl.matrix.shadow.ui.nav

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import cybernhl.matrix.shadow.ui.loginpassword.LoginPasswordLabels
import cybernhl.matrix.shadow.ui.loginpassword.LoginPasswordPresenter
import cybernhl.matrix.shadow.ui.loginpassword.LoginPasswordState
import cybernhl.matrix.shadow.ui.loginpassword.LoginPasswordView

/**
 * Navigation 3 host for the login password screen, replacing the Appyx leaf
 * node shell for this screen. The fork keeps an Appyx shell only as the
 * injection point (Android resources, autofill, authentication service) and
 * renders this host inside it until the surrounding login flow moves over.
 *
 * [labels] is a composable factory because the fork resolves Android string
 * resources from the current state (server name in the title, error text).
 * [onBack] leaves the login flow entirely (the back stack holds a single
 * entry until more login screens move into commonMain).
 */
@Composable
fun LoginNavHost(
    presenter: LoginPasswordPresenter,
    serverName: String,
    labels: @Composable (LoginPasswordState) -> LoginPasswordLabels,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val backStack = rememberNavBackStack(shadowSavedStateConfiguration, LoginPasswordKey)
    NavDisplay(
        backStack = backStack,
        modifier = modifier,
        onBack = {
            if (backStack.size > 1) {
                backStack.removeLastOrNull()
            } else {
                onBack()
            }
        },
        entryProvider = entryProvider {
            entry<LoginPasswordKey> {
                val state = presenter.present(serverName = serverName)
                LoginPasswordView(
                    state = state,
                    labels = labels(state),
                    onBackClick = onBack,
                )
            }
        },
    )
}
