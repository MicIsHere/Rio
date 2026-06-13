package run.mic.rio

import java.time.Duration

data class AppConfig(
    val pushKey: String,
    val protocol: String,
    val host: String?,
    val port: Int,
    val maxMessageSize: Int,
    val allowedLogTypes: Set<String>,
    val connectTimeout: Duration,
    val requestTimeout: Duration,
) {
    companion object {
        fun from(args: Array<String>): AppConfig {
            val options = Args.parse(args)
            if (options.hasFlag("help")) {
                printUsageAndExit()
            }

            val pushKey = options.value("pushkey")
                ?: options.value("push-key")
                ?: env("PUSHDEER_PUSHKEY")
                ?: printUsageAndExit("Missing required --pushkey or PUSHDEER_PUSHKEY.")

            val protocol = (options.value("protocol") ?: env("SYSLOG_PROTOCOL") ?: "udp").lowercase()
            require(protocol == "udp" || protocol == "tcp") {
                "Unsupported protocol '$protocol'. Use 'udp' or 'tcp'."
            }

            return AppConfig(
                pushKey = pushKey,
                protocol = protocol,
                host = options.value("host") ?: env("SYSLOG_HOST"),
                port = (options.value("port") ?: env("SYSLOG_PORT") ?: "5514").toInt(),
                maxMessageSize = (options.value("max-message-size") ?: env("SYSLOG_MAX_MESSAGE_SIZE") ?: "65535").toInt(),
                allowedLogTypes = parseLogTypes(
                    options.value("log-type")
                        ?: options.value("log-types")
                        ?: env("FIREWALL_LOG_TYPES"),
                ),
                connectTimeout = Duration.ofMillis(
                    (options.value("connect-timeout-ms") ?: env("PUSHDEER_CONNECT_TIMEOUT_MS") ?: "3000").toLong(),
                ),
                requestTimeout = Duration.ofMillis(
                    (options.value("request-timeout-ms") ?: env("PUSHDEER_REQUEST_TIMEOUT_MS") ?: "5000").toLong(),
                ),
            )
        }

        private fun env(name: String): String? = System.getenv(name)?.takeIf { it.isNotBlank() }

        private fun parseLogTypes(value: String?): Set<String> {
            return value
                ?.split(',')
                ?.map { it.trim().lowercase() }
                ?.filter { it.isNotEmpty() }
                ?.toSet()
                .orEmpty()
        }

        private fun printUsageAndExit(message: String? = null): Nothing {
            if (message != null) {
                System.err.println(message)
                System.err.println()
            }

            System.err.println(
                """
                Usage:
                  ./gradlew run --args="--pushkey <key> [options]"

                Options:
                  --pushkey <key>              Required. PushDeer push key. Can also use PUSHDEER_PUSHKEY.
                  --protocol <udp|tcp>         Syslog transport. Default: udp.
                  --host <address>             Local bind address. Default: all interfaces.
                  --port <port>                Local syslog port. Default: 5514.
                  --max-message-size <bytes>   UDP receive buffer size. Default: 65535.
                  --log-type <types>           Comma-separated Type/LogType allowlist. Can also use FIREWALL_LOG_TYPES.
                  --connect-timeout-ms <ms>    PushDeer connect timeout. Default: 3000.
                  --request-timeout-ms <ms>    PushDeer request timeout. Default: 5000.
                """.trimIndent(),
            )
            kotlin.system.exitProcess(if (message == null) 0 else 2)
        }
    }
}
