package com.example.gamerchatapp.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.gamerchatapp.model.Message
import com.example.gamerchatapp.network.ApiService
import com.example.gamerchatapp.network.WebSocketService
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(navController: NavController, roomId: String, walletAddress: String) {
    val messages = remember { mutableStateListOf<Message>() }
    var text by remember { mutableStateOf("") }
    val coroutineScope = rememberCoroutineScope()
    val listState = rememberLazyListState()
    val webSocketService = remember { WebSocketService() }

    // Effect for fetching initial messages and managing websocket connection
    LaunchedEffect(roomId) {
        // Fetch history
        coroutineScope.launch {
            try {
                messages.addAll(ApiService.getMessages(roomId))
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        // Connect to WebSocket and listen for new messages
        coroutineScope.launch {
            webSocketService.connect(roomId)
            webSocketService.observeMessages().collectLatest { message ->
                messages.add(message)
            }
        }
    }

    // Clean up the connection when the composable is disposed
    DisposableEffect(roomId) {
        onDispose {
            coroutineScope.launch {
                webSocketService.disconnect()
            }
        }
    }

    // Scroll to bottom when a new message arrives
    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Room: $roomId") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        bottomBar = {
            Row(
                modifier = Modifier.padding(8.dp).fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    modifier = Modifier.weight(1f),
                    placeholder = { Text("Enter message...") }
                )
                Spacer(modifier = Modifier.width(8.dp))
                Button(onClick = {
                    if (text.isNotBlank()) {
                        coroutineScope.launch {
                            try {
                                ApiService.sendMessage(roomId, walletAddress, text)
                                text = ""
                            } catch (e: Exception) {
                                e.printStackTrace()
                            }
                        }
                    }
                }) {
                    Text("Send")
                }
            }
        }
    ) { padding ->
        LazyColumn(
            state = listState,
            modifier = Modifier.padding(padding).fillMaxSize(),
            contentPadding = PaddingValues(8.dp)
        ) {
            items(messages) { message ->
                // Simple message layout, could be improved
                Column(modifier = Modifier.padding(vertical = 4.dp)) {
                    Text(
                        text = "User: ${message.userWalletAddress.take(6)}...",
                        style = MaterialTheme.typography.labelSmall
                    )
                    Text(
                        text = message.text,
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }
        }
    }
}
