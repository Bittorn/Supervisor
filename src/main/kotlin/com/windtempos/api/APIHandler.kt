package com.windtempos.api

import com.sun.net.httpserver.HttpServer
import com.windtempos.SupervisorCommon
import com.windtempos.api.handlers.PlayerInfoHandler
import com.windtempos.config.ConfigHandler
import java.io.IOException
import java.net.InetSocketAddress

object APIHandler {
    var port: Int = ConfigHandler.config.apiPort
    var server: HttpServer? = null

    fun startServer() {
        SupervisorCommon.LOGGER.info("Starting web server...")
        try {
            server = HttpServer.create(InetSocketAddress(port), 0)

            server?.createContext("/api/player", PlayerInfoHandler())

            server?.setExecutor(null)
            server?.start()

            SupervisorCommon.LOGGER.info("Web server is running on port $port")
        } catch (e: IOException) {
            SupervisorCommon.LOGGER.error("Error starting web server: ${e.message}")
        }
    }

    fun stopServer() {
        if (server == null) return

        SupervisorCommon.LOGGER.info("Stopping web server...")
        server!!.stop(5)
        SupervisorCommon.LOGGER.info("Web server has stopped")
    }
}