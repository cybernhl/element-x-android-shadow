/*
 * Copyright (c) 2026 cybernhl.
 *
 * SPDX-License-Identifier: AGPL-3.0-only
 */

package cybernhl.matrix.shadow.ui.roomlist

/**
 * Plain room-list row model for commonMain. The fork maps its
 * RoomListRoomSummary (Matrix types, avatar data, notification mode) onto
 * this; avatar rendering itself stays a fork-side slot because it needs the
 * Android image pipeline.
 */
data class RoomListItem(
    val id: String,
    val displayType: DisplayType,
    val name: String?,
    val timestamp: String?,
    val latestEventText: String?,
    val latestEventState: LatestEventState,
    /** null = no indicator, 0 = dot, > 0 = count. Computed by the caller. */
    val unreadIndicatorCount: Long?,
    val hasMention: Boolean,
    val isMuted: Boolean,
    val hasRoomCall: Boolean,
    val isAudioCall: Boolean,
    val isHighlighted: Boolean,
    val canonicalAlias: String?,
    val inviteSenderId: String?,
    val isDm: Boolean,
    val isInviteSeen: Boolean,
    val isTombstoned: Boolean,
) {
    enum class DisplayType { Room, Invite, Knocked, Placeholder }

    enum class LatestEventState { None, Synced, Sending, Error }
}

/** Caller-supplied strings (Android resources stay on the fork side). */
data class RoomListLabels(
    val noRoomName: String,
    val acceptInvite: String,
    val declineInvite: String,
    val knockSentDescription: String,
    val tombstonedDescription: String,
    val openContextMenu: String,
)
