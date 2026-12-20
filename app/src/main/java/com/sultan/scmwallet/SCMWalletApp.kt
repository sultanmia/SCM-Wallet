package com.sultan.scmwallet

import android.app.Application
import android.util.Log
import com.reown.android.Core
import com.reown.android.CoreClient
import com.reown.android.relay.ConnectionType
import com.reown.appkit.client.AppKit
import com.reown.appkit.client.Modal
import com.reown.appkit.presets.AppKitChainsPresets

class SCMWalletApp : Application() {
    override fun onCreate() {
        super.onCreate()

        val metadata = Core.Model.AppMetaData(
            name = "SCM Wallet",
            description = "SultanCoin wallet on BNB Smart Chain",
            url = "https://github.com/sultanmia/SCM-Wallet",
            icons = emptyList(),
            redirect = "scmwallet-wc://request"
        )

        CoreClient.initialize(
            application = this,
            projectId = BuildConfig.REOWN_PROJECT_ID,
            metaData = metadata,
            connectionType = ConnectionType.AUTOMATIC,
            relay = null,
            keyServerUrl = null,
            networkClientTimeout = null,
            telemetryEnabled = true,
            onError = { error ->
                Log.e("SCMWallet", "Reown Core initialization failed: $error")
            }
        )

        AppKit.initialize(Modal.Params.Init(core = CoreClient)) { error ->
            Log.e("SCMWallet", "Reown AppKit initialization failed: $error")
        }

        AppKitChainsPresets.ethChains["56"]?.let { bsc ->
            AppKit.setChains(listOf(bsc))
        }
    }
}
