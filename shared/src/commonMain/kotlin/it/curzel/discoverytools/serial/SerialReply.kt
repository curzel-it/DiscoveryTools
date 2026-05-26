package it.curzel.discoverytools.serial

import it.curzel.discoverytools.util.toHexString

data class SerialReply(
    val port: SerialPort,
    val config: SerialConfig,
    val data: ByteArray,
) {
    fun asText(): String = data.decodeToString()
    fun asHex(): String = data.toHexString()
}
