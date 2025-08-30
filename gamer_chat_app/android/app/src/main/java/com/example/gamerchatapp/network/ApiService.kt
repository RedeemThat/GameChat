package com.example.gamerchatapp.network

import com.example.gamerchatapp.model.Message
import com.example.gamerchatapp.model.NewMessage
import com.example.gamerchatapp.model.Room
import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.engine.android.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.plugins.logging.*
import io.ktor.client.request.*
import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.serialization.json.Json

object ApiService {

    // In a real app, this would be in a config file.
    // Using 10.0.2.2 for the Android emulator to connect to localhost.
    private const val BASE_URL = "http://10.0.2.2:3000/api"

    val client = HttpClient(Android) {
        install(Logging) {
            level = LogLevel.ALL
        }
        install(ContentNegotiation) {
            json(Json {
                prettyPrint = true
                isLenient = true
                ignoreUnknownKeys = true
            })
        }
    }

    suspend fun getPublicRooms(): List<Room> {
        return client.get("$BASE_URL/rooms").body()
    }

    suspend fun getMessages(roomId: String): List<Message> {
        return client.get("$BASE_URL/rooms/$roomId/messages").body()
    }

    suspend fun sendMessage(roomId: String, userWallet: String, text: String) {
        client.post("$BASE_URL/rooms/$roomId/messages") {
            contentType(ContentType.Application.Json)
            setBody(NewMessage(userWalletAddress = userWallet, text = text))
        }
    }
}
