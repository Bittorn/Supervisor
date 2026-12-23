package com.windtempos.api.handlers

import com.google.gson.Gson
import com.mojang.authlib.GameProfile
import com.sun.net.httpserver.HttpExchange
import com.sun.net.httpserver.HttpHandler
import com.windtempos.SupervisorCommon
import com.windtempos.api.responses.PlayerInfoResponse
import com.windtempos.seen.SeenHandler
import java.net.URLDecoder
import java.nio.charset.StandardCharsets
import java.util.*

class PlayerInfoHandler : HttpHandler {
    override fun handle(exchange: HttpExchange) {
        val os = exchange.responseBody
        val path = exchange.requestURI.getPath()

        SupervisorCommon.LOGGER.debug("API request [${exchange.remoteAddress.toString().substring(1)}]: $path")

        val prefix = "/api/player/"

        if (!path.startsWith(prefix)) {
            exchange.sendResponseHeaders(404, -1)
            return
        }


        // in case the name has strange characters (which it won't, but IDGAF)
        val player = URLDecoder.decode(
            path.substring(prefix.length),
            StandardCharsets.UTF_8
        )

        if (player.isEmpty()) {
            exchange.sendResponseHeaders(404, -1)
            return
        }

        val pir = PlayerInfoResponse()

        // will never be null
        val profileOptional: Optional<GameProfile?> =
            SupervisorCommon.SERVER.profileCache?.get(player)!!
        if (profileOptional.isEmpty) {
            exchange.sendResponseHeaders(404, -1)
            return
        }

        val profile = profileOptional.get()

        pir.name = profile.name
        pir.seen = getPlayerSeen(profile)
        pir.online = isPlayerOnline(profile)

        val gson = Gson()
        val response = gson.toJson(pir)

        exchange.sendResponseHeaders(200, response.length.toLong())
        os.write(response.toByteArray())
        os.close()
    }

    private fun getPlayerSeen(profile: GameProfile): String {
//        if (SupervisorCommon.SERVER.getProfilePermissions(profile) >= ConfigH.onlineBypassPermissionLevel
//            && ConfigCache.onlineBypassPermissionLevel !== 0
//        ) {
//            return null
//        }

        return SeenHandler.getFormattedPlayerSeen(profile)
    }

    private fun isPlayerOnline(gameProfile: GameProfile): Boolean {
//        return Supervisor.SERVER.getProfilePermissions(profile) < ConfigCache.onlineBypassPermissionLevel
//                || ConfigCache.onlineBypassPermissionLevel === 0
        return SupervisorCommon.SERVER.playerList.getPlayer(gameProfile.id) != null
    }
}