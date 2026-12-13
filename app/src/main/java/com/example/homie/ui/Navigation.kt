package com.example.homie.ui

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.example.homie.R

/** Las cuatro pestañas de la barra inferior de los mockups. */
enum class HomieTab(@param:StringRes val label: Int, @param:DrawableRes val icon: Int, val root: Route) {
    SEARCH(R.string.tab_search, R.drawable.ic_search, Route.Requirements),
    SAVED(R.string.tab_saved, R.drawable.ic_heart, Route.Saved),
    MESSAGES(R.string.tab_messages, R.drawable.ic_chat, Route.Messages),
    PROFILE(R.string.tab_profile, R.drawable.ic_person, Route.Profile),
}

/**
 * Pantallas de la app. Cada pestaña tiene su propia pila: al cambiar de pestaña y volver,
 * sigues donde lo dejaste (como en las apps de Android modernas).
 *
 * [fullScreen]: la ficha y el chat ocupan toda la pantalla, sin barra inferior (mockup 3).
 */
sealed interface Route {
    val fullScreen: Boolean get() = false
    /** Clave única para guardar el estado (scroll...) de cada pantalla. */
    val key: String

    data object Requirements : Route { override val key = "requirements" }
    data object Results : Route { override val key = "results" }
    data object Saved : Route { override val key = "saved" }
    data object Messages : Route { override val key = "messages" }
    data object Profile : Route { override val key = "profile" }

    data class Detail(val listingId: String) : Route {
        override val fullScreen get() = true
        override val key get() = "detail/$listingId"
    }

    data class Chat(val listingId: String) : Route {
        override val fullScreen get() = true
        override val key get() = "chat/$listingId"
    }
}
