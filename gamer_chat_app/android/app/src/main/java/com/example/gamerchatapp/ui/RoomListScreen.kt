package com.example.gamerchatapp.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.gamerchatapp.model.Room
import com.example.gamerchatapp.network.ApiService
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RoomListScreen(navController: NavController, walletAddress: String) {
    var rooms by remember { mutableStateOf<List<Room>>(emptyList()) }
    val coroutineScope = rememberCoroutineScope()

    // Fetch rooms when the screen is first composed
    LaunchedEffect(Unit) {
        coroutineScope.launch {
            try {
                rooms = ApiService.getPublicRooms()
            } catch (e: Exception) {
                e.printStackTrace()
                // Handle error
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Chat Rooms") })
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize()) {
            Text(
                text = "Public Rooms",
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.padding(16.dp)
            )
            LazyColumn(modifier = Modifier.weight(1f)) {
                items(rooms) { room ->
                    ListItem(
                        headlineContent = { Text(room.name) },
                        modifier = Modifier.clickable {
                            navController.navigate("chat_screen/${room.id}/$walletAddress")
                        }
                    )
                    Divider()
                }
            }
            // Placeholder for joining private rooms
            // In a real app, this would have a text field and a button
            Row(modifier = Modifier.padding(16.dp)) {
                OutlinedTextField(
                    value = "",
                    onValueChange = {},
                    label = { Text("Enter Join Code") },
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Button(onClick = { /* TODO: Implement join private room */ }) {
                    Text("Join")
                }
            }
        }
    }
}
