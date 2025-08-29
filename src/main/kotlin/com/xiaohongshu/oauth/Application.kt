package com.xiaohongshu.oauth

import com.xiaohongshu.oauth.plugins.*
import io.ktor.server.application.*

fun main(args: Array<String>) {
    io.ktor.server.netty.EngineMain.main(args)
}

fun Application.module() {
    configureSerialization()
    configureDatabase()
    configureSecurity()
    configureHTTP()
    configureMonitoring()
    configureRouting()
}