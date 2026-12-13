package com.example.homie.ui.messages

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.clickable
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.homie.R
import com.example.homie.data.ChatMessage
import com.example.homie.ui.HomieViewModel
import com.example.homie.ui.Route
import com.example.homie.ui.components.Avatar
import com.example.homie.ui.components.HomieIcon
import com.example.homie.ui.components.ListingRow
import com.example.homie.ui.components.RoundIconButton
import com.example.homie.ui.contactLine
import com.example.homie.ui.contactShortName
import com.example.homie.ui.theme.HomieText
import com.example.homie.ui.theme.HomieTheme

/**
 * Chat con el anunciante de una vivienda. La primera vez viene con un borrador ya escrito
 * («Hola, Carmen. Me interesa la vivienda de Guanarteme…») que el usuario puede cambiar antes de enviarlo.
 * En el prototipo el anunciante contesta solo al cabo de un momento.
 */
@Composable
fun ChatScreen(vm: HomieViewModel, listingId: String) {
    val listing = vm.listing(listingId)
    if (listing == null) {
        LaunchedEffect(Unit) { vm.back() }
        return
    }
    val c = HomieTheme.colors
    val conversation = vm.conversation(listingId)
    val messages = conversation?.messages.orEmpty()
    val draftText = stringResource(R.string.chat_draft, contactShortName(listing), listing.neighborhood)
    var draft by rememberSaveable(listingId) { mutableStateOf(if (messages.isEmpty()) draftText else "") }
    val listState = rememberLazyListState()
    val typing = vm.typingIn == listingId

    // Mientras la conversación está abierta, lo que llega se da por leído.
    LaunchedEffect(conversation?.unread) { vm.markRead(listingId) }
    LaunchedEffect(messages.size, typing) {
        val last = messages.size + (if (typing) 1 else 0) + 1
        if (last > 0) listState.animateScrollToItem(last - 1)
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(c.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding(),
    ) {
        // Cabecera: volver, avatar, nombre y verificación.
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            RoundIconButton(R.drawable.ic_chevron_left, stringResource(R.string.cd_back), onClick = vm::back, size = 44.dp)
            Spacer(Modifier.width(12.dp))
            Avatar(listing.contactName, size = 44.dp)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(listing.contactName, style = HomieText.bodyStrong, color = c.ink)
                Text(contactLine(listing), style = HomieText.bodySmall, color = c.textSecondary, maxLines = 2)
            }
        }
        HorizontalDivider(color = c.divider)

        LazyColumn(
            state = listState,
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            item(key = "listing") {
                Column {
                    ListingRow(listing, onClick = { vm.open(Route.Detail(listingId)) })
                    Spacer(Modifier.size(12.dp))
                    Row(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(c.tagBlue).padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        HomieIcon(R.drawable.ic_shield, tint = c.onTagBlue, size = 20.dp)
                        Spacer(Modifier.width(10.dp))
                        Text(stringResource(R.string.chat_safety), style = HomieText.bodySmall, color = c.onTagBlue)
                    }
                    Spacer(Modifier.size(8.dp))
                }
            }
            items(messages) { Bubble(it) }
            if (typing) {
                item(key = "typing") {
                    Text(
                        stringResource(R.string.chat_typing),
                        style = HomieText.bodySmall,
                        color = c.textSecondary,
                        modifier = Modifier.padding(start = 6.dp),
                    )
                }
            }
        }

        // Caja de texto y botón de enviar.
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.Bottom,
        ) {
            val hint = stringResource(R.string.chat_hint)
            BasicTextField(
                value = draft,
                onValueChange = { draft = it },
                textStyle = HomieText.bodyLarge.copy(color = c.ink),
                cursorBrush = SolidColor(c.accent),
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                maxLines = 5,
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 52.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(c.sand)
                    .padding(horizontal = 18.dp, vertical = 14.dp)
                    .semantics { contentDescription = hint },
                decorationBox = { inner ->
                    if (draft.isEmpty()) Text(hint, style = HomieText.bodyLarge, color = c.textSecondary)
                    inner()
                },
            )
            Spacer(Modifier.width(10.dp))
            val canSend = draft.isNotBlank()
            Box(
                Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(if (canSend) c.accent else c.track)
                    .clickable(enabled = canSend, role = Role.Button) {
                        vm.send(listingId, draft)
                        draft = ""
                    },
                contentAlignment = Alignment.Center,
            ) {
                HomieIcon(
                    R.drawable.ic_send,
                    tint = if (canSend) c.onAccent else c.textSecondary,
                    contentDescription = stringResource(R.string.cd_send),
                )
            }
        }
    }
}

@Composable
private fun Bubble(m: ChatMessage) {
    val c = HomieTheme.colors
    val shape = if (m.fromMe) {
        RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp, bottomStart = 20.dp, bottomEnd = 6.dp)
    } else {
        RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp, bottomStart = 6.dp, bottomEnd = 20.dp)
    }
    Column(
        Modifier.fillMaxWidth(),
        horizontalAlignment = if (m.fromMe) Alignment.End else Alignment.Start,
    ) {
        Text(
            text = m.text,
            style = HomieText.bodyLarge,
            color = if (m.fromMe) c.onBubbleMine else c.ink,
            modifier = Modifier
                .widthIn(max = 300.dp)
                .clip(shape)
                .background(if (m.fromMe) c.bubbleMine else c.bubbleTheirs)
                .padding(horizontal = 16.dp, vertical = 11.dp),
        )
        Text(
            timeLabel(m.epochMillis),
            style = HomieText.bodySmall,
            color = c.textSecondary,
            textAlign = if (m.fromMe) TextAlign.End else TextAlign.Start,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
        )
    }
}
