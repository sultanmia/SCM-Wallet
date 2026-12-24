package com.sultan.scmwallet

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.*
import androidx.compose.material.navigation.ModalBottomSheetLayout
import androidx.compose.material.navigation.rememberBottomSheetNavigator
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.google.zxing.BarcodeFormat
import com.google.zxing.qrcode.QRCodeWriter
import com.reown.appkit.client.AppKit
import com.reown.appkit.client.Modal
import com.reown.appkit.client.models.request.Request as WalletRequest
import com.reown.appkit.ui.appKitGraph
import com.reown.appkit.ui.openAppKit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.math.BigInteger
import java.util.concurrent.ConcurrentHashMap
import org.json.JSONArray
import org.json.JSONObject

private val Navy = Color(0xFF123B32)
private val Blue = Color(0xFF168568)
private val Canvas = Color(0xFFF2F7F3)
private val Gold = Color(0xFFE5B84B)

class MainActivity : ComponentActivity() {
    private val pendingTransactionCallbacks = ConcurrentHashMap<Long, (String) -> Unit>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        AppKit.register(this)
        AppKit.setDelegate(object : AppKit.ModalDelegate {
            override fun onSessionApproved(approvedSession: Modal.Model.ApprovedSession) {}
            override fun onSessionRejected(rejectedSession: Modal.Model.RejectedSession) {}
            override fun onSessionUpdate(updatedSession: Modal.Model.UpdatedSession) {}
            override fun onSessionEvent(sessionEvent: Modal.Model.SessionEvent) {}
            override fun onSessionExtend(session: Modal.Model.Session) {}
            override fun onSessionDelete(deletedSession: Modal.Model.DeletedSession) {}

            override fun onSessionRequestResponse(response: Modal.Model.SessionRequestResponse) {
                val callback = pendingTransactionCallbacks.remove(response.result.id) ?: return
                runOnUiThread {
                    when (val result = response.result) {
                        is Modal.Model.JsonRpcResponse.JsonRpcResult -> {
                            val hash = result.result as? String
                            if (hash != null && BscService.isTransactionHash(hash)) {
                                trackTransaction(hash, callback)
                            } else {
                                callback("Wallet response did not contain a valid transaction hash. Verify the transaction in your wallet.")
                            }
                        }
                        is Modal.Model.JsonRpcResponse.JsonRpcError -> {
                            callback("Transaction was not submitted: ${result.message}")
                        }
                    }
                }
            }

            override fun onProposalExpired(proposal: Modal.Model.ExpiredProposal) {}
            override fun onRequestExpired(request: Modal.Model.ExpiredRequest) {
                val callback = pendingTransactionCallbacks.remove(request.id)
                runOnUiThread { callback?.invoke("Wallet approval request expired. No confirmation was received.") }
            }
            override fun onConnectionStateChange(state: Modal.Model.ConnectionState) {}
            override fun onError(error: Modal.Model.Error) {}
        })
        setContent {
            MaterialTheme {
                val bottomSheetNavigator = rememberBottomSheetNavigator()
                val navController = rememberNavController(bottomSheetNavigator)
                ModalBottomSheetLayout(bottomSheetNavigator) {
                    NavHost(navController, startDestination = "home") {
                        composable("home") {
                            WalletApp(
                                onConnect = {
                                    navController.openAppKit(shouldOpenChooseNetwork = false) { error ->
                                        Toast.makeText(this@MainActivity, error.toString(), Toast.LENGTH_LONG).show()
                                    }
                                },
                                onOpenUrl = { url -> startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) },
                                onCopy = { value ->
                                    val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                    clipboard.setPrimaryClip(ClipData.newPlainText("SCM Wallet", value))
                                    Toast.makeText(this@MainActivity, "Copied", Toast.LENGTH_SHORT).show()
                                },
                                onSend = { address, amount, token, done ->
                                    sendTransaction(address, amount, token, done)
                                },
                                onDisconnect = {
                                    AppKit.disconnect(
                                        onSuccess = { Toast.makeText(this@MainActivity, "Wallet disconnected", Toast.LENGTH_SHORT).show() },
                                        onError = { Toast.makeText(this@MainActivity, it.message ?: "Disconnect failed", Toast.LENGTH_LONG).show() }
                                    )
                                }
                            )
                        }
                        appKitGraph(navController)
                    }
                }
            }
        }
        handleWalletDeepLink(intent)
    }

    private fun sendTransaction(to: String, amount: String, token: String, done: (String) -> Unit) {
        lifecycleScope.launch {
            try {
                val account = withContext(Dispatchers.IO) { AppKit.getAccount() }
                    ?: error("Connect a wallet first.")
                require(account.chain.id == BscService.CHAIN_ID) { "Switch your wallet to BNB Smart Chain (Chain ID 56)." }
                require(to.matches(Regex("^0x[a-fA-F0-9]{40}$"))) { "Enter a valid recipient address." }
                require(amount.toBigDecimal() > java.math.BigDecimal.ZERO) { "Amount must be greater than zero." }
                val tx = if (token == "BNB") {
                    JSONObject().put("from", account.address).put("to", to).put("value", "0x" + BscService.toWei(amount))
                } else {
                    JSONObject().put("from", account.address).put("to", BscService.SCM_ADDRESS)
                        .put("data", BscService.encodeScmTransfer(to, amount))
                }
                val params = JSONArray().put(tx).toString()
                AppKit.request(
                    WalletRequest(method = "eth_sendTransaction", params = params, chainId = BscService.CHAIN_ID),
                    onSuccess = { result ->
                        when (result) {
                            is com.reown.appkit.client.models.request.SentRequestResult.WalletConnect -> {
                                pendingTransactionCallbacks[result.requestId] = done
                                done("Request sent to your wallet. Waiting for wallet approval…")
                            }
                            is com.reown.appkit.client.models.request.SentRequestResult.Coinbase -> {
                                done("Request handed to the connected wallet. Transaction hash tracking is unavailable for this connector response; verify the result in your wallet.")
                            }
                        }
                    },
                    onError = { done("Wallet request failed: ${it.message ?: "Unknown error"}") }
                )
            } catch (e: ArithmeticException) {
                done("Amount supports up to 18 decimal places. No transaction was sent.")
            } catch (e: Exception) {
                done(e.message ?: "Unable to prepare transaction.")
            }
        }
    }

    private fun trackTransaction(hash: String, update: (String) -> Unit) {
        update("Transaction submitted: $hash. Waiting for on-chain confirmation…")
        lifecycleScope.launch {
            val deadline = System.currentTimeMillis() + 120_000L
            var lastReceipt: BscService.TransactionReceipt? = null
            while (System.currentTimeMillis() < deadline) {
                try {
                    val receipt = withContext(Dispatchers.IO) { BscService.getTransactionReceipt(hash) }
                    if (receipt != null) {
                        lastReceipt = receipt
                        if (!receipt.successful) {
                            update("Transaction reverted on-chain: $hash")
                            return@launch
                        }
                        val latest = withContext(Dispatchers.IO) { BscService.getLatestBlockNumber() }
                        val confirmations = latest.subtract(receipt.blockNumber).add(BigInteger.ONE)
                        if (confirmations >= BigInteger.valueOf(3)) {
                            update("Confirmed on-chain (3+ block confirmations): $hash")
                            return@launch
                        }
                        update("Included in a block; waiting for 3 confirmations ($confirmations/3): $hash")
                    } else {
                        update("Transaction submitted; waiting to be included in a block: $hash")
                    }
                } catch (_: Exception) {
                    update("Transaction submitted; temporarily unable to check confirmation. Retrying… $hash")
                }
                delay(4_000L)
            }
            update(
                if (lastReceipt != null) "Transaction is included but confirmation depth is still pending. Check BscScan: $hash"
                else "Confirmation is still pending or unavailable. Do not resend without checking BscScan: $hash"
            )
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleWalletDeepLink(intent)
    }

    private fun handleWalletDeepLink(intent: Intent?) {
        val uri = intent?.data ?: return
        // Only accept callbacks addressed to this app's registered WalletConnect scheme.
        if (uri.scheme != "scmwallet-wc" || !uri.toString().contains("wc_ev")) return

        AppKit.handleDeepLink(uri.toString()) { error ->
            lifecycleScope.launch(Dispatchers.Main) {
                Toast.makeText(this@MainActivity, error.toString(), Toast.LENGTH_LONG).show()
            }
        }
    }

    override fun onDestroy() {
        AppKit.unregister()
        super.onDestroy()
    }
}

