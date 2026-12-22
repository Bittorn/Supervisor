package com.windtempos.censor

import com.windtempos.SupervisorCommon
import com.windtempos.config.ConfigHandler
import com.windtempos.webhook.DiscordWebhook
import net.minecraft.network.chat.Component
import net.minecraft.network.protocol.game.ServerboundChatPacket
import net.minecraft.server.MinecraftServer
import net.minecraft.server.level.ServerPlayer
import net.minecraft.server.players.UserBanListEntry
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo

object CensorHandler {
    const val CENSOR_FORMAT: String = """
    §l§c[MESSAGE FLAGGED BY CENSOR]§r
    
    §bYour original message:§r
    %s
    
    §bMaximum severity:§r
    %s
    
    """.trimIndent()

    enum class CensorAction {
        NONE,
        LOG,
        BLOCK,
        KICK,
        BAN
    }

    @JvmStatic
    fun processMessage(packet: ServerboundChatPacket, ci: CallbackInfo, player: ServerPlayer) {
        if (ConfigHandler.config.debug) SupervisorCommon.LOGGER.debug("Received chat message: {}", packet.message())

        // Check if Censor is enabled
        if (!ConfigHandler.config.enableCensor) {
            if (ConfigHandler.config.debug) SupervisorCommon.LOGGER.debug("Censor is disabled, returning")
            return
        }

        // Allow mods and ops to bypass chat filter (unless disabled)
        if (player.server.getProfilePermissions(player.gameProfile) >= ConfigHandler.config.filterBypassPermissionLevel
            && ConfigHandler.config.filterBypassPermissionLevel != 0
        ) {
            if (ConfigHandler.config.debug) SupervisorCommon.LOGGER.debug("Player has bypass permission, returning")
            return
        }

        val chatMessage = ChatMessage(packet.message())

        if (isSingleplayerOrHost(player)) return

        if (ConfigHandler.config.debug) SupervisorCommon.LOGGER.debug("Finished processing message, acting")

        processAction(
            player,
            chatMessage,
            ci
        )
    }

    private fun processAction(player: ServerPlayer, chatMessage: ChatMessage, ci: CallbackInfo) {

        // TODO replace with configurable message
        val messageToPlayer: Component = Component.literal(
            String.format(
                CENSOR_FORMAT,
                chatMessage.message,
                chatMessage.censorAction
            )
        )

        if (chatMessage.censorAction > CensorAction.NONE) {
            logMessage(player, chatMessage)
        }

        if (chatMessage.censorAction > CensorAction.LOG) {
            // If message is flagged, then do not continue with vanilla behaviour
            ci.cancel()
            player.sendSystemMessage(messageToPlayer)
        }

        when (chatMessage.censorAction) {
            CensorAction.KICK -> kickPlayer(messageToPlayer, player)
            CensorAction.BAN -> banPlayer(messageToPlayer, player)
            else -> {}
        }
    }

    private fun isSingleplayerOrHost(player: ServerPlayer): Boolean {
        val server: MinecraftServer = player.server
        if (!server.isPublished) {
            if (ConfigHandler.config.debug) SupervisorCommon.LOGGER.debug("Game is singleplayer, return")
            return true
        }

        if (server.isSingleplayerOwner(player.gameProfile)) {
            if (ConfigHandler.config.debug) SupervisorCommon.LOGGER.debug("Player is owner, returning")
            return true
        }
        return false
    }

    private fun logMessage(player: ServerPlayer, chatMessage: ChatMessage) {
        DiscordWebhook.reportPlayerMessage(player, chatMessage)
    }

    private fun kickPlayer(messageToPlayer: Component, player: ServerPlayer) {
        player.connection.disconnect(messageToPlayer)
    }

    private fun banPlayer(messageToPlayer: Component, player: ServerPlayer) {
        val server: MinecraftServer = player.server
        val banList = server.playerList.bans
        val banListEntry =
            UserBanListEntry(player.gameProfile, null, SupervisorCommon.MODID, null, messageToPlayer.string)
        banList.add(banListEntry)

        // Probably not needed, just ripped directly from vanilla code
        val online = server.playerList.getPlayer(player.getUUID())
        online?.connection?.disconnect(messageToPlayer)
    }
}