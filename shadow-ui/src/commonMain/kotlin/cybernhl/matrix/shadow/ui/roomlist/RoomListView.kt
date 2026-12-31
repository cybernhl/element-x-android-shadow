/*
 * Copyright (c) 2026 cybernhl.
 *
 * SPDX-License-Identifier: AGPL-3.0-only
 */

package cybernhl.matrix.shadow.ui.roomlist

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

/**
 * Room list moved from Element X features/home (RoomListContentView rooms
 * branch + RoomSummaryRow). Compound/design-system components, Android
 * resources, avatars and banners stay on the fork side: [avatar] and
 * [header] are slots, strings come in via [RoomListLabels], and row actions
 * are callbacks the fork maps back to its events.
 *
 * The header slot is always the first list item (even when it renders
 * nothing) so room indices stay stable when a banner appears, matching the
 * original list behaviour. Rows have no key, also as before, so a room
 * moving to the top does not break scroll position.
 */
@Composable
fun RoomListView(
    items: List<RoomListItem>,
    labels: RoomListLabels,
    onRoomClick: (RoomListItem) -> Unit,
    onRoomLongClick: (RoomListItem) -> Unit,
    onAcceptInvite: (RoomListItem) -> Unit,
    onDeclineInvite: (RoomListItem) -> Unit,
    avatar: @Composable (RoomListItem) -> Unit,
    modifier: Modifier = Modifier,
    lazyListState: LazyListState = rememberLazyListState(),
    contentPadding: PaddingValues = PaddingValues(0.dp),
    header: @Composable () -> Unit = {},
) {
    LazyColumn(
        state = lazyListState,
        modifier = modifier.fillMaxSize(),
        contentPadding = contentPadding,
    ) {
        item { header() }
        itemsIndexed(items = items) { index, item ->
            RoomListRow(
                item = item,
                labels = labels,
                onClick = { onRoomClick(item) },
                onLongClick = { onRoomLongClick(item) },
                onAcceptInvite = { onAcceptInvite(item) },
                onDeclineInvite = { onDeclineInvite(item) },
                avatar = { avatar(item) },
            )
            if (index != items.lastIndex) {
                HorizontalDivider()
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun RoomListRow(
    item: RoomListItem,
    labels: RoomListLabels,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onAcceptInvite: () -> Unit,
    onDeclineInvite: () -> Unit,
    avatar: @Composable () -> Unit,
) {
    if (item.displayType == RoomListItem.DisplayType.Placeholder) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 84.dp),
        )
        return
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 84.dp)
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick,
                onLongClickLabel = labels.openContextMenu,
            )
            .padding(horizontal = 16.dp, vertical = 11.dp),
    ) {
        avatar()
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.fillMaxWidth()) {
            when (item.displayType) {
                RoomListItem.DisplayType.Invite -> InviteContent(item, labels, onAcceptInvite, onDeclineInvite)
                RoomListItem.DisplayType.Knocked -> KnockedContent(item, labels)
                else -> RoomContent(item, labels)
            }
        }
    }
}

@Composable
private fun RoomContent(item: RoomListItem, labels: RoomListLabels) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            text = item.name ?: labels.noRoomName,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.titleMedium,
            fontStyle = FontStyle.Italic.takeIf { item.name == null },
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = item.timestamp.orEmpty(),
            style = MaterialTheme.typography.bodySmall,
            color = if (item.isHighlighted) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            },
        )
    }
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val preview = when {
            item.isTombstoned -> labels.tombstonedDescription
            else -> item.latestEventText.orEmpty()
        }
        Text(
            text = preview,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            minLines = 2,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        if (item.hasRoomCall) {
            Text(
                text = if (item.isAudioCall) "☎" else "▣",
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(start = 8.dp),
            )
        }
        when {
            item.isMuted -> Text(
                text = "–",
                modifier = Modifier.padding(start = 8.dp),
            )
            item.hasMention -> UnreadBadge(text = "@")
            item.unreadIndicatorCount != null -> UnreadBadge(
                text = item.unreadIndicatorCount.takeIf { it > 0 }?.toString().orEmpty(),
            )
        }
    }
}

@Composable
private fun InviteContent(
    item: RoomListItem,
    labels: RoomListLabels,
    onAcceptInvite: () -> Unit,
    onDeclineInvite: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = item.name ?: labels.noRoomName,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.titleMedium,
            fontStyle = FontStyle.Italic.takeIf { item.name == null },
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        if (!item.isInviteSeen) {
            UnreadBadge(text = "")
        }
    }
    if (item.isDm && item.inviteSenderId != null) {
        Text(
            text = item.inviteSenderId,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
    Spacer(modifier = Modifier.height(12.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Button(onClick = onAcceptInvite) { Text(labels.acceptInvite) }
        OutlinedButton(onClick = onDeclineInvite) { Text(labels.declineInvite) }
    }
}

@Composable
private fun KnockedContent(item: RoomListItem, labels: RoomListLabels) {
    Text(
        text = item.name ?: labels.noRoomName,
        style = MaterialTheme.typography.titleMedium,
        fontStyle = FontStyle.Italic.takeIf { item.name == null },
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
    )
    if (item.canonicalAlias != null) {
        Text(
            text = item.canonicalAlias,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(modifier = Modifier.height(4.dp))
    }
    Text(
        text = labels.knockSentDescription,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
    )
}

@Composable
private fun UnreadBadge(text: String) {
    Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(start = 8.dp),
    ) {
        Box(
            modifier = Modifier
                .heightIn(min = 20.dp)
                .width(if (text.isEmpty()) 10.dp else 20.dp)
                .padding(horizontal = 4.dp),
            contentAlignment = Alignment.Center,
        ) {
            if (text.isNotEmpty()) {
                Text(
                    text = text,
                    color = MaterialTheme.colorScheme.onPrimary,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}
