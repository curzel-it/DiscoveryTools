package it.curzel.discoverytools.util

fun parseHexBytes(input: String): ByteArray? {
    val cleaned = buildString {
        var i = 0
        while (i < input.length) {
            val c = input[i]
            when {
                c.isWhitespace() -> { i++ }
                (c == '0' && i + 1 < input.length && (input[i + 1] == 'x' || input[i + 1] == 'X')) -> { i += 2 }
                else -> { append(c); i++ }
            }
        }
    }
    if (cleaned.isEmpty()) return null
    if (cleaned.length % 2 != 0) return null
    val out = ByteArray(cleaned.length / 2)
    for (j in out.indices) {
        val hi = cleaned[j * 2].hexValue() ?: return null
        val lo = cleaned[j * 2 + 1].hexValue() ?: return null
        out[j] = ((hi shl 4) or lo).toByte()
    }
    return out
}

fun ByteArray.toHexString(separator: String = " "): String =
    joinToString(separator) {
        val v = it.toInt() and 0xFF
        v.toString(16).padStart(2, '0').uppercase()
    }

fun ByteArray.indexOf(needle: ByteArray, startIndex: Int = 0): Int {
    if (needle.isEmpty()) return startIndex
    if (needle.size > size - startIndex) return -1
    outer@ for (i in startIndex..size - needle.size) {
        for (j in needle.indices) {
            if (this[i + j] != needle[j]) continue@outer
        }
        return i
    }
    return -1
}

private fun Char.hexValue(): Int? = when (this) {
    in '0'..'9' -> this - '0'
    in 'a'..'f' -> this - 'a' + 10
    in 'A'..'F' -> this - 'A' + 10
    else -> null
}
