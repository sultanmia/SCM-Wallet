package com.sultan.scmwallet

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class BscServiceTest {
    @Test
    fun acceptsBnbSmartChainRpcChainId() {
        assertEquals(true, BscService.isBscRpcChainId("0x38"))
        assertEquals(true, BscService.isBscRpcChainId("0X38"))
    }

    @Test
    fun rejectsWrongRpcChainId() {
        assertEquals(false, BscService.isBscRpcChainId("0x1"))
        assertEquals(false, BscService.isBscRpcChainId("0x89"))
        assertEquals(false, BscService.isBscRpcChainId("56"))
        assertEquals(false, BscService.isBscRpcChainId(""))
    }
    @Test
    fun parsesValidRpcHexQuantity() {
        assertEquals(java.math.BigInteger("1000000000000000000"), BscService.parseHexQuantity("0xde0b6b3a7640000"))
        assertEquals(java.math.BigInteger.ZERO, BscService.parseHexQuantity("0x0"))
    }

    @Test
    fun rejectsMalformedRpcHexQuantity() {
        assertThrows(IllegalArgumentException::class.java) { BscService.parseHexQuantity("0x") }
        assertThrows(IllegalArgumentException::class.java) { BscService.parseHexQuantity("100") }
        assertThrows(IllegalArgumentException::class.java) { BscService.parseHexQuantity("0xzz") }
    }

    @Test
    fun acceptsOnlyThirtyTwoByteTransactionHashes() {
        assertEquals(true, BscService.isTransactionHash("0x" + "a".repeat(64)))
        assertEquals(false, BscService.isTransactionHash("0x" + "a".repeat(63)))
        assertEquals(false, BscService.isTransactionHash("0x" + "g".repeat(64)))
        assertEquals(false, BscService.isTransactionHash("a".repeat(64)))
    }

    @Test
    fun parsesSuccessfulTransactionReceipt() {
        val receipt = BscService.parseTransactionReceipt("0x1", "0x10")
        assertEquals(true, receipt.successful)
        assertEquals(java.math.BigInteger("16"), receipt.blockNumber)
    }

    @Test
    fun parsesRevertedTransactionReceipt() {
        val receipt = BscService.parseTransactionReceipt("0x0", "0x20")
        assertEquals(false, receipt.successful)
        assertEquals(java.math.BigInteger("32"), receipt.blockNumber)
    }

    @Test
    fun rejectsMalformedTransactionReceipt() {
        assertThrows(IllegalStateException::class.java) {
            BscService.parseTransactionReceipt("0x2", "0x10")
        }
    }

    @Test
    fun convertsSmallestScmUnitToWei() {
        assertEquals("1", BscService.toWei("0.000000000000000001"))
    }

    @Test
    fun acceptsExactlyEighteenDecimalPlaces() {
        assertEquals("de0b6b3a7640000", BscService.toWei("1.000000000000000000"))
    }

    @Test
    fun rejectsMoreThanEighteenSignificantDecimalPlaces() {
        assertThrows(ArithmeticException::class.java) {
            BscService.toWei("1.0000000000000000011")
        }
    }

    @Test
    fun rejectsZeroAndNegativeAmounts() {
        assertThrows(IllegalArgumentException::class.java) { BscService.toWei("0") }
        assertThrows(IllegalArgumentException::class.java) { BscService.toWei("-1") }
    }

    @Test
    fun encodesScmTransferWithExpectedRecipientAndAmount() {
        val recipient = "0x1111111111111111111111111111111111111111"
        val data = BscService.encodeScmTransfer(recipient, "1")
        assertEquals(138, data.length)
        assertEquals("0xa9059cbb", data.substring(0, 10))
        assertEquals(recipient.removePrefix("0x"), data.substring(34, 74))
        assertEquals("de0b6b3a7640000".padStart(64, '0'), data.substring(74))
    }

    @Test
    fun rejectsInvalidRecipientAddress() {
        assertThrows(IllegalArgumentException::class.java) {
            BscService.encodeScmTransfer("0x1234", "1")
        }
    }
    @Test
    fun rejectsScmTransferAmountsWithExcessPrecision() {
        assertThrows(ArithmeticException::class.java) {
            BscService.encodeScmTransfer("0x1111111111111111111111111111111111111111", "0.0000000000000000001")
        }
    }

    @Test
    fun rejectsZeroScmTransferAmount() {
        assertThrows(IllegalArgumentException::class.java) {
            BscService.encodeScmTransfer("0x1111111111111111111111111111111111111111", "0")
        }
    }

}


class PendingRequestRegistryTest {
    @Test
    fun correlatesResponseWithMatchingRequestId() {
        val registry = PendingRequestRegistry<String>()
        var received: String? = null
        registry.register(42L) { received = it }
        registry.complete(42L, "tx-hash")
        assertEquals("tx-hash", received)
        assertEquals(0, registry.pendingCount())
    }

    @Test
    fun ignoresResponseForUnknownRequestId() {
        val registry = PendingRequestRegistry<String>()
        var received: String? = null
        registry.register(42L) { received = it }
        registry.complete(7L, "wrong-request")
        assertEquals(null, received)
        assertEquals(1, registry.pendingCount())
    }

    @Test
    fun expiresOnlyMatchingRequestAndDeliversNull() {
        val registry = PendingRequestRegistry<String>()
        var expired: Boolean? = false
        registry.register(42L) { expired = it == null }
        registry.expire(42L)
        assertEquals(true, expired)
        assertEquals(0, registry.pendingCount())
    }

    @Test
    fun callbackIsInvokedAtMostOnce() {
        val registry = PendingRequestRegistry<String>()
        var calls = 0
        registry.register(42L) { calls++ }
        registry.complete(42L, "tx-hash")
        registry.complete(42L, "duplicate")
        assertEquals(1, calls)
    }
}
