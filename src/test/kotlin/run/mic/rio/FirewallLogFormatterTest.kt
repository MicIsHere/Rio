package run.mic.rio

import kotlin.test.Test
import kotlin.test.assertEquals

class FirewallLogFormatterTest {
    @Test
    fun `formats known firewall fields in configured order`() {
        val message = "Type=traffic Protocol=TCP SourceIP=10.0.0.1 DestinationIP=10.0.0.2 ApplicationName=HTTPS PolicyName=allow-web"

        assertEquals(
            """
            type: traffic
            protocol: TCP
            source-ip: 10.0.0.1
            destination-ip: 10.0.0.2
            security-policy: allow-web
            application: HTTPS
            """.trimIndent(),
            FirewallLogFormatter.format(message),
        )
    }

    @Test
    fun `extracts log type from Type or LogType`() {
        assertEquals("traffic", FirewallLogFormatter.logType("Type=traffic SourceIP=10.0.0.1"))
        assertEquals("threat", FirewallLogFormatter.logType("LogType=threat SourceIP=10.0.0.1"))
    }

    @Test
    fun `extracts huawei style log name as type fallback`() {
        val message = "10:46:18+08:00 Eudemon1000E-M %%01ATK/4/FIREWALLATCK(l)[41]"

        assertEquals("FIREWALLATCK", FirewallLogFormatter.logName(message))
        assertEquals("FIREWALLATCK", FirewallLogFormatter.logType(message))
        assertEquals(
            """
            module: ATK
            severity: 4
            name: FIREWALLATCK
            """.trimIndent(),
            FirewallLogFormatter.format(message),
        )
    }

    @Test
    fun `returns original message when no known fields are found`() {
        val message = "unstructured syslog message"

        assertEquals(message, FirewallLogFormatter.format(message))
    }
}
