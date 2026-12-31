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

/**
 * Navigation 3 host for the room list screen (batch 1). The fork's home
 * flow node renders this inside its Appyx shell as the injection point;
 * [content] is the home screen (top bar, banners, filters stay fork-side
 * for now) whose room list itself is shadow-ui's RoomListView. Opening a
 * room still goes through the fork callback until the timeline entry is
 * pushed onto this stack in the timeline slice.
 */
@Composable
fun RoomListNavHost(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val backStack = rememberNavBackStack(shadowSavedStateConfiguration, RoomListKey)
    NavDisplay(
        backStack = backStack,
        modifier = modifier,
        onBack = { backStack.removeLastOrNull() },
        entryProvider = entryProvider {
            entry<RoomListKey> { content() }
        },
    )
}
