package run.mic.rio

import java.net.URI
import java.net.URLEncoder
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.nio.charset.StandardCharsets
import java.time.Duration

class PushDeerClient(
    private val pushKey: String,
    connectTimeout: Duration,
    private val requestTimeout: Duration,
) {
    private val client = HttpClient.newBuilder()
        .connectTimeout(connectTimeout)
        .build()

    fun push(text: String) {
        val request = HttpRequest.newBuilder(pushUri(text))
            .timeout(requestTimeout)
            .GET()
            .build()

        client.sendAsync(request, HttpResponse.BodyHandlers.discarding())
            .whenComplete { response, throwable ->
                when {
                    throwable != null -> System.err.println("PushDeer delivery failed: ${throwable.message}")
                    response.statusCode() !in 200..299 -> {
                        System.err.println("PushDeer delivery failed with HTTP ${response.statusCode()}")
                    }
                }
            }
    }

    private fun pushUri(text: String): URI {
        return URI.create(
            "https://api2.pushdeer.com/message/push" +
                "?pushkey=${pushKey.urlEncoded()}" +
                "&text=${text.urlEncoded()}",
        )
    }

    private fun String.urlEncoded(): String = URLEncoder.encode(this, StandardCharsets.UTF_8)
}
