package com.example.gamerchatapp.network

import com.solana.core.Account
import com.solana.core.PublicKey
import com.solana.core.Transaction
import com.solana.core.TransactionInstruction
import com.solana.mobilewalletadapter.clientlib.protocol.MobileWalletAdapterClient
import com.solana.mobilewalletadapter.clientlib.protocol.TransactionResult
import java.nio.ByteBuffer
import java.nio.ByteOrder

// In a real app, this would come from a config or an API
val PROGRAM_ID = PublicKey("Fg6PaFpoGXkYsidMpWTK6W2BeZ7FEfcYkg476zPFsLnS")
val TOKEN_METADATA_PROGRAM_ID = PublicKey("metaqbxxUerdq28cj1RbAWkYQm3ybzjb6a8bt518x1s")

object SolanaService {

    // This is a simplified function to create the purchase transaction.
    // A full implementation would be more robust.
    suspend fun createPurchaseTransaction(
        buyer: PublicKey,
        nftName: String,
        nftSymbol: String,
        nftUri: String
    ): Transaction {
        // In a real app, we'd get the latest blockhash from an RPC node.
        // For this simulation, we'll use a placeholder.
        val fakeBlockhash = "GoiE9u5yGzH5vM712S3s9S4y5x6a7b8c9d0e1f2g3h4i5j6k7l8m9n0o"
        val transaction = Transaction(fakeBlockhash)

        val newMintAccount = Account() // Create a keypair for the new NFT mint

        // Derive PDAs for metadata and master edition
        val metadataPda = PublicKey.findProgramAddress(
            listOf("metadata".toByteArray(), TOKEN_METADATA_PROGRAM_ID.toByteArray(), newMintAccount.publicKey.toByteArray()),
            TOKEN_METADATA_PROGRAM_ID
        ).address
        val masterEditionPda = PublicKey.findProgramAddress(
            listOf("metadata".toByteArray(), TOKEN_METADATA_PROGRAM_ID.toByteArray(), newMintAccount.publicKey.toByteArray(), "edition".toByteArray()),
            TOKEN_METADATA_PROGRAM_ID
        ).address

        // Associated Token Account for the buyer
        val buyerTokenAccount = PublicKey.findProgramAddress(
            listOf(buyer.toByteArray(), TokenProgram.PROGRAM_ID.toByteArray(), newMintAccount.publicKey.toByteArray()),
            AssociatedTokenProgram.PROGRAM_ID
        ).address

        val instruction = TransactionInstruction(
            PROGRAM_ID,
            keys = listOf(
                AccountMeta(buyer, isSigner = true, isWritable = true),
                AccountMeta(newMintAccount.publicKey, isSigner = true, isWritable = true),
                AccountMeta(buyerTokenAccount, isSigner = false, isWritable = true),
                AccountMeta(metadataPda, isSigner = false, isWritable = true),
                AccountMeta(masterEditionPda, isSigner = false, isWritable = true),
                AccountMeta(TokenProgram.PROGRAM_ID, isSigner = false, isWritable = false),
                AccountMeta(AssociatedTokenProgram.PROGRAM_ID, isSigner = false, isWritable = false),
                AccountMeta(SystemProgram.PROGRAM_ID, isSigner = false, isWritable = false),
                AccountMeta(RentProgram.PROGRAM_ID, isSigner = false, isWritable = false),
                AccountMeta(TOKEN_METADATA_PROGRAM_ID, isSigner = false, isWritable = false)
            ),
            data = createPurchaseInstructionData(nftName, nftSymbol, nftUri)
        )

        transaction.addInstruction(instruction)
        transaction.partialSign(newMintAccount) // The new mint account must also sign

        return transaction
    }

    // Helper to serialize instruction data according to the Anchor program
    private fun createPurchaseInstructionData(name: String, symbol: String, uri: String): ByteArray {
        // Anchor instruction discriminator (first 8 bytes of SHA256 of "global:purchase_effect")
        // This is a placeholder, a real app would generate this properly.
        val discriminator = byteArrayOf(0xAF.toByte(), 0x30.toByte(), 0x21.toByte(), 0x20.toByte(), 0x26.toByte(), 0x82.toByte(), 0x93.toByte(), 0x76.toByte())

        val nameBytes = name.toByteArray()
        val symbolBytes = symbol.toByteArray()
        val uriBytes = uri.toByteArray()

        val buffer = ByteBuffer.allocate(discriminator.size + 4 + nameBytes.size + 4 + symbolBytes.size + 4 + uriBytes.size)
        buffer.order(ByteOrder.LITTLE_ENDIAN)

        buffer.put(discriminator)
        buffer.putInt(nameBytes.size)
        buffer.put(nameBytes)
        buffer.putInt(symbolBytes.size)
        buffer.put(symbolBytes)
        buffer.putInt(uriBytes.size)
        buffer.put(uriBytes)

        return buffer.array()
    }

    // Placeholder for a function to check owned NFTs
    suspend fun getOwnedEffects(walletAddress: PublicKey): List<String> {
        // In a real app, this would make an RPC call to get all token accounts for the wallet,
        // then filter them by a known list of effect mint addresses.
        // For now, we'll return a hardcoded list for demonstration.
        return listOf("Hot Pink Glow") // Simulate owning one effect
    }
}

// Dummy objects for required program IDs, since they are not in the core library
object TokenProgram { val PROGRAM_ID = PublicKey("TokenkegQfeZyiNwAJbNbGKPFXCWuBvf9Ss623VQ5DA") }
object AssociatedTokenProgram { val PROGRAM_ID = PublicKey("ATokenGPvbdGVxr1b2hvZbsiqW5xWH25efTNsLJA8knL") }
object SystemProgram { val PROGRAM_ID = PublicKey("11111111111111111111111111111111") }
object RentProgram { val PROGRAM_ID = PublicKey("SysvarRent111111111111111111111111111111111") }
object AccountMeta {
    fun from(publicKey: PublicKey, isSigner: Boolean, isWritable: Boolean): com.solana.core.AccountMeta {
        return com.solana.core.AccountMeta(publicKey, isSigner, isWritable)
    }
}
