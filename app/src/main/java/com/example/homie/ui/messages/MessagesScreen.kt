package com.example.homie.ui.messages

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.homie.R
import com.example.homie.data.Conversation
import com.example.homie.ui.HomieViewModel
import com.example.homie.ui.Route
import com.example.homie.ui.cardSubtitle
import com.example.homie.ui.components.Avatar
import com.example.homie.ui.components.EmptyState
import com.example.homie.ui.theme.HomieText
import com.example.homie.ui.theme.HomieTheme

/** Lista de conversaciones (chat dentro de la app: el contacto no depende del teléfono). */
@Composable
fun MessagesScreen(vm: HomieViewModel) {
    val c = HomieTheme.colors
    val conversations = vm.conversations.filter { it.messages.isNotEmpty() }.sortedByDescending { it.last?.epochMillis ?: 0 }

    Column(Modifier.fillMaxSize().statusBarsPadding()) {
        Text(
            stringResource(R.string.messages_title),
            style = HomieText.display,
            color = c.ink,
            modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 18.dp, bottom = 12.dp).semantics { heading() },
        )
        if (conversations.isEmpty()) {
            Box(Modifier.fillMaxSize().verticalScroll(rememberScrollState()), contentAlignment = Alignment.Center) {
                EmptyState(
                    title = stringResource(R.string.messages_empty_title),
                    body = stringResource(R.string.messages_empty_body),
                    modifier = Modifier.padding(vertical = 24.dp),
                )
            }
        } else {
            LazyColumn(contentPadding = PaddingValues(bottom = 16.dp)) {
                items(conversations, key = { it.listingId }) { conv ->
                    ConversationRow(vm, conv)
                    HorizontalDivider(color = c.divider, modifier = Modifier.padding(start = 92.dp))
                }
            }
        }
    }
}

@Composable
private fun ConversationRow(vm: HomieViewModel, conv: Conversation) {
    val c = HomieTheme.colors
    val listing = vm.listing(conv.listingId)
    val last = conv.last
    val unread = conv.unread > 0
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(role = Role.Button) { vm.open(Route.Chat(conv.listingId)) }
            .padding(horizontal = 24.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Avatar(conv.contactName, size = 52.dp)
        Spacer(Modifier.width(16.dp))
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    conv.contactName,
                    style = HomieText.bodyStrong,
                    color = c.ink,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (last != null) Text(timeLabel(last.epochMillis), style = HomieText.bodySmall, color = if (unread) c.accent else c.textSecondary)
            }
            if (listing != null) {
                Text(cardSubtitle(listing), style = HomieText.bodySmall, color = c.textSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Spacer(Modifier.height(2.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = last?.let { if (it.fromMe) stringResource(R.string.chat_you, it.text) else it.text }.orEmpty(),
                    style = HomieText.body,
                    fontWeight = if (unread) FontWeight.SemiBold else FontWeight.Normal,
                    color = if (unread) c.ink else c.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                if (unread) {
                    Spacer(Modifier.width(8.dp))
                    Box(Modifier.size(10.dp).clip(CircleShape).background(c.accent))
                }
            }
        }
    }
}
