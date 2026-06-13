package run.mic.rio

object FirewallLogFormatter {
    private val fields = listOf(
        Field("type", "Type"),
        Field("type", "LogType"),
        Field("ip-version", "IPVer"),
        Field("protocol", "Protocol"),
        Field("source-ip", "SourceIP"),
        Field("source-port", "SourcePort"),
        Field("destination-ip", "DestinationIP"),
        Field("destination-port", "DestinationPort"),
        Field("source-nat-ip", "SourceNatIP"),
        Field("source-nat-port", "SourceNatPort"),
        Field("destination-nat-ip", "DestinationNatIP"),
        Field("destination-nat-port", "DestinationNatPort"),
        Field("begin-time", "BeginTime"),
        Field("end-time", "EndTime"),
        Field("send-packets", "SendPkts"),
        Field("send-bytes", "SendBytes"),
        Field("receive-packets", "RcvPkts"),
        Field("receive-bytes", "RcvBytes"),
        Field("source-vpn-ID", "SourceVpnID"),
        Field("destination-vpn-ID", "DestinationVpnID"),
        Field("security-policy", "PolicyName"),
        Field("user", "UserName"),
        Field("user-group", "UserGroup"),
        Field("source-zone", "SourceZone"),
        Field("destination-zone", "DestinationZone"),
        Field("vsys", "VsysName"),
        Field("close-reason", "CloseReason"),
        Field("application", "ApplicationName"),
    )

    private val keyValueRegex = Regex("""([A-Za-z][A-Za-z0-9]*)=("[^"]*"|'[^']*'|\S*)""")
    private val huaweiHeaderRegex = Regex("""%%\d*([A-Z0-9]+)/(\d+)/([A-Z0-9_]+)""")

    fun format(message: String): String {
        val values = parseValues(message)
        val header = parseHuaweiHeader(message)
        val seenNames = mutableSetOf<String>()
        val lines = mutableListOf<String>()

        header?.let {
            lines += "module: ${it.module}"
            lines += "severity: ${it.severity}"
            lines += "name: ${it.name}"
            seenNames += "module"
            seenNames += "severity"
            seenNames += "name"
        }

        lines += fields.mapNotNull { field ->
            values[field.key]?.takeIf { it.isNotBlank() }?.let { value ->
                "${field.name}: $value".takeIf { seenNames.add(field.name) }
            }
        }

        return lines.takeIf { it.isNotEmpty() }?.joinToString("\n") ?: message
    }

    fun logType(message: String): String? {
        val values = parseValues(message)
        return values["Type"]
            ?: values["LogType"]
            ?: values["type"]
            ?: values["logtype"]
            ?: parseHuaweiHeader(message)?.name
    }

    fun logName(message: String): String? {
        return parseHuaweiHeader(message)?.name
    }

    private fun parseValues(message: String): Map<String, String> {
        return keyValueRegex.findAll(message)
            .associate { match ->
                val key = match.groupValues[1]
                val value = match.groupValues[2].trimMatchingQuotes()
                key to value
            }
    }

    private fun parseHuaweiHeader(message: String): HuaweiHeader? {
        val match = huaweiHeaderRegex.find(message) ?: return null
        return HuaweiHeader(
            module = match.groupValues[1],
            severity = match.groupValues[2],
            name = match.groupValues[3],
        )
    }

    private fun String.trimMatchingQuotes(): String {
        return if (length >= 2 && ((first() == '"' && last() == '"') || (first() == '\'' && last() == '\''))) {
            substring(1, lastIndex)
        } else {
            this
        }
    }

    private data class Field(
        val name: String,
        val key: String,
    )

    private data class HuaweiHeader(
        val module: String,
        val severity: String,
        val name: String,
    )
}
