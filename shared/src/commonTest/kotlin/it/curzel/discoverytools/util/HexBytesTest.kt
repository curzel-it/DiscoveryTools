package it.curzel.discoverytools.util

import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertNull

class HexBytesTest {
    @Test fun parsesSpacedBytes() {
        assertContentEquals(byteArrayOf(0xAA.toByte(), 0xBB.toByte(), 0xCC.toByte()), parseHexBytes("AA BB CC"))
    }

    @Test fun parsesContiguous() {
        assertContentEquals(byteArrayOf(0xAA.toByte(), 0xBB.toByte()), parseHexBytes("aabb"))
    }

    @Test fun parsesWithExtraWhitespaceAnd0xPrefix() {
        assertContentEquals(byteArrayOf(0x01, 0x02, 0x03), parseHexBytes("0x01  0x02\t0x03"))
    }

    @Test fun rejectsOddLength() {
        assertNull(parseHexBytes("ABC"))
    }

    @Test fun rejectsNonHex() {
        assertNull(parseHexBytes("ZZ"))
    }

    @Test fun emptyIsNull() {
        assertNull(parseHexBytes("   "))
    }

    @Test fun toHexRoundTrips() {
        val bytes = byteArrayOf(0x00, 0x7F, 0x80.toByte(), 0xFF.toByte())
        assertEquals("00 7F 80 FF", bytes.toHexString())
    }

    @Test fun indexOfFindsSubsequence() {
        val hay = byteArrayOf(1, 2, 3, 4, 5)
        assertEquals(2, hay.indexOf(byteArrayOf(3, 4)))
        assertEquals(-1, hay.indexOf(byteArrayOf(3, 5)))
        assertEquals(0, hay.indexOf(byteArrayOf()))
    }
}
