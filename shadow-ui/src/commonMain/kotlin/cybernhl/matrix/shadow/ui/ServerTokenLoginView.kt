/*
 * Copyright (c) 2026 cybernhl.
 *
 * SPDX-License-Identifier: AGPL-3.0-only
 */

package cybernhl.matrix.shadow.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.TextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/**
 * First CMP screen: server token login form in commonMain.
 * Stateless apart from the text fields; the caller owns the login action
 * (shadow-api ServerTokenProvider -> fork loginWithServerToken).
 * Shape follows the Element X login screens; visual polish comes with the
 * per-screen extraction, this proves the CMP build path first.
 */
@Composable
fun ServerTokenLoginView(
    isLoading: Boolean,
    errorMessage: String?,
    onLoginClick: (username: String, password: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    Column(modifier = modifier.padding(16.dp)) {
        TextField(
            value = username,
            onValueChange = { username = it },
            label = { Text("Username") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        TextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Password") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
        )
        if (errorMessage != null) {
            Text(errorMessage, modifier = Modifier.padding(top = 8.dp))
        }
        Button(
            onClick = { onLoginClick(username, password) },
            enabled = !isLoading && username.isNotBlank() && password.isNotBlank(),
            modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
        ) {
            Text(if (isLoading) "Logging in..." else "Log in")
        }
    }
}
