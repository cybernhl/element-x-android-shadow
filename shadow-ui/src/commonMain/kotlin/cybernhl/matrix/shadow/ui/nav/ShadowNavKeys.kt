/*
 * Copyright (c) 2026 cybernhl.
 *
 * SPDX-License-Identifier: AGPL-3.0-only
 */

package cybernhl.matrix.shadow.ui.nav

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

/**
 * Navigation 3 keys for screens moved to shadow-ui commonMain.
 *
 * Batch 1 (Sit, 2026-12-30): login + room list + timeline. Login is wired
 * (see LoginNavHost); RoomListKey/TimelineKey are declared now so the batch
 * shape is fixed, their entries land as those screens move over.
 *
 * Keys are @Serializable as Navigation 3 requires. Android/JVM resolve the
 * serializers reflectively; iOS/web will need an explicit
 * SavedStateConfiguration registering these keys when those targets start.
 */
@Serializable
data object LoginPasswordKey : NavKey

@Serializable
data object RoomListKey : NavKey

@Serializable
data class TimelineKey(val roomId: String) : NavKey
