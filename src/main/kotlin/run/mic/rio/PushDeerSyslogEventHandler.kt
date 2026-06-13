package run.mic.rio

import org.graylog2.syslog4j.server.SyslogServerEventIF
import org.graylog2.syslog4j.server.SyslogServerIF
import org.graylog2.syslog4j.server.SyslogServerSessionlessEventHandlerIF
import java.net.SocketAddress
import java.nio.charset.Charset
import java.nio.charset.StandardCharsets

class PushDeerSyslogEventHandler(
    private val pushDeer: PushDeerClient,
    private val allowedLogTypes: Set<String>,
) : SyslogServerSessionlessEventHandlerIF {
    override fun initialize(syslogServer: SyslogServerIF) = Unit

    override fun destroy(syslogServer: SyslogServerIF) = Unit

    override fun event(
        syslogServer: SyslogServerIF,
        socketAddress: SocketAddress,
        event: SyslogServerEventIF,
    ) {
        val parsedMessage: String? = event.message
        val text = parsedMessage?.takeIf { it.isNotBlank() } ?: event.rawText()
        if (!isAllowedLogType(text)) {
            return
        }

        pushDeer.push(FirewallLogFormatter.format(text))
    }

    override fun exception(
        syslogServer: SyslogServerIF,
        socketAddress: SocketAddress,
        exception: Exception,
    ) {
        System.err.println("Syslog server error from $socketAddress: ${exception.message}")
    }

    private fun isAllowedLogType(text: String): Boolean {
        if (allowedLogTypes.isEmpty()) {
            return true
        }

        val logType = FirewallLogFormatter.logType(text)?.lowercase()
        return logType in allowedLogTypes
    }

    private fun SyslogServerEventIF.rawText(): String {
        val charset = charSet?.let(Charset::forName) ?: StandardCharsets.UTF_8
        return String(raw, charset)
    }
}
