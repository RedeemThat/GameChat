package com.example.gamerchatapp.model

import kotlinx.serialization.Serializable

@Serializable
data class Message(
    val id: String,
    val roomId: String,
    val userWalletAddress: String,
    val text: String,
    val timestamp: String // Representing timestamp as String for simplicity
)

// We also need a model for sending a message, which doesn't have all the fields
@Serializable
data class NewMessage(
    val userWalletAddress: String,
    val text: String
)
