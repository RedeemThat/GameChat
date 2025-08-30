package com.example.gamerchatapp

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.gamerchatapp.ui.ChatScreen
import com.example.gamerchatapp.ui.RoomListScreen
import com.solana.mobilewalletadapter.clientlib.ActivityResultSender
import com.solana.mobilewalletadapter.clientlib.MobileWalletAdapterClient
import com.solana.mobilewalletadapter.clientlib.scenario.LocalAssociationScenario
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private val activityResultSender = ActivityResultSender(this)

import com.example.gamerchatapp.ui.theme.GamerChatAppTheme

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            GamerChatAppTheme {
                AppNavigation(activityResultSender)
            }
        }
    }
}

@Composable
fun AppNavigation(sender: ActivityResultSender) {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = "login") {
        composable("login") {
            WalletConnectScreen(navController = navController, sender = sender)
        }
        composable("main/{walletAddress}") { backStackEntry ->
            val walletAddress = backStackEntry.arguments?.getString("walletAddress") ?: ""
            // This is a simplification. In a real app, you'd use a ViewModel or DI to provide this.
            val walletClient = remember {
                val clientUri = Uri.parse("gamerchatapp://main")
                MobileWalletAdapterClient(LocalAssociationScenario(clientUri, 10000), sender)
            }
            MainScreen(
                walletAddress = walletAddress,
                walletClient = walletClient
            )
        }
        composable("chat_screen/{roomId}/{walletAddress}") { backStackEntry ->
            ChatScreen(
                navController = navController,
                roomId = backStackEntry.arguments?.getString("roomId") ?: "",
                walletAddress = backStackEntry.arguments?.getString("walletAddress") ?: ""
            )
        }
    }
}


@Composable
fun WalletConnectScreen(navController: NavController, sender: ActivityResultSender) {
    var walletAddress by remember { mutableStateOf<String?>(null) }
    val coroutineScope = rememberCoroutineScope()

    val walletClient = remember {
        val clientUri = Uri.parse("gamerchatapp://main")
        MobileWalletAdapterClient(LocalAssociationScenario(clientUri, 10000), sender)
    }

    DisposableEffect(Unit) {
        onDispose {
            walletClient.close()
        }
    }

    // When wallet connects, navigate
    LaunchedEffect(walletAddress) {
        if (walletAddress != null) {
            navController.navigate("main/$walletAddress") {
                // Prevent going back to login screen
                popUpTo("login") { inclusive = true }
            }
        }
    }

    Surface(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Welcome to Gamer Chat",
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.padding(bottom = 24.dp)
            )
            Button(onClick = {
                coroutineScope.launch {
                    try {
                        val result = walletClient.transact { authorize() }
                        walletAddress = result.publicKey.toBase64()
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
            }) {
                Text("Connect Wallet")
            }
        }
    }
}
