package com.example.homie.ui.search

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.homie.R
import com.example.homie.domain.BudgetRange
import com.example.homie.domain.DepositLimit
import com.example.homie.domain.LivesWith
import com.example.homie.domain.Need
import com.example.homie.domain.Operation
import com.example.homie.domain.SpanishFormat
import com.example.homie.domain.Zone
import com.example.homie.ui.HomieViewModel
import com.example.homie.ui.Route
import com.example.homie.ui.components.BudgetSlider
import com.example.homie.ui.components.DashedAddChip
import com.example.homie.ui.components.PrimaryButton
import com.example.homie.ui.components.SegmentedControl
import com.example.homie.ui.components.SelectChip
import com.example.homie.ui.monthName
import com.example.homie.ui.theme.HomieText
import com.example.homie.ui.theme.HomieTheme

/**
 * Mockup 1: «Hola, Laura». El usuario dice qué necesita y el botón inferior cuenta EN DIRECTO cuántas viviendas
 * encajan («Ver las 23 viviendas que encajan»). Todo se guarda al momento en el perfil.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RequirementsScreen(vm: HomieViewModel) {
    val c = HomieTheme.colors
    val req = vm.requirements
    val range = BudgetRange.forOperation(req.operation)
    val count = vm.matches.size
    var showZones by rememberSaveable { mutableStateOf(false) }

    Box(Modifier.fillMaxSize()) {
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .statusBarsPadding()
                .padding(horizontal = 24.dp),
        ) {
            Spacer(Modifier.height(18.dp))
            Row(verticalAlignment = Alignment.Bottom) {
                Image(
                    painter = painterResource(R.drawable.homie_mascot),
                    contentDescription = null,
                    modifier = Modifier.height(70.dp),
                )
                Spacer(Modifier.width(10.dp))
                Text(
                    text = stringResource(R.string.req_hello, vm.userName),
                    style = HomieText.display,
                    color = c.ink,
                    modifier = Modifier.padding(bottom = 6.dp).semantics { heading() },
                )
            }
            Spacer(Modifier.height(6.dp))
            Text(stringResource(R.string.req_intro), style = HomieText.bodyLarge, color = c.textSecondary)

            Spacer(Modifier.height(22.dp))
            SegmentedControl(
                options = listOf(stringResource(R.string.req_rent), stringResource(R.string.req_buy)),
                selectedIndex = if (req.operation == Operation.RENT) 0 else 1,
                onSelect = { vm.setOperation(if (it == 0) Operation.RENT else Operation.BUY) },
            )

            // ¿Dónde quieres vivir? — siempre se ven las tres zonas del mockup y, además, las que hayas añadido.
            Section(stringResource(R.string.req_where)) {
                val visible = Zone.entries.filter { it in Zone.featured || it in req.zones }
                ChipRow {
                    visible.forEach { zone ->
                        SelectChip(zone.label, selected = zone in req.zones, onClick = { vm.toggleZone(zone) })
                    }
                    DashedAddChip(stringResource(R.string.req_add_zone), onClick = { showZones = true })
                }
            }

            Section(stringResource(R.string.req_budget)) {
                val budgetText = if (req.operation == Operation.RENT) {
                    stringResource(R.string.req_budget_month, SpanishFormat.euros(req.maxBudget))
                } else {
                    SpanishFormat.euros(req.maxBudget)
                }
                Text(budgetText, style = HomieText.priceLarge.copy(fontSize = HomieText.price.fontSize), color = c.ink)
                Spacer(Modifier.height(6.dp))
                BudgetSlider(
                    value = req.maxBudget,
                    range = range,
                    onValueChange = vm::setBudget,
                    label = stringResource(R.string.cd_budget_slider),
                    valueText = budgetText,
                )
                Row(Modifier.fillMaxWidth()) {
                    Text(SpanishFormat.euros(range.min), style = HomieText.bodySmall, color = c.textSecondary, modifier = Modifier.weight(1f))
                    Text(SpanishFormat.euros(range.max), style = HomieText.bodySmall, color = c.textSecondary)
                }
            }

            Section(stringResource(R.string.req_lives_with)) {
                ChipRow {
                    listOf(
                        LivesWith.DOG to R.string.companion_dog,
                        LivesWith.CAT to R.string.companion_cat,
                        LivesWith.KIDS to R.string.companion_kids,
                    ).forEach { (v, label) ->
                        SelectChip(stringResource(label), selected = v in req.livesWith, onClick = { vm.toggleLivesWith(v) })
                    }
                }
            }

            Section(stringResource(R.string.req_need)) {
                ChipRow {
                    listOf(
                        Need.ELEVATOR to R.string.need_elevator,
                        Need.GROUND_FLOOR to R.string.need_ground,
                        Need.ADAPTED_BATH to R.string.need_bath,
                    ).forEach { (v, label) ->
                        SelectChip(stringResource(label), selected = v in req.needs, onClick = { vm.toggleNeed(v) })
                    }
                }
            }

            // La fianza solo tiene sentido al alquilar.
            if (req.operation == Operation.RENT) {
                Section(stringResource(R.string.req_deposit)) {
                    ChipRow {
                        listOf(
                            DepositLimit.ONE to R.string.deposit_one,
                            DepositLimit.TWO to R.string.deposit_two,
                            DepositLimit.MORE to R.string.deposit_more,
                        ).forEach { (v, label) ->
                            SelectChip(stringResource(label), selected = req.deposit == v, onClick = { vm.setDeposit(v) }, single = true)
                        }
                    }
                }
            }

            Section(stringResource(R.string.req_move_in)) {
                ChipRow {
                    vm.moveInOptions.forEach { date ->
                        SelectChip(
                            text = date?.let { monthName(it) } ?: stringResource(R.string.move_asap),
                            selected = req.moveIn == date,
                            onClick = { vm.setMoveIn(date) },
                            single = true,
                        )
                    }
                }
            }

            // Hueco para que el botón fijo no tape el último chip.
            Spacer(Modifier.height(112.dp))
        }

        // Botón fijo abajo, sobre un degradado blanco (como en el mockup, siempre a mano).
        Box(
            Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(Brush.verticalGradient(0f to c.background.copy(alpha = 0f), 0.3f to c.background))
                .padding(start = 24.dp, end = 24.dp, top = 28.dp, bottom = 14.dp),
        ) {
            PrimaryButton(
                text = if (count == 0) stringResource(R.string.req_cta_none) else pluralStringResource(R.plurals.req_cta, count, count),
                onClick = { vm.open(Route.Results) },
            )
        }
    }

    if (showZones) {
        ZonesDialog(selected = req.zones, onToggle = vm::toggleZone, onDismiss = { showZones = false })
    }
}

@Composable
private fun Section(title: String, content: @Composable () -> Unit) {
    val c = HomieTheme.colors
    Spacer(Modifier.height(24.dp))
    Text(title, style = HomieText.sectionLabel, color = c.ink, modifier = Modifier.semantics { heading() })
    Spacer(Modifier.height(12.dp))
    content()
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ChipRow(content: @Composable () -> Unit) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) { content() }
}
