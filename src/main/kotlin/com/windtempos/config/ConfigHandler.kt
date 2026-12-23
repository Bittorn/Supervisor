package com.windtempos.config

/*? if fabric {*/
/*import net.fabricmc.loader.api.FabricLoader;
*//*?} else {*/
import net.neoforged.fml.loading.FMLPaths;
/*?}*/

import com.windtempos.SupervisorCommon
import kotlinx.serialization.json.Json
import java.io.File
import java.nio.file.Path

object ConfigHandler {

    lateinit var config: ConfigFile
    const val CONFIG_FILE_NAME: String = "supervisor.json"
    val jsonSerializer = Json {
        isLenient = true
        ignoreUnknownKeys = true
        coerceInputValues = true
        encodeDefaults = true
        prettyPrint = true
    }

    /*? if fabric {*/
    /*val configDir: Path = FabricLoader.getInstance().configDir
    *//*?} else {*/
    val configDir: Path = FMLPaths.CONFIGDIR.get()
    /*?}*/

    init {
        SupervisorCommon.LOGGER.info("Initialising mod config...")
        readOrCreateConfig()
        SupervisorCommon.LOGGER.info("Mod config initialised successfully")
    }

    fun readOrCreateConfig() {
        SupervisorCommon.LOGGER.info("Reading config...")
        val file: File = configDir.resolve(CONFIG_FILE_NAME).toFile()

        if (!file.exists()) {
            SupervisorCommon.LOGGER.info("Config file doesn't exist, initialising new")
            config = ConfigFile()
            writeConfig()
        }
        else {
            config = jsonSerializer.decodeFromString<ConfigFile>(file.readText())
        }
    }

    fun writeConfig() {
        SupervisorCommon.LOGGER.info("Writing config...")
        try {
            val file = configDir.resolve(CONFIG_FILE_NAME).toFile()
            file.writeText(jsonSerializer.encodeToString(config))

            SupervisorCommon.LOGGER.info("File successfully written to ${file.toPath()}")
        } catch (e: Error) {
            SupervisorCommon.LOGGER.error("Could not write config file", e)
        }
    }

}