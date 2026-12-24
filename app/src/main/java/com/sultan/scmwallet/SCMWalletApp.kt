package com.sultan.scmwallet

import android.app.Application
import android.util.Log
import com.reown.android.Core
import com.reown.android.CoreClient
import com.reown.android.relay.ConnectionType
import com.reown.appkit.client.AppKit
import com.reown.appkit.client.Modal
import com.reown.appkit.presets.AppKitChainsPresets
import java.util.concurrent.ConcurrentHashMap

internal class PendingRequestRegistry<T> {
    private val callbacks = ConcurrentHashMap<Long, (T?) -> Unit>()

    fun register(requestId: Long, callback: (T?) -> Unit) {
        callbacks[requestId] = callback
    }

    fun complete(requestId: Long, value: T?) {
        callbacks.remove(requestId)?.invoke(value)
    }

    fun expire(requestId: Long) {
        callbacks.remove(requestId)?.invoke(null)
    }

    internal fun pendingCount(): Int = callbacks.size
}

internal object PendingWalletTransactionCallbacks {
    private val registry = PendingRequestRegistry<Modal.Model.SessionRequestResponse>()

    fun register(requestId: Long, callback: (Modal.Model.SessionRequestResponse?) -> Unit) =
        registry.register(requestId, callback)

    fun complete(response: Modal.Model.SessionRequestResponse) =
        registry.complete(response.result.id, response)

    fun expire(requestId: Long) = registry.expire(requestId)
}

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

        AppKit.initialize(
            init = Modal.Params.Init(core = CoreClient),
            onSuccess = {
                // Register the AppKit delegate once for the application process.
                AppKit.setDelegate(object : AppKit.ModalDelegate {
                    override fun onSessionApproved(approvedSession: Modal.Model.ApprovedSession) {}
                    override fun onSessionRejected(rejectedSession: Modal.Model.RejectedSession) {}
                    override fun onSessionUpdate(updatedSession: Modal.Model.UpdatedSession) {}
                    override fun onSessionEvent(sessionEvent: Modal.Model.SessionEvent) {}
                    override fun onSessionExtend(session: Modal.Model.Session) {}
                    override fun onSessionDelete(deletedSession: Modal.Model.DeletedSession) {}
                    override fun onSessionRequestResponse(response: Modal.Model.SessionRequestResponse) {
                        PendingWalletTransactionCallbacks.complete(response)
                    }
                    override fun onProposalExpired(proposal: Modal.Model.ExpiredProposal) {}
                    override fun onRequestExpired(request: Modal.Model.ExpiredRequest) {
                        PendingWalletTransactionCallbacks.expire(request.id)
                    }
                    override fun onConnectionStateChange(state: Modal.Model.ConnectionState) {}
                    override fun onError(error: Modal.Model.Error) {
                        Log.e("SCMWallet", "Reown AppKit error: $error")
                    }
                })
            },
            onError = { error ->
                Log.e("SCMWallet", "Reown AppKit initialization failed: $error")
            }
        )

        AppKitChainsPresets.ethChains["56"]?.let { bsc ->
            AppKit.setChains(listOf(bsc))
        }
    }
}
