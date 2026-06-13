package run.mic.rio

import org.graylog2.syslog4j.server.SyslogServer
import org.graylog2.syslog4j.server.impl.net.udp.UDPNetSyslogServerConfig
import java.util.concurrent.CountDownLatch

fun main(args: Array<String>) {
    val config = AppConfig.from(args)
    val pushDeer = PushDeerClient(
        pushKey = config.pushKey,
        connectTimeout = config.connectTimeout,
        requestTimeout = config.requestTimeout,
    )

    val server = SyslogServer.getInstance(config.protocol)
    val serverConfig = server.config
    serverConfig.host = config.host
    serverConfig.port = config.port
    serverConfig.isUseDaemonThread = false
    serverConfig.removeAllEventHandlers()

    if (serverConfig is UDPNetSyslogServerConfig) {
        serverConfig.maxMessageSize = config.maxMessageSize
    }

    serverConfig.addEventHandler(
        PushDeerSyslogEventHandler(
            pushDeer = pushDeer,
            allowedLogTypes = config.allowedLogTypes,
        ),
    )

    Runtime.getRuntime().addShutdownHook(
        Thread {
            SyslogServer.destroyInstance(server)
        },
    )

    SyslogServer.getThreadedInstance(config.protocol)
    println("Syslog server listening on ${config.host ?: "0.0.0.0"}:${config.port}/${config.protocol}; forwarding to PushDeer")

    CountDownLatch(1).await()
}
