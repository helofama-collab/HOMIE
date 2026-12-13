package com.example.homie.ui.saved

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.homie.R
import com.example.homie.ui.HomieTab
import com.example.homie.ui.HomieViewModel
import com.example.homie.ui.Route
import com.example.homie.ui.components.EmptyState
import com.example.homie.ui.components.ListingCard
import com.example.homie.ui.components.PrimaryButton
import com.example.homie.ui.theme.HomieText
import com.example.homie.ui.theme.HomieTheme

/**
 * Favoritos («Guardadas», servicio adicional del apartado 4.1). Las que encajan van primero, por afinidad;
 * las que ya no encajan con los requisitos actuales se marcan como tal, pero no se borran.
 */
@Composable
fun SavedScreen(vm: HomieViewModel) {
    val c = HomieTheme.colors
    val saved = vm.favorites.mapNotNull { vm.listing(it) }
        .sortedWith(compareByDescending<com.example.homie.domain.Listing> { vm.matchFor(it.id)?.score ?: -1 }.thenBy { it.price })

    Column(Modifier.fillMaxSize().statusBarsPadding()) {
        Text(
            stringResource(R.string.saved_title),
            style = HomieText.display,
            color = c.ink,
            modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 18.dp, bottom = 16.dp).semantics { heading() },
        )
        if (saved.isEmpty()) {
            Box(Modifier.fillMaxSize().verticalScroll(rememberScrollState()), contentAlignment = Alignment.Center) {
                EmptyState(
                    title = stringResource(R.string.saved_empty_title),
                    body = stringResource(R.string.saved_empty_body),
                    modifier = Modifier.padding(vertical = 24.dp),
                ) {
                    PrimaryButton(stringResource(R.string.saved_go_search), onClick = { vm.selectTab(HomieTab.SEARCH) })
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(start = 24.dp, end = 24.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                items(saved, key = { it.id }) { l ->
                    ListingCard(
                        listing = l,
                        score = vm.matchFor(l.id)?.score,
                        saved = true,
                        onToggleSaved = { vm.toggleFavorite(l.id) },
                        onClick = { vm.open(Route.Detail(l.id)) },
                    )
                }
            }
        }
    }
}