@Composable
private fun WalletApp(
    onConnect: () -> Unit,
    onOpenUrl: (String) -> Unit,
    onCopy: (String) -> Unit,
    onSend: (String, String, String, (String) -> Unit) -> Unit,
    onDisconnect: () -> Unit
) {
    var page by remember { mutableStateOf("Home") }
    var address by remember { mutableStateOf<String?>(null) }
    var chain by remember { mutableStateOf("Not connected") }
    var bnb by remember { mutableStateOf("—") }
    var scm by remember { mutableStateOf("—") }
    var loading by remember { mutableStateOf(false) }
    var recipient by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var token by remember { mutableStateOf("SCM") }
    var message by remember { mutableStateOf("") }
    var transfers by remember { mutableStateOf<List<BscService.ScmTransfer>>(emptyList()) }
    var activityLoading by remember { mutableStateOf(false) }
    var activityError by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()
    val lifecycleOwner = LocalLifecycleOwner.current

    suspend fun refresh() {
        loading = true
        try {
            val account = withContext(Dispatchers.IO) { AppKit.getAccount() }
            address = account?.address
            chain = account?.chain?.id ?: "Not connected"
            if (account != null && account.chain.id == BscService.CHAIN_ID) {
                val balances = withContext(Dispatchers.IO) {
                    Pair(BscService.getBnbBalance(account.address), BscService.getScmBalance(account.address))
                }
                bnb = balances.first
                scm = balances.second
            } else {
                bnb = "—"
                scm = "—"
            }
        } catch (e: Exception) {
            // Do not leave previously fetched balances on screen after a failed refresh.
            bnb = "—"
            scm = "—"
            message = e.message ?: "Unable to load wallet data."
        } finally {
            loading = false
        }
    }

    // Load SCM history when the user opens Activity or switches to another wallet.
    // Lifecycle resume remains responsible for refreshing balances and an already-open Activity page.
    LaunchedEffect(page, address) {
        val wallet = address
        if (page == "Activity" && wallet != null) {
            activityLoading = true
            activityError = ""
            try {
                transfers = withContext(Dispatchers.IO) { BscService.getScmTransfers(wallet) }
            } catch (e: Exception) {
                transfers = emptyList()
                activityError = e.message ?: "Unable to load SCM history."
            } finally {
                activityLoading = false
            }
        } else if (page == "Activity") {
            transfers = emptyList()
            activityError = ""
        }
    }

    DisposableEffect(lifecycleOwner, page, address) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                scope.launch {
                    refresh()
                    val wallet = address
                    if (page == "Activity" && wallet != null) {
                        activityLoading = true
                        activityError = ""
                        try {
                            transfers = withContext(Dispatchers.IO) { BscService.getScmTransfers(wallet) }
                        } catch (e: Exception) {
                            transfers = emptyList()
                            activityError = e.message ?: "Unable to load SCM history."
                        } finally {
                            activityLoading = false
                        }
                    }
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }



    Surface(modifier = Modifier.fillMaxSize(), color = Canvas) {
        Column(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier.fillMaxWidth().background(Navy).padding(horizontal = 22.dp, vertical = 20.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Box(Modifier.size(42.dp).background(Gold, RoundedCornerShape(14.dp)), contentAlignment = Alignment.Center) {
                        Text("S", color = Navy, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold)
                    }
                    Column {
                        Text("SULTANCOIN", color = Gold, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Text("SCM WALLET", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    }
                }
                Spacer(Modifier.height(10.dp))
                Text("Your wallet on BNB Smart Chain", color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                Text("Chain ID 56  •  Non-custodial wallet", color = Color(0xFFD1E5DC), fontSize = 12.sp)
            }
            Row(Modifier.fillMaxWidth().background(Color.White), horizontalArrangement = Arrangement.SpaceEvenly) {
                listOf("Home", "Send", "Receive", "Activity", "Settings").forEach { item ->
                    TextButton(onClick = { page = item }) {
                        Text(item, color = if (page == item) Blue else Color.DarkGray, fontSize = 12.sp)
                    }
                }
            }
            Column(
                modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                when (page) {
                    "Home" -> {
                        CardBlock {
                            Text("My Wallet", color = Color.Gray, fontSize = 13.sp)
                            Text(address?.let { it.take(8) + "..." + it.takeLast(6) } ?: "Wallet not connected", color = Navy, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                            Text("Network: $chain", color = if (chain == BscService.CHAIN_ID) Color(0xFF16834A) else Color.Gray, fontSize = 12.sp)
                            Spacer(Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(onClick = onConnect, colors = ButtonDefaults.buttonColors(backgroundColor = Blue)) { Text(if (address == null) "Connect Wallet" else "Wallet options", color = Color.White) }
                                OutlinedButton(onClick = { scope.launch { refresh() } }) { Text("Refresh") }
                            }
                            if (address != null) TextButton(onClick = { onCopy(address!!) }) { Text("Copy address") }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            CardBlock(Modifier.weight(1f)) { Text("BNB", color = Color.Gray); Text(bnb, color = Navy, fontSize = 20.sp, fontWeight = FontWeight.Bold) }
                            CardBlock(Modifier.weight(1f)) { Text("SCM", color = Color.Gray); Text(scm, color = Navy, fontSize = 20.sp, fontWeight = FontWeight.Bold) }
                        }
                        CardBlock {
                            Text("SCM Token", color = Navy, fontWeight = FontWeight.Bold)
                            Text(BscService.SCM_ADDRESS, fontSize = 11.sp, color = Color.DarkGray)
                            TextButton(onClick = { onCopy(BscService.SCM_ADDRESS) }) { Text("Copy contract address") }
                            TextButton(onClick = { onOpenUrl("${BscService.EXPLORER}/token/${BscService.SCM_ADDRESS}") }) { Text("View token on BscScan") }
                        }
                    }
                    "Send" -> {
                        CardBlock {
                            Text("Send SCM / BNB", color = Navy, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                            Text("Transactions are signed in your connected wallet. Check the recipient and network before confirming.", color = Color.Gray, fontSize = 12.sp)
                            Spacer(Modifier.height(8.dp))
                            OutlinedTextField(value = recipient, onValueChange = { recipient = it }, label = { Text("Recipient address") }, modifier = Modifier.fillMaxWidth())
                            Spacer(Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf("SCM", "BNB").forEach { choice ->
                                    FilterChipLike(choice, token == choice) { token = choice }
                                }
                            }
                            OutlinedTextField(value = amount, onValueChange = { amount = it }, label = { Text("Amount ($token)") }, modifier = Modifier.fillMaxWidth())
                            Spacer(Modifier.height(10.dp))
                            Button(
                                onClick = { onSend(recipient.trim(), amount.trim(), token) { message = it } },
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(backgroundColor = Blue)
                            ) { Text("Review & send in wallet", color = Color.White) }
                            if (message.isNotBlank()) Text(message, color = Navy, fontSize = 12.sp)
                        }
                    }
                    "Receive" -> {
                        CardBlock {
                            Text("Receive SCM / BNB", color = Navy, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                            if (address == null) {
                                Text("Connect your wallet to display your receiving address and QR code.")
                                Button(onClick = onConnect) { Text("Connect wallet") }
                            } else {
                                Text("Your BNB Smart Chain address", color = Color.Gray)
                                Text(address!!, color = Navy, fontSize = 12.sp)
                                val qr = remember(address) { makeQr(address!!) }
                                if (qr != null) Image(qr.asImageBitmap(), contentDescription = "Wallet address QR code", modifier = Modifier.size(210.dp).align(Alignment.CenterHorizontally))
                                Button(onClick = { onCopy(address!!) }, modifier = Modifier.fillMaxWidth()) { Text("Copy address") }
                                Text("Only send assets on BNB Smart Chain to this address.", color = Color(0xFFB54708), fontSize = 12.sp)
                            }
                        }
                    }
                    "Activity" -> {
                        CardBlock {
                            Text("SCM transaction history", color = Navy, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                            Text("Recent on-chain SCM transfers from the latest 5,000 BNB Smart Chain blocks. BNB transfers are not included. History loads automatically when this page opens.", color = Color.Gray, fontSize = 12.sp)
                            if (address == null) {
                                Text("Connect a wallet to view its activity.")
                            } else {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(onClick = {
                                        scope.launch {
                                            activityLoading = true
                                            activityError = ""
                                            try {
                                                transfers = withContext(Dispatchers.IO) { BscService.getScmTransfers(address!!) }
                                            } catch (e: Exception) {
                                                transfers = emptyList()
                                                activityError = e.message ?: "Unable to load SCM history."
                                            } finally {
                                                activityLoading = false
                                            }
                                        }
                                    }, enabled = !activityLoading) { Text("Refresh history") }
                                    OutlinedButton(onClick = { onOpenUrl("${BscService.EXPLORER}/token/${BscService.SCM_ADDRESS}?a=$address") }) {
                                        Text("BscScan")
                                    }
                                }
                                if (activityLoading) CircularProgressIndicator()
                                if (activityError.isNotBlank()) Text(activityError, color = Color(0xFFB42318), fontSize = 12.sp)
                                if (!activityLoading && activityError.isBlank() && transfers.isEmpty()) {
                                    Text("No SCM transfers found in the scanned block range.", color = Color.Gray, fontSize = 13.sp)
                                }
                                transfers.forEach { tx ->
                                    Divider(color = Color(0xFFE6ECE8))
                                    Text(if (tx.incoming) "Received SCM" else "Sent SCM",
                                        color = if (tx.incoming) Color(0xFF16834A) else Navy,
                                        fontWeight = FontWeight.Bold)
                                    Text("${tx.amount} SCM", color = Navy, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                                    Text(if (tx.incoming) "From: ${tx.from.take(8)}...${tx.from.takeLast(6)}"
                                        else "To: ${tx.to.take(8)}...${tx.to.takeLast(6)}",
                                        color = Color.Gray, fontSize = 12.sp)
                                    Text("Block: ${tx.blockNumber}", color = Color.Gray, fontSize = 11.sp)
                                    TextButton(onClick = { onOpenUrl("${BscService.EXPLORER}/tx/${tx.hash}") }) {
                                        Text("View transaction")
                                    }
                                }
                            }
                        }
                    }
                    "Settings" -> {
                        CardBlock {
                            Text("Wallet settings & security", color = Navy, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                            Text("Network: BNB Smart Chain (56)")
                            Text("SCM contract: ${BscService.SCM_ADDRESS}", fontSize = 11.sp)
                            Text("This app does not store private keys or recovery phrases.", color = Color(0xFF16834A), fontSize = 12.sp)
                            Text("Never share your seed phrase, private key, or wallet approval with anyone.")
                            Button(onClick = onDisconnect, enabled = address != null, modifier = Modifier.fillMaxWidth()) { Text("Disconnect wallet") }
                        }
                    }
                }
                if (loading) CircularProgressIndicator(Modifier.align(Alignment.CenterHorizontally))
                if (message.isNotBlank() && page != "Send") Text(message, color = Color(0xFFB42318), fontSize = 12.sp)
            }
        }
    }
}

@Composable
private fun CardBlock(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Card(modifier = modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), elevation = 2.dp, backgroundColor = Color.White) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(7.dp), content = content)
    }
}

@Composable
private fun FilterChipLike(label: String, selected: Boolean, onClick: () -> Unit) {
    OutlinedButton(onClick = onClick, colors = ButtonDefaults.outlinedButtonColors(
        backgroundColor = if (selected) Color(0xFFE8EEFF) else Color.White,
        contentColor = if (selected) Blue else Color.DarkGray
    )) { Text(label) }
}

private fun makeQr(value: String): Bitmap? = try {
    val matrix = QRCodeWriter().encode(value, BarcodeFormat.QR_CODE, 480, 480)
    Bitmap.createBitmap(480, 480, Bitmap.Config.ARGB_8888).also { bitmap ->
        for (x in 0 until 480) for (y in 0 until 480) {
            bitmap.setPixel(x, y, if (matrix[x, y]) android.graphics.Color.BLACK else android.graphics.Color.WHITE)
        }
    }
} catch (_: Exception) {
    null
}
