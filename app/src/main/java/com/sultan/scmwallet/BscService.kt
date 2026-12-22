package com.sultan.scmwallet

import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.math.BigDecimal
import java.math.BigInteger
import java.util.concurrent.TimeUnit

object BscService {
    const val RPC_URL = "https://bsc-dataseed.binance.org/"
    const val SCM_ADDRESS = "0x1bcb0cd9b738265894b3763b9459182b60c88eab"
    const val CHAIN_ID = "eip155:56"
    const val EXPLORER = "https://bscscan.com"

    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .build()
    private val jsonType = "application/json; charset=utf-8".toMediaType()

    private fun rpc(method: String, params: JSONArray): String {
        val payload = JSONObject()
            .put("jsonrpc", "2.0")
            .put("id", 1)
            .put("method", method)
            .put("params", params)
        val request = Request.Builder()
            .url(RPC_URL)
            .post(payload.toString().toRequestBody(jsonType))
            .build()
        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) error("BNB Smart Chain RPC error: HTTP ${response.code}")
            val body = response.body?.string() ?: error("Empty RPC response")
            val result = JSONObject(body)
            if (result.has("error") && !result.isNull("error")) {
                val rpcError = result.optJSONObject("error")
                error(rpcError?.optString("message")?.takeIf { !it.isNullOrBlank() } ?: "RPC request failed")
            }
            require(result.optString("jsonrpc") == "2.0") { "Invalid RPC response version." }
            val value = result.optString("result")
            require(value.matches(Regex("^0x[0-9a-fA-F]+$"))) { "Invalid RPC result quantity." }
            return value
        }
    }

    fun getBnbBalance(address: String): String {
        val result = rpc("eth_getBalance", JSONArray().put(address).put("latest"))
        val wei = parseHexQuantity(result)
        return BigDecimal(wei).divide(BigDecimal.TEN.pow(18)).stripTrailingZeros().toPlainString()
    }

    fun getScmBalance(address: String): String {
        val clean = address.removePrefix("0x").lowercase().padStart(64, '0')
        val data = "0x70a08231$clean"
        val result = rpc("eth_call", JSONArray().put(JSONObject().put("to", SCM_ADDRESS).put("data", data)).put("latest"))
        val raw = parseHexQuantity(result)
        return BigDecimal(raw).divide(BigDecimal.TEN.pow(18)).stripTrailingZeros().toPlainString()
    }

    internal fun parseHexQuantity(value: String): BigInteger {
        require(value.matches(Regex("^0x[0-9a-fA-F]+$"))) { "Invalid RPC result quantity." }
        return BigInteger(value.substring(2), 16)
    }

    // Reject precision beyond 18 decimals instead of silently rounding a transfer down.
    fun toWei(amount: String): String {
        val value = BigDecimal(amount)
        require(value > BigDecimal.ZERO) { "Amount must be greater than zero." }
        val units = value.movePointRight(18).toBigIntegerExact()
        return units.toString(16)
    }

    fun encodeScmTransfer(to: String, amount: String): String {
        val recipient = to.removePrefix("0x").lowercase()
        require(recipient.matches(Regex("[0-9a-f]{40}"))) { "Enter a valid BNB Smart Chain address." }
        val units = BigDecimal(amount).let { value ->
            require(value > BigDecimal.ZERO) { "Amount must be greater than zero." }
            value.movePointRight(18).toBigIntegerExact()
        }
        return "0xa9059cbb" + recipient.padStart(64, '0') + units.toString(16).padStart(64, '0')
    }

    data class ScmTransfer(
        val hash: String,
        val from: String,
        val to: String,
        val amount: String,
        val blockNumber: BigInteger,
        val logIndex: String,
        val incoming: Boolean
    )

    private const val TRANSFER_TOPIC = "0xddf252ad1be2c89b69c2b068fc378daa952ba7f163c4a11628f55a4df523b3ef"

    private fun rpcJson(method: String, params: JSONArray): JSONObject {
        val payload = JSONObject().put("jsonrpc", "2.0").put("id", 2)
            .put("method", method).put("params", params)
        val request = Request.Builder().url(RPC_URL)
            .post(payload.toString().toRequestBody(jsonType)).build()
        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) error("BNB Smart Chain RPC error: HTTP ${response.code}")
            val body = response.body?.string() ?: error("Empty RPC response")
            val result = JSONObject(body)
            if (result.has("error") && !result.isNull("error")) {
                error(result.optJSONObject("error")?.optString("message") ?: "RPC request failed")
            }
            require(result.optString("jsonrpc") == "2.0" && result.has("result")) {
                "Invalid RPC response."
            }
            return result
        }
    }

    fun getScmTransfers(walletAddress: String): List<ScmTransfer> {
        require(walletAddress.matches(Regex("^0x[a-fA-F0-9]{40}$"))) { "Invalid wallet address." }
        val latest = parseHexQuantity(rpc("eth_blockNumber", JSONArray()))
        val fromBlock = (latest - BigInteger.valueOf(5000)).max(BigInteger.ZERO)
        val fromHex = "0x" + fromBlock.toString(16)
        val toHex = "0x" + latest.toString(16)
        val topicAddress = "0x" + walletAddress.removePrefix("0x").lowercase().padStart(64, '0')

        fun readLogs(topics: JSONArray): List<ScmTransfer> {
            val filter = JSONObject().put("address", SCM_ADDRESS)
                .put("fromBlock", fromHex).put("toBlock", toHex).put("topics", topics)
            val logs = rpcJson("eth_getLogs", JSONArray().put(filter)).optJSONArray("result")
                ?: error("Invalid transaction history response.")
            return (0 until logs.length()).map { index ->
                val log = logs.optJSONObject(index) ?: error("Malformed transaction log.")
                val values = log.optJSONArray("topics") ?: error("Transaction log has no topics.")
                require(values.length() == 3 && values.optString(0).equals(TRANSFER_TOPIC, true)) {
                    "Unexpected event in SCM transaction history."
                }
                val fromTopic = values.optString(1)
                val toTopic = values.optString(2)
                require(fromTopic.matches(Regex("^0x[0-9a-fA-F]{64}$")) &&
                    toTopic.matches(Regex("^0x[0-9a-fA-F]{64}$"))) {
                    "Invalid wallet address in transaction log."
                }
                val from = "0x" + fromTopic.takeLast(40)
                val to = "0x" + toTopic.takeLast(40)
                val data = log.optString("data")
                require(data.matches(Regex("^0x[0-9a-fA-F]{64}$"))) {
                    "Invalid SCM transfer amount in transaction log."
                }
                val raw = parseHexQuantity(data)
                val hash = log.optString("transactionHash")
                val logIndex = log.optString("logIndex")
                require(hash.matches(Regex("^0x[0-9a-fA-F]{64}$"))) { "Invalid transaction hash in history response." }
                require(logIndex.matches(Regex("^0x[0-9a-fA-F]+$"))) { "Invalid log index in history response." }
                ScmTransfer(
                    hash = hash,
                    from = from,
                    to = to,
                    amount = BigDecimal(raw).divide(BigDecimal.TEN.pow(18))
                        .stripTrailingZeros().toPlainString(),
                    blockNumber = parseHexQuantity(log.optString("blockNumber")),
                    logIndex = logIndex,
                    incoming = to.equals(walletAddress, ignoreCase = true)
                )
            }
        }

        val outgoing = readLogs(JSONArray().put(TRANSFER_TOPIC).put(topicAddress))
        val incoming = readLogs(JSONArray().put(TRANSFER_TOPIC).put(JSONObject.NULL).put(topicAddress))
        // A transaction can contain multiple ERC-20 Transfer events. Keep each event,
        // while removing the duplicate self-transfer log returned by both filters.
        return (outgoing + incoming)
            .distinctBy { "${it.hash.lowercase()}:${it.logIndex.lowercase()}" }
            .sortedWith(compareByDescending<ScmTransfer> { it.blockNumber }.thenByDescending { it.hash })
            .take(30)
    }

}
