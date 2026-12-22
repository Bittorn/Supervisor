package com.windtempos.config

/*? if fabric {*/
/*import net.fabricmc.loader.api.FabricLoader;
*//*?} else {*/
import net.neoforged.fml.loading.FMLPaths;
/*?}*/

import com.akuleshov7.ktoml.Toml
import com.windtempos.SupervisorCommon
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import java.io.File
import java.io.FileNotFoundException
import java.nio.file.Path

object ConfigHandler {

    lateinit var config: ConfigFile

    /*? if fabric {*/
    /*val configDir: Path = FabricLoader.getInstance().configDir
    *//*?} else {*/
    val configDir: Path = FMLPaths.CONFIGDIR.get()
    /*?}*/

    init {
        SupervisorCommon.LOGGER.info("Initialising mod config...")

        readOrCreateConfig()
        writeConfig()

        SupervisorCommon.LOGGER.info("Mod config initialised successfully")
    }

    fun readOrCreateConfig() {
        val file = configDir.resolve("supervisor.toml").toFile()

        config = if (file.exists()) Toml.decodeFromString<ConfigFile>(file.readText()) else ConfigFile()
    }

    fun writeConfig() {
        try {
            val file = configDir.resolve("supervisor.toml").toFile()
            file.writeText(Toml.encodeToString(config))
        } catch (e: Error) {
            SupervisorCommon.LOGGER.error("Could not write config file", e)
        }
    }

}