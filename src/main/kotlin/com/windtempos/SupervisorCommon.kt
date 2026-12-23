package com.windtempos

import com.mojang.authlib.GameProfile
import com.windtempos.api.APIHandler
import com.windtempos.config.ConfigHandler
import net.minecraft.server.MinecraftServer
import org.slf4j.Logger
import org.slf4j.LoggerFactory

object SupervisorCommon {

    // This logger is used to write text to the console and the log file.
    // It is considered best practice to use your mod id as the logger's name.
    // That way, it's clear which mod wrote info, warnings, and errors.
    const val MODID: String = "supervisor"
    val LOGGER: Logger = LoggerFactory.getLogger(MODID)
    lateinit var SERVER: MinecraftServer

    @Suppress("unused") const val VERSION: String = /*$ mod_version*/"21.1.1-alpha.1";
    @Suppress("unused") const val MINECRAFT: String = /*$ minecraft*/"1.21.1";

    fun init() {
        LOGGER.info("Initialising...")

        if (ConfigHandler.config.enableWebhook) {
            if (ConfigHandler.config.webhookUrl.isBlank()) {
                LOGGER.warn("Discord webhook is enabled, but the URL is empty!")
            } else {
                LOGGER.info("Discord webhook is enabled")
            }
        }

        if (ConfigHandler.config.enableCensor) {
            if (
                ConfigHandler.config.logActions.isEmpty()
                && ConfigHandler.config.blockActions.isEmpty()
                && ConfigHandler.config.kickActions.isEmpty()
                && ConfigHandler.config.banActions.isEmpty()
                ) {
                LOGGER.warn("Censor is enabled, but no rules are specified!")
            } else {
                LOGGER.info("Censor is enabled")
            }
        }

        if (ConfigHandler.config.enableApi) {
            APIHandler.startServer()
        }

        LOGGER.info("Initialised successfully")
    }

    fun onServerStartup(server: MinecraftServer) {
        SERVER = server
    }

    fun onServerShutdown() {
        APIHandler.stopServer()
    }
}
