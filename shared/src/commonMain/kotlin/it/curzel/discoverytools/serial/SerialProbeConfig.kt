package it.curzel.discoverytools.serial

data class SerialProbeConfig(
    val payload: ByteArray,
    val timeoutMs: Int = 500,
    val expectedResponse: ByteArray? = null,
)
