package com.example.homie.ui

import android.app.Application
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.homie.R
import com.example.homie.data.ChatMessage
import com.example.homie.data.Conversation
import com.example.homie.data.HomiePrefs
import com.example.homie.data.SampleListings
import com.example.homie.domain.BudgetRange
import com.example.homie.domain.DepositLimit
import com.example.homie.domain.LivesWith
import com.example.homie.domain.Listing
import com.example.homie.domain.Match
import com.example.homie.domain.Matcher
import com.example.homie.domain.Need
import com.example.homie.domain.Operation
import com.example.homie.domain.Requirements
import com.example.homie.domain.Zone
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.LocalDate

/**
 * Estado de toda la app: requisitos, resultados del matching, favoritos, chat, plan y navegación.
 *
 * Es un ViewModel para que sobreviva a los cambios de configuración (modo oscuro, tamaño de letra...).
 * Usa estado de Compose (`mutableStateOf`), así que la interfaz se redibuja sola cuando algo cambia.
 * Lo que debe durar entre sesiones se guarda en [HomiePrefs].
 */
class HomieViewModel(app: Application) : AndroidViewModel(app) {

    private val prefs = HomiePrefs(app)

    val today: LocalDate = LocalDate.now()
    private val defaultMoveIn = Matcher.defaultMoveIn(today)

    /** Todas las viviendas (de ejemplo: aún no hay servidor). */
    val listings: List<Listing> = SampleListings.all(defaultMoveIn)
    private val listingsById = listings.associateBy { it.id }
    fun listing(id: String): Listing? = listingsById[id]

    // ── Perfil ──────────────────────────────────────────────────────────────────────────────────────────────
    var userName by mutableStateOf(prefs.userName)
        private set
    var premium by mutableStateOf(prefs.premium)
        private set
    var alerts by mutableStateOf(prefs.alerts)
        private set

    fun changeName(name: String) {
        val clean = name.trim().take(30)
        if (clean.isEmpty()) return
        userName = clean
        prefs.userName = clean
    }

    fun changePremium(value: Boolean) {
        premium = value
        prefs.premium = value
    }

    fun changeAlerts(value: Boolean) {
        alerts = value
        prefs.alerts = value
    }

    // ── Requisitos y matching ───────────────────────────────────────────────────────────────────────────────

    /** Opciones de «¿Cuándo quieres entrar?»: lo antes posible y el día 1 de los tres meses siguientes. */
    val moveInOptions: List<LocalDate?> = listOf(null) + (1L..3L).map { today.withDayOfMonth(1).plusMonths(it) }

    var requirements by mutableStateOf(loadRequirements())
        private set

    /** Las viviendas que encajan, ordenadas por afinidad. Se recalcula sola al cambiar un requisito. */
    val matches: List<Match> by derivedStateOf { Matcher.match(listings, requirements, today) }
    private val matchesById by derivedStateOf { matches.associateBy { it.listing.id } }
    fun matchFor(id: String): Match? = matchesById[id]

    /** Si no encaja nada, el presupuesto con el que encajaría alguna vivienda. */
    val budgetSuggestion: Int? by derivedStateOf {
        if (matches.isEmpty()) Matcher.budgetSuggestion(listings, requirements) else null
    }

    /** Presupuesto elegido para cada operación (al cambiar Alquilar ↔ Comprar no se pierde). */
    private val budgets = mutableMapOf(requirements.operation to requirements.maxBudget)

    private fun loadRequirements(): Requirements {
        val saved = prefs.loadRequirements() ?: return Requirements(moveIn = defaultMoveIn)
        // Una fecha que ya pasó deja de estar entre las opciones: pasa a «lo antes posible».
        return if (saved.moveIn != null && saved.moveIn !in moveInOptions) saved.copy(moveIn = null) else saved
    }

    private fun update(transform: (Requirements) -> Requirements) {
        requirements = transform(requirements)
        budgets[requirements.operation] = requirements.maxBudget
        prefs.saveRequirements(requirements)
    }

    fun setOperation(operation: Operation) = update {
        if (it.operation == operation) it
        else it.copy(operation = operation, maxBudget = budgets[operation] ?: BudgetRange.forOperation(operation).default)
    }

    fun toggleZone(zone: Zone) = update { if (zone in it.zones) it.copy(zones = it.zones - zone) else it.copy(zones = it.zones + zone) }
    fun setZones(zones: List<Zone>) = update { it.copy(zones = zones) }
    fun setBudget(value: Int) = update { it.copy(maxBudget = BudgetRange.forOperation(it.operation).clamp(value)) }
    fun toggleLivesWith(v: LivesWith) = update { it.copy(livesWith = it.livesWith.toggle(v)) }
    fun toggleNeed(v: Need) = update { it.copy(needs = it.needs.toggle(v)) }
    fun setDeposit(v: DepositLimit) = update { it.copy(deposit = v) }
    fun setMoveIn(v: LocalDate?) = update { it.copy(moveIn = v) }

    private fun <T> Set<T>.toggle(v: T) = if (v in this) this - v else this + v

    // ── Favoritos ───────────────────────────────────────────────────────────────────────────────────────────
    var favorites by mutableStateOf(prefs.favorites)
        private set

