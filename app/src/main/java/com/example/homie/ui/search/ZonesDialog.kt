package com.example.homie.ui.search

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.homie.R
import com.example.homie.domain.Island
import com.example.homie.domain.Zone
import com.example.homie.ui.theme.HomieText
import com.example.homie.ui.theme.HomieTheme

/** «+ Zona»: todas las zonas con viviendas, agrupadas por isla. Los cambios se aplican al momento. */
@Composable
fun ZonesDialog(selected: List<Zone>, onToggle: (Zone) -> Unit, onDismiss: () -> Unit) {
    val c = HomieTheme.colors
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.zones_title), style = HomieText.cardTitle, color = c.ink) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                Text(stringResource(R.string.zones_hint), style = HomieText.bodySmall, color = c.textSecondary)
                Island.entries.forEach { island ->
                    Spacer(Modifier.height(14.dp))
                    Text(island.label, style = HomieText.bodyStrong, color = c.ink, modifier = Modifier.semantics { heading() })
                    Zone.entries.filter { it.island == island }.forEach { zone ->
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .toggleable(value = zone in selected, role = Role.Checkbox, onValueChange = { onToggle(zone) })
                                .padding(vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Checkbox(
                                checked = zone in selected,
                                onCheckedChange = null,
                                colors = CheckboxDefaults.colors(checkedColor = c.ink, checkmarkColor = c.onInk),
                            )
                            Spacer(Modifier.width(12.dp))
                            Text(zone.label, style = HomieText.body, color = c.ink)
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.done), style = HomieText.bodyStrong, color = c.accent) }
        },
    )
}
