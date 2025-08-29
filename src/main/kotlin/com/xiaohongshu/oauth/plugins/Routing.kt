package com.xiaohongshu.oauth.plugins

import com.xiaohongshu.oauth.routes.oauthRouting
import com.xiaohongshu.oauth.routes.managementRouting
import io.ktor.server.application.*
import io.ktor.server.http.content.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import kotlinx.serialization.Serializable

@Serializable
data class HealthResponse(val status: String, val timestamp: Long)

fun Application.configureRouting() {
    routing {
        // 静态文件服务
        staticResources("/static", "static")
        
        // OAuth API 路由
        oauthRouting()
        
        // 管理 API 路由
        managementRouting()
        
        // 健康检查端点
        get("/health") {
            call.respond(HealthResponse("ok", System.currentTimeMillis()))
        }
    }
}