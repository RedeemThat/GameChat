package com.example.gamerchatapp.ui

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.solana.core.PublicKey
import com.solana.mobilewalletadapter.clientlib.MobileWalletAdapterClient
import com.example.gamerchatapp.network.SolanaService
import kotlinx.coroutines.launch

data class StoreItem(
    val name: String,
    val description: String,
    val nftSymbol: String,
    val nftUri: String // Link to the JSON metadata for the NFT
)

val storeItems = listOf(
    StoreItem("Hot Pink Glow", "A vibrant pink glowing border for your profile.", "PNKGLW", "https://arweave.net/some_uri_for_pink_glow"),
    StoreItem("Golden Frame", "A classic golden frame.", "GLDFRM", "https://arweave.net/some_uri_for_gold_frame")
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StoreScreen(walletAddress: String, walletClient: MobileWalletAdapterClient) {
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current
    var showDialog by remember { mutableStateOf<String?>(null) }


    if (showDialog != null) {
        AlertDialog(
            onDismissRequest = { showDialog = null },
            title = { Text("Purchase Status") },
            text = { Text(showDialog!!) },
            confirmButton = {
                Button(onClick = { showDialog = null }) {
                    Text("OK")
                }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Store") })
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize(),
            contentPadding = PaddingValues(16.dp)
        ) {
            items(storeItems) { item ->
                Card(modifier = Modifier.padding(vertical = 8.dp)) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(item.name, style = MaterialTheme.typography.titleLarge)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(item.description, style = MaterialTheme.typography.bodyMedium)
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = {
                                coroutineScope.launch {
                                    try {
                                        val transaction = SolanaService.createPurchaseTransaction(
                                            buyer = PublicKey(walletAddress),
                                            nftName = item.name,
                                            nftSymbol = item.nftSymbol,
                                            nftUri = item.nftUri
                                        )
                                        val result = walletClient.transact { reauthorizeAndExecute(transaction) }
                                        showDialog = "Purchase successful! Signature: ${result.signature}"
                                        Toast.makeText(context, "Purchase Successful!", Toast.LENGTH_LONG).show()
                                    } catch (e: Exception) {
                                        e.printStackTrace()
                                        showDialog = "Purchase failed: ${e.message}"
                                        Toast.makeText(context, "Purchase Failed", Toast.LENGTH_LONG).show()
                                    }
                                }
                            },
                            modifier = Modifier.align(Alignment.End)
                        ) {
                            Text("Buy")
                        }
                    }
                }
            }
        }
    }
}
