package it.curzel.discoverytools.domain

data class IpRange(
    val startIp: String,
    val endIp: String,
) {
    fun expand(): List<String> {
        val s = startIp.toLong() ?: return emptyList()
        val e = endIp.toLong() ?: return emptyList()
        if (e < s) return emptyList()
        return (s..e).map { it.toIpString() }
    }

    companion object {
        fun fromInterface(iface: NetInterface): IpRange {
            val ipLong = iface.ipv4.toLong() ?: return IpRange(iface.ipv4, iface.ipv4)
            val maskBits = iface.prefixLength.coerceIn(0, 32)
            val mask = if (maskBits == 0) 0L else (-1L shl (32 - maskBits)) and 0xFFFFFFFFL
            val network = ipLong and mask
            val broadcast = network or (mask.inv() and 0xFFFFFFFFL)
            val first = if (maskBits >= 31) network else network + 1
            val last = if (maskBits >= 31) broadcast else broadcast - 1
            return IpRange(first.toIpString(), last.toIpString())
        }
    }
}

private fun String.toLong(): Long? {
    val parts = split('.')
    if (parts.size != 4) return null
    var result = 0L
    for (part in parts) {
        val n = part.toIntOrNull() ?: return null
        if (n !in 0..255) return null
        result = (result shl 8) or n.toLong()
    }
    return result
}

private fun Long.toIpString(): String =
    "${(this shr 24) and 0xFF}.${(this shr 16) and 0xFF}.${(this shr 8) and 0xFF}.${this and 0xFF}"
