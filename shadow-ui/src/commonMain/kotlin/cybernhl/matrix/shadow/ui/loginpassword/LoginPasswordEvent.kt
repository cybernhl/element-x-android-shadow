/*
 * Copyright (c) 2026 cybernhl.
 *
 * SPDX-License-Identifier: AGPL-3.0-only
 */

package cybernhl.matrix.shadow.ui.loginpassword

sealed interface LoginPasswordEvent {
    data object Submit : LoginPasswordEvent
    data object ClearError : LoginPasswordEvent
}
