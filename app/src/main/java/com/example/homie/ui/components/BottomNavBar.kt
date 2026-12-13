package com.example.homie.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.homie.R
import com.example.homie.ui.HomieTab
import com.example.homie.ui.theme.HomieText
import com.example.homie.ui.theme.HomieTheme

/**
 * Barra inferior de los mockups: Buscar, Guardadas, Mensajes y Perfil.
 * La pestaña activa va en rojo teja; Mensajes lleva un globo con los mensajes sin leer.
 * Las etiquetas dejan de crecer a partir de 1,3× para que quepan las cuatro en un móvil pequeño.
 */
@Composable
fun BottomNavBar(
    selected: HomieTab,
    unread: Int,
    onSelect: (HomieTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    val c = HomieTheme.colors
    CapFontScale {
        Column(modifier.fillMaxWidth().background(c.card)) {
            HorizontalDivider(color = c.divider)
            Row(
                Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(top = 10.dp, bottom = 8.dp),
            ) {
                HomieTab.entries.forEach { tab ->
                    val isSelected = tab == selected
                    val tint = if (isSelected) c.accent else c.textSecondary
                    val unreadText = if (tab == HomieTab.MESSAGES && unread > 0) {
                        pluralStringResource(R.plurals.cd_unread, unread, unread)
                    } else {
                        null
                    }
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 52.dp)
                            .selectable(selected = isSelected, role = Role.Tab, onClick = { onSelect(tab) })
                            .semantics { if (unreadText != null) stateDescription = unreadText },
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Box {
                            HomieIcon(id = tab.icon, tint = tint, size = 26.dp)
                            if (unreadText != null) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .offset(x = 9.dp, y = (-5).dp)
                                        .size(18.dp)
                                        .clip(CircleShape)
                                        .background(c.accent),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    CapFontScale(1f) {
                                        Text(
                                            text = if (unread > 9) "9+" else unread.toString(),
                                            style = HomieText.navLabel,
                                            fontWeight = FontWeight.Bold,
                                            color = c.onAccent,
                                        )
                                    }
                                }
                            }
                        }
                        Spacer(Modifier.size(5.dp))
                        Text(
                            text = stringResource(tab.label),
                            style = HomieText.navLabel,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = tint,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}
