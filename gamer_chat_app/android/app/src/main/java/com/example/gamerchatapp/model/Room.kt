package com.example.gamerchatapp.model

import kotlinx.serialization.Serializable

@Serializable
data class Room(
    val id: String,
    val name: String,
    val isPrivate: Boolean? = null, // Optional fields from the full backend model
    val joinCode: String? = null
)
