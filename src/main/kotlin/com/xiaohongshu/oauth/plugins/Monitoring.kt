package com.xiaohongshu.oauth.plugins

import io.ktor.server.application.*
import io.ktor.server.plugins.callid.*

fun Application.configureMonitoring() {
    install(CallId) {
        header("X-Request-Id")
        verify { callId: String ->
            callId.isNotEmpty()
        }
    }
}