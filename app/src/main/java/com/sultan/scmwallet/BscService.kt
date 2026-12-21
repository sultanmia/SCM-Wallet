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
}
