package com.example.homie.data

import org.json.JSONArray
import org.json.JSONObject

/** Un mensaje del chat dentro de la app (el contacto no depende del teléfono, apartado 2.3). */
data class ChatMessage(
    val fromMe: Boolean,
    val text: String,
    val epochMillis: Long,
)

/** Conversación con el anunciante de UNA vivienda (por eso su id es el de la vivienda). */
data class Conversation(
    val listingId: String,
    val contactName: String,
    val messages: List<ChatMessage>,
    val unread: Int = 0,
) {
    val last: ChatMessage? get() = messages.lastOrNull()
}

/** Conversión a JSON para guardar las conversaciones en SharedPreferences. */
internal object ChatJson {

    fun encode(conversations: List<Conversation>): String = JSONArray().apply {
        conversations.forEach { c ->
            put(
                JSONObject()
                    .put("listingId", c.listingId)
                    .put("contactName", c.contactName)
                    .put("unread", c.unread)
                    .put(
                        "messages",
                        JSONArray().apply {
                            c.messages.forEach { m ->
                                put(JSONObject().put("me", m.fromMe).put("text", m.text).put("at", m.epochMillis))
                            }
                        },
                    ),
            )
        }
    }.toString()

    fun decode(json: String): List<Conversation> {
        val array = JSONArray(json)
        return (0 until array.length()).map { i ->
            val o = array.getJSONObject(i)
            val msgs = o.getJSONArray("messages")
            Conversation(
                listingId = o.getString("listingId"),
                contactName = o.getString("contactName"),
                unread = o.optInt("unread", 0),
                messages = (0 until msgs.length()).map { j ->
                    val m = msgs.getJSONObject(j)
                    ChatMessage(fromMe = m.getBoolean("me"), text = m.getString("text"), epochMillis = m.getLong("at"))
                },
            )
        }
    }
}
