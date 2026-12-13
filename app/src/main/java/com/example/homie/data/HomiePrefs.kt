package com.example.homie.data

import android.content.Context
import androidx.core.content.edit
import com.example.homie.domain.BudgetRange
import com.example.homie.domain.LivesWith
import com.example.homie.domain.DepositLimit
import com.example.homie.domain.Need
import com.example.homie.domain.Operation
import com.example.homie.domain.Requirements
import com.example.homie.domain.Zone
import java.time.LocalDate

/**
 * Lo que la app recuerda entre sesiones (todo en el propio móvil, privacidad desde el diseño):
 * nombre, requisitos, favoritos, conversaciones y plan.
 */
class HomiePrefs(context: Context) {

    private val prefs = context.getSharedPreferences("homie", Context.MODE_PRIVATE)

    var userName: String
        get() = prefs.getString(KEY_NAME, null) ?: DEFAULT_NAME
        set(value) = prefs.edit { putString(KEY_NAME, value) }

    var premium: Boolean
        get() = prefs.getBoolean(KEY_PREMIUM, false)
        set(value) = prefs.edit { putBoolean(KEY_PREMIUM, value) }

    var alerts: Boolean
        get() = prefs.getBoolean(KEY_ALERTS, true)
        set(value) = prefs.edit { putBoolean(KEY_ALERTS, value) }

    var favorites: Set<String>
        get() = prefs.getStringSet(KEY_FAVORITES, null)?.toSet() ?: emptySet()
        set(value) = prefs.edit { putStringSet(KEY_FAVORITES, value) }

    /** null la primera vez (se siembra la conversación de ejemplo). */
    var conversations: List<Conversation>?
        get() = prefs.getString(KEY_CHATS, null)?.let { runCatching { ChatJson.decode(it) }.getOrNull() }
        set(value) = prefs.edit { putString(KEY_CHATS, value?.let(ChatJson::encode)) }

    fun loadRequirements(): Requirements? {
        if (!prefs.contains(KEY_OPERATION)) return null
        return runCatching {
            val operation = Operation.valueOf(prefs.getString(KEY_OPERATION, null)!!)
            Requirements(
                operation = operation,
                zones = prefs.getString(KEY_ZONES, "")!!.csv().map(Zone::valueOf),
                maxBudget = BudgetRange.forOperation(operation).clamp(prefs.getInt(KEY_BUDGET, 0)),
                livesWith = prefs.getString(KEY_COMPANIONS, "")!!.csv().map(LivesWith::valueOf).toSet(),
                needs = prefs.getString(KEY_NEEDS, "")!!.csv().map(Need::valueOf).toSet(),
                deposit = DepositLimit.valueOf(prefs.getString(KEY_DEPOSIT, DepositLimit.ONE.name)!!),
                moveIn = prefs.getString(KEY_MOVE_IN, null)?.let(LocalDate::parse),
            )
        }.getOrNull()
    }

    fun saveRequirements(r: Requirements) = prefs.edit {
        putString(KEY_OPERATION, r.operation.name)
        putString(KEY_ZONES, r.zones.joinToString(",") { it.name })
        putInt(KEY_BUDGET, r.maxBudget)
        putString(KEY_COMPANIONS, r.livesWith.joinToString(",") { it.name })
        putString(KEY_NEEDS, r.needs.joinToString(",") { it.name })
        putString(KEY_DEPOSIT, r.deposit.name)
        putString(KEY_MOVE_IN, r.moveIn?.toString())
    }

    fun clear() = prefs.edit { clear() }

    private fun String.csv() = split(',').filter { it.isNotBlank() }

    companion object {
        /** La usuaria de los mockups. */
        const val DEFAULT_NAME = "Laura"

        private const val KEY_NAME = "name"
        private const val KEY_PREMIUM = "premium"
        private const val KEY_ALERTS = "alerts"
        private const val KEY_FAVORITES = "favorites"
        private const val KEY_CHATS = "chats"
        private const val KEY_OPERATION = "req_operation"
        private const val KEY_ZONES = "req_zones"
        private const val KEY_BUDGET = "req_budget"
        private const val KEY_COMPANIONS = "req_livesWith"
        private const val KEY_NEEDS = "req_needs"
        private const val KEY_DEPOSIT = "req_deposit"
        private const val KEY_MOVE_IN = "req_move_in"
    }
}
