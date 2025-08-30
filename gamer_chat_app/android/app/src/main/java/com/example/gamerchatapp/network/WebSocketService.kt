package com.example.gamerchatapp.network

import com.example.gamerchatapp.model.Message
import io.ktor.client.*
import io.ktor.client.plugins.websocket.*
import io.ktor.serialization.kotlinx.json.*
import io.ktor.websocket.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.consumeAsFlow
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

class WebSocketService {

    private val client = HttpClient {
        install(WebSockets) {
            contentConverter = KotlinxWebsocketSerializationConverter(Json)
        }
    }

    private var session: DefaultClientWebSocketSession? = null

    suspend fun connect(roomId: String) {
        session = client.webSocketSession(
            method = HttpMethod.Get,
            host = "10.0.2.2",
            port = 3000,
            path = "/"
        )
        // Tell the server which room we are interested in
        session?.send(Frame.Text("""{"type":"join","roomId":"$roomId"}"""))
    }

    fun observeMessages(): Flow<Message> {
        return session?.incoming?.consumeAsFlow()
            ?.filter { it is Frame.Text }
            ?.map {
                val json = (it as Frame.Text).readText()
                // Basic parsing, a real app would use a more robust sealed class structure
                val jsonObject = Json.parseToJsonElement(json).jsonObject
                val type = jsonObject["type"]?.jsonPrimitive?.content
                if (type == "newMessage") {
                    Json.decodeFromJsonElement(Message.serializer(), jsonObject["data"]!!)
                } else {
                    null
                }
            }?.filter { it != null }?.map { it!! } ?: kotlinx.coroutines.flow.emptyFlow()
    }

    suspend fun disconnect() {
        session?.close()
        session = null
    }
}