    fun toggleFavorite(id: String) {
        favorites = if (id in favorites) favorites - id else favorites + id
        prefs.favorites = favorites
    }

    // ── Vista de resultados: lista o mapa ───────────────────────────────────────────────────────────────────
    var showMap by mutableStateOf(false)

    // ── Chat ────────────────────────────────────────────────────────────────────────────────────────────────
    var conversations by mutableStateOf(prefs.conversations ?: seedConversations())
        private set

    /** Vivienda cuyo anunciante está «escribiendo…» ahora mismo. */
    var typingIn by mutableStateOf<String?>(null)
        private set

    val unreadTotal: Int by derivedStateOf { conversations.sumOf { it.unread } }

    fun conversation(listingId: String): Conversation? = conversations.firstOrNull { it.listingId == listingId }

    private fun seedConversations(): List<Conversation> {
        val agency = listing("gc-jinamar-1") ?: return emptyList()
        return listOf(
            Conversation(
                listingId = agency.id,
                contactName = agency.contactName,
                messages = listOf(
                    ChatMessage(
                        fromMe = false,
                        text = getApplication<Application>().getString(R.string.chat_seed_agency),
                        epochMillis = System.currentTimeMillis() - 2 * 60 * 60 * 1000,
                    ),
                ),
                unread = 1,
            ),
        )
    }

    private fun saveConversations(list: List<Conversation>) {
        conversations = list
        prefs.conversations = list
    }

    private fun editConversation(listingId: String, edit: (Conversation) -> Conversation) {
        saveConversations(conversations.map { if (it.listingId == listingId) edit(it) else it })
    }

    fun send(listingId: String, text: String) {
        val clean = text.trim()
        if (clean.isEmpty()) return
        val listing = listing(listingId) ?: return
        if (conversation(listingId) == null) {
            saveConversations(listOf(Conversation(listingId, listing.contactName, emptyList())) + conversations)
        }
        editConversation(listingId) { it.copy(messages = it.messages + ChatMessage(true, clean, System.currentTimeMillis())) }
        // Prototipo: el anunciante «contesta» solo al cabo de un momento.
        viewModelScope.launch {
            typingIn = listingId
            delay(1_800)
            typingIn = null
            val app = getApplication<Application>()
            editConversation(listingId) { c ->
                val firstReply = c.messages.none { !it.fromMe && it.epochMillis > (c.messages.firstOrNull { m -> m.fromMe }?.epochMillis ?: 0) }
                val reply = if (firstReply) app.getString(R.string.chat_reply_first, userName) else app.getString(R.string.chat_reply_next)
                val viewing = current == Route.Chat(listingId)
                c.copy(
                    messages = c.messages + ChatMessage(false, reply, System.currentTimeMillis()),
                    unread = if (viewing) 0 else c.unread + 1,
                )
            }
        }
    }

    fun markRead(listingId: String) {
        if ((conversation(listingId)?.unread ?: 0) > 0) editConversation(listingId) { it.copy(unread = 0) }
    }

    // ── Navegación ──────────────────────────────────────────────────────────────────────────────────────────
    var tab by mutableStateOf(HomieTab.SEARCH)
        private set
    private var stacks by mutableStateOf(HomieTab.entries.associateWith { listOf(it.root) })

    val current: Route get() = stacks.getValue(tab).last()

    /** ¿Atrás hace algo dentro de la app? (si no, sale de la app como siempre en Android). */
    val canGoBack: Boolean get() = stacks.getValue(tab).size > 1 || tab != HomieTab.SEARCH

    fun selectTab(newTab: HomieTab) {
        // Tocar la pestaña en la que ya estás vuelve a su pantalla principal.
        if (newTab == tab) stacks = stacks + (tab to listOf(tab.root)) else tab = newTab
        if (current is Route.Chat) markRead((current as Route.Chat).listingId)
    }

    fun open(route: Route) {
        stacks = stacks + (tab to stacks.getValue(tab) + route)
        if (route is Route.Chat) markRead(route.listingId)
    }

    fun back() {
        val stack = stacks.getValue(tab)
        if (stack.size > 1) stacks = stacks + (tab to stack.dropLast(1))
        else if (tab != HomieTab.SEARCH) tab = HomieTab.SEARCH
    }

    /** «Cambiar requisitos» desde los resultados, el perfil o el aviso de «no encaja nada». */
    fun editRequirements() {
        tab = HomieTab.SEARCH
        stacks = stacks + (HomieTab.SEARCH to listOf(Route.Requirements))
    }

    fun goToSearchResults() {
        tab = HomieTab.SEARCH
        stacks = stacks + (HomieTab.SEARCH to listOf(Route.Requirements, Route.Results))
    }

    // ── Demo ────────────────────────────────────────────────────────────────────────────────────────────────
    fun resetDemo() {
        prefs.clear()
        userName = prefs.userName
        premium = prefs.premium
        alerts = prefs.alerts
        requirements = Requirements(moveIn = defaultMoveIn)
        budgets.clear()
        budgets[requirements.operation] = requirements.maxBudget
        favorites = emptySet()
        saveConversations(seedConversations())
        showMap = false
        tab = HomieTab.SEARCH
        stacks = HomieTab.entries.associateWith { listOf(it.root) }
    }
}
