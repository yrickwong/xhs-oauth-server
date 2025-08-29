package com.xiaohongshu.oauth.plugins

import com.auth0.jwt.JWT
import com.auth0.jwt.algorithms.Algorithm
import com.xiaohongshu.oauth.models.response.ErrorResponse
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.auth.*
import io.ktor.server.auth.jwt.*
import io.ktor.server.plugins.statuspages.*
import io.ktor.server.response.*

fun Application.configureSecurity() {
    val jwtSecret = environment.config.property("oauth.jwt.secret").getString()
    val jwtIssuer = environment.config.property("oauth.jwt.issuer").getString()
    val jwtAudience = environment.config.property("oauth.jwt.audience").getString()
    
    install(Authentication) {
        jwt("auth-jwt") {
            verifier(
                JWT.require(Algorithm.HMAC256(jwtSecret))
                    .withIssuer(jwtIssuer)
                    .withAudience(jwtAudience)
                    .build()
            )
            
            validate { credential ->
                val tokenType = credential.payload.getClaim("type").asString()
                if (tokenType == "access_token" && credential.payload.audience.contains(jwtAudience)) {
                    JWTPrincipal(credential.payload)
                } else {
                    null
                }
            }
            
            challenge { _, _ ->
                call.respond(
                    HttpStatusCode.Unauthorized, 
                    ErrorResponse(
                        error = ErrorResponse.INVALID_GRANT,
                        errorDescription = "无效的访问令牌",
                        errorCode = ErrorResponse.ERROR_AUTH_FAILED
                    )
                )
            }
        }
    }
    
    install(StatusPages) {
        exception<Throwable> { call, cause ->
            val errorResponse = when (cause) {
                is IllegalArgumentException -> ErrorResponse(
                    error = ErrorResponse.INVALID_REQUEST,
                    errorDescription = cause.message ?: "请求参数无效",
                    errorCode = ErrorResponse.ERROR_INVALID_PARAMS
                )
                is SecurityException -> ErrorResponse(
                    error = ErrorResponse.ACCESS_DENIED,
                    errorDescription = cause.message ?: "访问被拒绝",
                    errorCode = ErrorResponse.ERROR_AUTH_FAILED
                )
                else -> ErrorResponse(
                    error = ErrorResponse.SERVER_ERROR,
                    errorDescription = "服务器内部错误",
                    errorCode = ErrorResponse.ERROR_UNKNOWN
                )
            }
            
            val statusCode = when (cause) {
                is IllegalArgumentException -> HttpStatusCode.BadRequest
                is SecurityException -> HttpStatusCode.Forbidden
                else -> HttpStatusCode.InternalServerError
            }
            
            call.respond(statusCode, errorResponse)
        }
    }
}