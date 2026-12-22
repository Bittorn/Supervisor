package com.windtempos.webhook

import com.windtempos.censor.ChatMessage
import com.windtempos.config.ConfigHandler
import net.minecraft.server.level.ServerPlayer
import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.time.Duration
import java.time.OffsetDateTime
import java.util.function.Consumer
import kotlin.text.isBlank
import kotlin.text.replace
import kotlin.text.trimIndent
import kotlin.use

object DiscordWebhook {
    const val MESSAGE_FORMAT = """
        {
            "embeds": [
                {
                    "title": "Flagged message",
                    "description": "%s",
                    "color": 4645612,
                    "fields": [
                        {
                            "name": "Number of flags",
                            "value": "%,d"
                        },
                        {
                            "name": "Action taken",
                            "value": "%s"
                        },
                        {
                            "name": "Player",
                            "value": "%s",
                            "inline": true
                        },
                        {
                            "name": "UUID",
                            "value": "%s",
                            "inline": true
                        }
                    ],
                    "thumbnail": {
                        "url": "https://minotar.net/helm/%s"
                    },
                    "footer": {
                        "text": "Supervisor"
                    },
                    "timestamp": "%s"
                }
            ]
        }
        """.trimIndent()

    fun reportPlayerMessage(player: ServerPlayer, chatMessage: ChatMessage) {
        val username = player.name.string
        val playerUUID: String? = player.stringUUID

        val content = String.format(
            MESSAGE_FORMAT,
            chatMessage.message.replace(regex = Regex("§n"), replacement = "__").replace("§r", "__"),
            chatMessage.matches.size,
            chatMessage.censorAction,
            username,
            playerUUID,
            playerUUID,
            OffsetDateTime.now()
        )

        sendWebhook(content)
    }

    private fun sendWebhook(content: String) {
        val webhookURL: String = ConfigHandler.config.webhookUrl

        if (webhookURL.isBlank() or !ConfigHandler.config.enableWebhook) return

        HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(3)).build().use { client ->
            val request = HttpRequest.newBuilder()
                .uri(URI.create(ConfigHandler.config.webhookUrl))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(content))
                .build()
            // Send asynchronously
            val future = client.sendAsync<String?>(request, HttpResponse.BodyHandlers.ofString())
            future.thenAccept(Consumer { }) // why do this?
        }
    }
}