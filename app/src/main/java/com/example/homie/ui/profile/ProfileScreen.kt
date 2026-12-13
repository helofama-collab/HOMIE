package com.example.homie.ui.profile

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.homie.R
import com.example.homie.domain.Operation
import com.example.homie.domain.SpanishFormat
import com.example.homie.ui.HomieViewModel
import com.example.homie.ui.components.Avatar
import com.example.homie.ui.components.HomieIcon
import com.example.homie.ui.components.OutlineButton
import com.example.homie.ui.components.PrimaryButton
import com.example.homie.ui.components.Tag
import com.example.homie.ui.components.TagKind
import com.example.homie.ui.requirementChips
import com.example.homie.ui.theme.HomieText
import com.example.homie.ui.theme.HomieTheme

/** Precio del Premium en céntimos (4,99 €/mes con IGIC incluido, apartado 4.2). */
private const val PREMIUM_CENTS = 499

/**
 * Perfil: nombre, plan (básico gratis o Premium), requisitos guardados, avisos,
 * cómo funciona el matching (transparencia, apartado 2.2) y «Sobre Homie».
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileScreen(vm: HomieViewModel) {
    val c = HomieTheme.colors
    var editingName by rememberSaveable { mutableStateOf(false) }
    var showPremium by rememberSaveable { mutableStateOf(false) }
    var confirmReset by rememberSaveable { mutableStateOf(false) }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .statusBarsPadding()
            .padding(horizontal = 24.dp),
    ) {
        Spacer(Modifier.height(18.dp))
        Text(stringResource(R.string.profile_title), style = HomieText.display, color = c.ink, modifier = Modifier.semantics { heading() })
        Spacer(Modifier.height(20.dp))

        // Cabecera con avatar y nombre.
        Row(verticalAlignment = Alignment.CenterVertically) {
            Avatar(vm.userName, size = 68.dp)
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(vm.userName, style = HomieText.cardTitle, color = c.ink)
                    if (vm.premium) {
                        Spacer(Modifier.width(8.dp))
                        HomieIcon(R.drawable.ic_star, tint = c.highlight, size = 20.dp)
                    }
                }
                Text(
                    stringResource(if (vm.requirements.operation == Operation.RENT) R.string.profile_subtitle_rent else R.string.profile_subtitle_buy),
                    style = HomieText.body,
                    color = c.textSecondary,
                )
            }
            val editLabel = stringResource(R.string.profile_edit_name)
            Box(
                Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .clickable(role = Role.Button) { editingName = true }
                    .semantics { contentDescription = editLabel },
                contentAlignment = Alignment.Center,
            ) { HomieIcon(R.drawable.ic_edit, tint = c.ink) }
        }

        Spacer(Modifier.height(22.dp))
        PlanCard(
            premium = vm.premium,
            onGoPremium = { showPremium = true },
            onCancel = { vm.changePremium(false) },
        )

        // Requisitos guardados.
        SectionHeader(stringResource(R.string.profile_criteria)) {
            TextButton(onClick = vm::editRequirements) {
                Text(stringResource(R.string.profile_edit_criteria), style = HomieText.bodyStrong, color = c.accent)
            }
        }
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            requirementChips(vm.requirements).forEach { Tag(it, TagKind.NEUTRAL) }
        }

        // Avisos.
        Spacer(Modifier.height(24.dp))
        Row(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .border(1.5.dp, c.outline, RoundedCornerShape(18.dp))
                .padding(horizontal = 18.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            HomieIcon(R.drawable.ic_bell, tint = c.ink)
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(stringResource(R.string.profile_alerts), style = HomieText.bodyStrong, color = c.ink)
                Text(
                    stringResource(if (vm.premium) R.string.profile_alerts_instant else R.string.profile_alerts_daily),
                    style = HomieText.bodySmall,
                    color = c.textSecondary,
                )
            }
            Switch(
                checked = vm.alerts,
                onCheckedChange = vm::changeAlerts,
                colors = SwitchDefaults.colors(checkedTrackColor = c.accent, checkedThumbColor = Color.White),
            )
        }

        // Matching justo y transparente.
        Spacer(Modifier.height(16.dp))
        Row(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(c.tagBlue)
                .padding(18.dp),
        ) {
            HomieIcon(R.drawable.ic_shield, tint = c.onTagBlue)
            Spacer(Modifier.width(14.dp))
            Column {
                Text(stringResource(R.string.profile_fair_title), style = HomieText.bodyStrong, color = c.onTagBlue)
                Spacer(Modifier.height(4.dp))
                Text(stringResource(R.string.profile_fair_body), style = HomieText.body, color = c.ink)
            }
        }

        // Sobre Homie.
        SectionHeader(stringResource(R.string.profile_about))
        Column(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(c.sand)
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Image(
                painter = painterResource(R.drawable.homie_logo),
                contentDescription = stringResource(R.string.app_name),
                modifier = Modifier.height(130.dp),
            )
            Spacer(Modifier.height(12.dp))
            Text(stringResource(R.string.profile_about_body), style = HomieText.body, color = c.ink, textAlign = TextAlign.Center)
        }

        Spacer(Modifier.height(20.dp))
        OutlineButton(stringResource(R.string.profile_reset), onClick = { confirmReset = true }, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(12.dp))
        Text(
            stringResource(R.string.profile_version, "1.0"),
            style = HomieText.bodySmall,
            color = c.textSecondary,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(24.dp))
    }

    if (editingName) {
        NameDialog(current = vm.userName, onSave = { vm.changeName(it); editingName = false }, onDismiss = { editingName = false })
    }
    if (showPremium) {
        PremiumDialog(onTry = { vm.changePremium(true); showPremium = false }, onDismiss = { showPremium = false })
    }
    if (confirmReset) {
        AlertDialog(
            onDismissRequest = { confirmReset = false },
            title = { Text(stringResource(R.string.profile_reset)) },
            confirmButton = {
                TextButton(onClick = { confirmReset = false; vm.resetDemo() }) { Text(stringResource(R.string.profile_reset)) }
            },
            dismissButton = { TextButton(onClick = { confirmReset = false }) { Text(stringResource(R.string.cancel)) } },
        )
    }
}

@Composable
private fun SectionHeader(title: String, action: (@Composable () -> Unit)? = null) {
    val c = HomieTheme.colors
    Spacer(Modifier.height(26.dp))
    Row(Modifier.fillMaxWidth().height(48.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(title, style = HomieText.cardTitle, color = c.ink, modifier = Modifier.weight(1f).semantics { heading() })
        action?.invoke()
    }
    Spacer(Modifier.height(4.dp))
}

@Composable
private fun PlanCard(premium: Boolean, onGoPremium: () -> Unit, onCancel: () -> Unit) {
    val c = HomieTheme.colors
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(if (premium) c.ink else c.sand)
            .padding(20.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            HomieIcon(R.drawable.ic_star, tint = if (premium) c.highlight else c.ink)
            Spacer(Modifier.width(10.dp))
            Text(
                stringResource(if (premium) R.string.premium_active else R.string.profile_plan_basic),
                style = HomieText.cardTitle,
                color = if (premium) c.onInk else c.ink,
            )
        }
        Spacer(Modifier.height(6.dp))
        Text(
            stringResource(if (premium) R.string.premium_active_body else R.string.profile_plan_basic_body),
            style = HomieText.body,
            color = if (premium) c.onInk else c.textSecondary,
        )
        Spacer(Modifier.height(16.dp))
        if (premium) {
            Text(
                stringResource(R.string.premium_cancel),
                style = HomieText.bodyStrong,
                color = c.highlight,
                modifier = Modifier.clip(RoundedCornerShape(8.dp)).clickable(role = Role.Button, onClick = onCancel).padding(vertical = 8.dp),
            )
        } else {
            PrimaryButton(stringResource(R.string.profile_go_premium, SpanishFormat.eurosWithCents(PREMIUM_CENTS)), onClick = onGoPremium)
        }
    }
}

/** Qué incluye Premium (apartado 4.1, producto ampliado) y prueba gratuita de lanzamiento (apartado 4.2). */
@Composable
private fun PremiumDialog(onTry: () -> Unit, onDismiss: () -> Unit) {
    val c = HomieTheme.colors
    Dialog(onDismissRequest = onDismiss) {
        Column(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(28.dp))
                .background(c.card)
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Image(painterResource(R.drawable.homie_mascot), contentDescription = null, modifier = Modifier.height(96.dp))
            Spacer(Modifier.height(12.dp))
            Text(stringResource(R.string.premium_title), style = HomieText.display, color = c.ink, textAlign = TextAlign.Center)
            Text(
                stringResource(R.string.premium_price, SpanishFormat.eurosWithCents(PREMIUM_CENTS)),
                style = HomieText.body,
                color = c.textSecondary,
            )
            Spacer(Modifier.height(18.dp))
            listOf(R.string.premium_b1, R.string.premium_b2, R.string.premium_b3).forEach { benefit ->
                Row(Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
                    Box(Modifier.size(26.dp).clip(CircleShape).background(c.check), contentAlignment = Alignment.Center) {
                        HomieIcon(R.drawable.ic_check, tint = Color.White, size = 18.dp)
                    }
                    Spacer(Modifier.width(12.dp))
                    Text(stringResource(benefit), style = HomieText.body, color = c.ink)
                }
            }
            Spacer(Modifier.height(20.dp))
            PrimaryButton(stringResource(R.string.premium_try), onClick = onTry)
            Spacer(Modifier.height(10.dp))
            Text(stringResource(R.string.premium_demo_note), style = HomieText.bodySmall, color = c.textSecondary, textAlign = TextAlign.Center)
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel), color = c.ink) }
        }
    }
}

@Composable
private fun NameDialog(current: String, onSave: (String) -> Unit, onDismiss: () -> Unit) {
    var name by rememberSaveable { mutableStateOf(current) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.profile_edit_name)) },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it.take(30) },
                label = { Text(stringResource(R.string.profile_name_label)) },
                singleLine = true,
            )
        },
        confirmButton = { TextButton(onClick = { onSave(name) }, enabled = name.isNotBlank()) { Text(stringResource(R.string.done)) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) } },
    )
}
