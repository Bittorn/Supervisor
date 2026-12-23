package com.windtempos

//? if fabric {
/*import dev.kikugie.fletching_table.fabric.Entrypoint
import net.fabricmc.api.ModInitializer
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerWorldEvents

@Entrypoint
object SupervisorFabric : ModInitializer {
    override fun onInitialize() {
        // This code runs as soon as Minecraft is in a mod-load-ready state.
        // However, some things (like resources) may still be uninitialized.
        // Proceed with mild caution.
        SupervisorCommon.init()

        ServerLifecycleEvents.SERVER_STARTING.register {
            SupervisorCommon.onServerStartup(it)
        }

        ServerLifecycleEvents.SERVER_STOPPING.register {
            SupervisorCommon.onServerShutdown()
        }
    }
}
*///?}
