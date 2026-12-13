package com.example.homie.ui.results

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.homie.R
import com.example.homie.domain.SpanishFormat
import com.example.homie.ui.HomieViewModel
import com.example.homie.ui.Route
import com.example.homie.ui.components.EmptyState
import com.example.homie.ui.components.ListingCard
import com.example.homie.ui.components.OutlineButton
import com.example.homie.ui.components.PrimaryButton
import com.example.homie.ui.components.SquareIconButton
import com.example.homie.ui.components.SummaryChip
import com.example.homie.ui.requirementChips
import com.example.homie.ui.theme.HomieText
import com.example.homie.ui.theme.HomieTheme

/**
 * Mockup 2: «23 viviendas encajan contigo». Solo aparecen las compatibles, ordenadas por afinidad.
 * Arriba, el resumen de requisitos (tocar uno vuelve al formulario), el botón de mapa y el de filtros.
 */
@Composable
fun ResultsScreen(vm: HomieViewModel) {
    val c = HomieTheme.colors
    val matches = vm.matches
    val chips = requirementChips(vm.requirements)

    Column(Modifier.fillMaxSize().statusBarsPadding()) {
        Row(
            Modifier.fillMaxWidth().padding(start = 24.dp, end = 20.dp, top = 18.dp),
            verticalAlignment = Alignment.Top,
        ) {
            Text(
                text = if (matches.isEmpty()) stringResource(R.string.results_none_title)
                else pluralStringResource(R.plurals.results_title, matches.size, matches.size),
                style = HomieText.display,
                color = c.ink,
                modifier = Modifier.weight(1f).semantics { heading() },
            )
            Spacer(Modifier.width(12.dp))
            if (matches.isNotEmpty()) {
                SquareIconButton(
                    icon = if (vm.showMap) R.drawable.ic_list else R.drawable.ic_map,
                    contentDescription = stringResource(if (vm.showMap) R.string.cd_list else R.string.cd_map),
                    onClick = { vm.showMap = !vm.showMap },
                )
                Spacer(Modifier.width(10.dp))
            }
            SquareIconButton(
                icon = R.drawable.ic_tune,
                contentDescription = stringResource(R.string.cd_filters),
                onClick = vm::editRequirements,
            )
        }

        Spacer(Modifier.height(16.dp))
        LazyRow(
            contentPadding = PaddingValues(horizontal = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            items(chips) { SummaryChip(it, onClick = vm::editRequirements) }
        }
        Spacer(Modifier.height(16.dp))

        when {
            matches.isEmpty() -> NoResults(vm)
            vm.showMap -> ResultsMap(
                matches = matches,
                onOpen = { vm.open(Route.Detail(it)) },
                modifier = Modifier.weight(1f),
            )
            else -> LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(start = 24.dp, end = 24.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                items(matches, key = { it.listing.id }) { m ->
                    ListingCard(
                        listing = m.listing,
                        score = m.score,
                        saved = m.listing.id in vm.favorites,
                        onToggleSaved = { vm.toggleFavorite(m.listing.id) },
                        onClick = { vm.open(Route.Detail(m.listing.id)) },
                    )
                }
            }
        }
    }
}

/** Ninguna vivienda encaja: Homie no rellena con pisos que no sirven; propone qué cambiar. */
@Composable
private fun NoResults(vm: HomieViewModel) {
    Box(Modifier.fillMaxSize().verticalScroll(rememberScrollState()), contentAlignment = Alignment.TopCenter) {
        EmptyState(
            title = stringResource(R.string.results_none_title),
            body = stringResource(R.string.results_none_body),
            modifier = Modifier.padding(top = 24.dp, bottom = 24.dp),
        ) {
            Column {
                vm.budgetSuggestion?.let { budget ->
                    PrimaryButton(
                        text = stringResource(R.string.results_raise_budget, SpanishFormat.euros(budget)),
                        onClick = { vm.setBudget(budget) },
                    )
                    Spacer(Modifier.height(12.dp))
                }
                OutlineButton(stringResource(R.string.results_edit), onClick = vm::editRequirements, modifier = Modifier.fillMaxWidth())
            }
        }
    }
}
