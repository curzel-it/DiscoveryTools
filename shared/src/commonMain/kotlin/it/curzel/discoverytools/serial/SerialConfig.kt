package it.curzel.discoverytools.serial

enum class Parity { NONE, ODD, EVEN }

data class SerialConfig(
    val baudRate: Int,
    val dataBits: Int = 8,
    val stopBits: Int = 1,
    val parity: Parity = Parity.NONE,
) {
    override fun toString(): String =
        "$baudRate ${dataBits}${parity.name.first()}$stopBits"

    companion object {
        val autoBaudRates = listOf(9600, 19200, 38400, 57600, 115200)
        val autoDataBits = listOf(7, 8)
        val autoParities = listOf(Parity.NONE, Parity.ODD, Parity.EVEN)
        val autoStopBits = listOf(1, 2)

        val allBaudRates = autoBaudRates
        val allDataBits = listOf(5, 6, 7, 8)
        val allParities = Parity.entries.toList()
        val allStopBits = listOf(1, 2)

        fun expand(
            baudRate: Int? = null,
            dataBits: Int? = null,
            parity: Parity? = null,
            stopBits: Int? = null,
        ): List<SerialConfig> {
            val bauds = baudRate?.let { listOf(it) } ?: autoBaudRates
            val datas = dataBits?.let { listOf(it) } ?: autoDataBits
            val parities = parity?.let { listOf(it) } ?: autoParities
            val stops = stopBits?.let { listOf(it) } ?: autoStopBits
            return bauds.flatMap { b ->
                datas.flatMap { d ->
                    parities.flatMap { p ->
                        stops.map { s -> SerialConfig(b, d, s, p) }
                    }
                }
            }
        }
    }
}
