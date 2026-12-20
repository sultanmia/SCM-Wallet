package com.sultan.scmwallet

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Button
import androidx.compose.material.ButtonDefaults
import androidx.compose.material.Card
import androidx.compose.material.MaterialTheme
import androidx.compose.material.ModalBottomSheetValue
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.material.rememberModalBottomSheetState
import androidx.compose.material.navigation.BottomSheetNavigator
import androidx.compose.material.navigation.ModalBottomSheetLayout
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.lifecycleScope
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.reown.appkit.client.AppKit
import com.reown.appkit.ui.appKitGraph
import com.reown.appkit.ui.openAppKit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        AppKit.register(this)

        setContent {
            MaterialTheme {
                val sheetState = rememberModalBottomSheetState(
                    initialValue = ModalBottomSheetValue.Hidden,
                    skipHalfExpanded = true
                )
                val bottomSheetNavigator = BottomSheetNavigator(sheetState)
                val navController = rememberNavController(bottomSheetNavigator)

                ModalBottomSheetLayout(
                    bottomSheetNavigator = bottomSheetNavigator,
                    sheetShape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
                ) {
                    NavHost(
                        navController = navController,
                        startDestination = "wallet_home"
                    ) {
                        composable("wallet_home") {
                            WalletHome(
                                onConnect = {
                                    navController.openAppKit(
                                        shouldOpenChooseNetwork = false,
                                        onError = { error ->
                                            Toast.makeText(
                                                this@MainActivity,
                                                error.throwable.message ?: "Wallet connection error",
                                                Toast.LENGTH_LONG
                                            ).show()
                                        }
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

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleWalletDeepLink(intent)
    }

    private fun handleWalletDeepLink(intent: Intent?) {
        val data = intent?.dataString ?: return
        if (data.contains("wc_ev")) {
            AppKit.handleDeepLink(data) { error ->
                lifecycleScope.launch(Dispatchers.Main) {
                    Toast.makeText(
                        this@MainActivity,
                        error.throwable.message ?: "Could not complete wallet connection",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }
    }

    override fun onDestroy() {
        AppKit.unregister()
        super.onDestroy()
    }
}

@Composable
private fun WalletHome(onConnect: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Color(0xFFF5F7FB)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "SultanCoin Wallet",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF17233B)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "BNB Smart Chain  •  Chain ID 56",
                color = Color(0xFF667085),
                fontSize = 14.sp
            )
            Spacer(modifier = Modifier.height(28.dp))
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                elevation = 3.dp,
                backgroundColor = Color.White
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Wallet not connected",
                        color = Color(0xFF344054),
                        fontSize = 17.sp
                    )
                    Spacer(modifier = Modifier.height(18.dp))
                    Button(
                        onClick = onConnect,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            backgroundColor = Color(0xFF2457D6),
                            contentColor = Color.White
                        )
                    ) {
                        Text("Connect Wallet", modifier = Modifier.padding(vertical = 5.dp))
                    }
                }
            }
            Spacer(modifier = Modifier.height(22.dp))
            Text("SCM Balance: —", color = Color(0xFF17233B), fontSize = 19.sp)
            Spacer(modifier = Modifier.height(8.dp))
            Text("BNB Balance: —", color = Color(0xFF17233B), fontSize = 19.sp)
            Spacer(modifier = Modifier.height(22.dp))
            Text(
                text = "Connect a wallet to continue. Never enter your seed phrase or private key in this app.",
                color = Color(0xFF667085),
                fontSize = 12.sp
            )
        }
    }
}
