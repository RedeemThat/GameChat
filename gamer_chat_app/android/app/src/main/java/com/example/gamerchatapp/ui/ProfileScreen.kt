package com.example.gamerchatapp.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.solana.core.PublicKey
import com.example.gamerchatapp.network.SolanaService
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(walletAddress: String) {
    var ownedEffects by remember { mutableStateOf<List<String>>(emptyList()) }
    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(walletAddress) {
        coroutineScope.launch {
            try {
                ownedEffects = SolanaService.getOwnedEffects(PublicKey(walletAddress))
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("My Profile") })
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Check if the user owns the "Hot Pink Glow" effect
            val hasGlowEffect = ownedEffects.contains("Hot Pink Glow")
            val border = if (hasGlowEffect) BorderStroke(4.dp, Color(0xFFF400A1)) else null

            Card(
                shape = CircleShape,
                border = border,
                modifier = Modifier.size(150.dp)
            ) {
                Image(
                    imageVector = Icons.Default.Person,
                    contentDescription = "Profile Picture",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            Spacer(modifier = Modifier.height(24.dp))
            Text("Wallet Address", style = MaterialTheme.typography.labelLarge)
            Text(
                text = walletAddress,
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text("Owned Effects", style = MaterialTheme.typography.labelLarge)
            if (ownedEffects.isEmpty()) {
                Text("None", style = MaterialTheme.typography.bodyMedium)
            } else {
                ownedEffects.forEach { effect ->
                    Text("- $effect", style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }
}
