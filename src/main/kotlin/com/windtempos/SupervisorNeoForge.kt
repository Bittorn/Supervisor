package com.windtempos

//? if neoforge {
import com.windtempos.config.ConfigHandler
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.Mod
import net.neoforged.neoforge.common.NeoForge
import net.neoforged.neoforge.event.server.ServerStartingEvent
import net.neoforged.neoforge.event.server.ServerStoppingEvent

// See https://modrinth.com/mod/kotlin-lang-forge for the supported entrypoint forms
@Mod("supervisor")
object SupervisorNeoForge {
    init {
        SupervisorCommon.init()

        NeoForge.EVENT_BUS.addListener<ServerStartingEvent> { onServerStarting(it) }
        NeoForge.EVENT_BUS.addListener<ServerStoppingEvent> { onServerStopping() }
    }

    @SubscribeEvent
    fun onServerStarting(event: ServerStartingEvent) {
        if (ConfigHandler.config.debug) SupervisorCommon.LOGGER.info("NeoForge server starting event called")
        SupervisorCommon.onServerStartup(event.server)
    }

    @SubscribeEvent
    fun onServerStopping() {
        if (ConfigHandler.config.debug) SupervisorCommon.LOGGER.info("NeoForge server stopping event called")
        SupervisorCommon.onServerShutdown()
    }
}
//?}
