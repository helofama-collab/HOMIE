package com.example.homie.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.Modifier
import com.example.homie.ui.components.BottomNavBar
import com.example.homie.ui.detail.ListingDetailScreen
import com.example.homie.ui.messages.ChatScreen
import com.example.homie.ui.messages.MessagesScreen
import com.example.homie.ui.profile.ProfileScreen
import com.example.homie.ui.results.ResultsScreen
import com.example.homie.ui.saved.SavedScreen
import com.example.homie.ui.search.RequirementsScreen
import com.example.homie.ui.theme.HomieTheme

/**
 * Raíz de la interfaz: la pantalla actual y, debajo, la barra de pestañas (salvo en la ficha y el chat,
 * que ocupan toda la pantalla como en el mockup 3).
 *
 * El estado de cada pantalla (por ejemplo, el scroll de los resultados) se guarda con un
 * SaveableStateHolder: al volver de una ficha, la lista sigue donde estaba.
 */
@Composable
fun HomieApp(vm: HomieViewModel) {
    val c = HomieTheme.colors
    val route = vm.current
    val stateHolder = rememberSaveableStateHolder()

    // Atrás: cierra la pantalla de encima; en la raíz de otra pestaña vuelve a Buscar; en Buscar sale de la app.
    BackHandler(enabled = vm.canGoBack) { vm.back() }

    Column(Modifier.fillMaxSize().background(c.background)) {
        Box(Modifier.weight(1f).fillMaxWidth()) {
            AnimatedContent(
                targetState = route,
                transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(120)) },
                contentKey = { it.key },
                label = "screen",
            ) { r ->
                stateHolder.SaveableStateProvider(r.key) {
                    Screen(r, vm)
                }
            }
        }
        if (!route.fullScreen) {
            BottomNavBar(selected = vm.tab, unread = vm.unreadTotal, onSelect = vm::selectTab)
        }
    }
}

@Composable
private fun Screen(route: Route, vm: HomieViewModel) {
    when (route) {
        Route.Requirements -> RequirementsScreen(vm)
        Route.Results -> ResultsScreen(vm)
        is Route.Detail -> ListingDetailScreen(vm, route.listingId)
        Route.Saved -> SavedScreen(vm)
        Route.Messages -> MessagesScreen(vm)
        is Route.Chat -> ChatScreen(vm, route.listingId)
        Route.Profile -> ProfileScreen(vm)
    }
}
