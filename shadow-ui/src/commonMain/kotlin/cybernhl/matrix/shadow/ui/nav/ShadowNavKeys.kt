/*
 * Copyright (c) 2026 cybernhl.
 *
 * SPDX-License-Identifier: AGPL-3.0-only
 */

package cybernhl.matrix.shadow.ui.nav

import androidx.navigation3.runtime.NavKey
import androidx.savedstate.serialization.SavedStateConfiguration
import kotlinx.serialization.Serializable
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic
import kotlinx.serialization.modules.subclass

/**
 * Navigation 3 keys for screens moved to shadow-ui commonMain.
 *
 * Batch 1 (Sit, 2026-12-30): login + room list + timeline. Login is wired
 * (see LoginNavHost); RoomListKey/TimelineKey are declared now so the batch
 * shape is fixed, their entries land as those screens move over.
 *
 * Keys are @Serializable as Navigation 3 requires. commonMain has no
 * reflection fallback, so every key is registered in
 * [shadowSavedStateConfiguration]; add new keys there when they land.
 */
@Serializable
data object LoginPasswordKey : NavKey

@Serializable
data object RoomListKey : NavKey

@Serializable
data class TimelineKey(val roomId: String) : NavKey

/** Saved-state serializers for every shadow NavKey (required in commonMain). */
val shadowSavedStateConfiguration: SavedStateConfiguration = SavedStateConfiguration {
    serializersModule = SerializersModule {
        polymorphic(NavKey::class) {
            subclass(LoginPasswordKey::class, LoginPasswordKey.serializer())
            subclass(RoomListKey::class, RoomListKey.serializer())
            subclass(TimelineKey::class, TimelineKey.serializer())
        }
    }
}
