package com.windtempos

import org.slf4j.Logger
import org.slf4j.LoggerFactory

object SupervisorCommon {
    // This logger is used to write text to the console and the log file.
    // It is considered best practice to use your mod id as the logger's name.
    // That way, it's clear which mod wrote info, warnings, and errors.
    val LOGGER: Logger = LoggerFactory.getLogger("supervisor")
    @Suppress("unused") const val VERSION: String = /*$ mod_version*/ "0.1.0"
    @Suppress("unused") const val MINECRAFT: String = /*$ minecraft*/ "1.21.1"

    fun init() {
        LOGGER.info("Hello Supervisor!")
    }
}
