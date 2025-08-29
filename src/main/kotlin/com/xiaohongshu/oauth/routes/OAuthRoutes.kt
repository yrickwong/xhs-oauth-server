package com.xiaohongshu.oauth.routes

import com.xiaohongshu.oauth.models.request.RefreshTokenRequest
import com.xiaohongshu.oauth.models.request.TokenRequest
import com.xiaohongshu.oauth.models.response.ErrorResponse
import com.xiaohongshu.oauth.services.OAuthService
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.auth.*
import io.ktor.server.auth.jwt.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

fun Route.oauthRouting() {
    val oauthService = OAuthService(application.environment.config)
    
    route("/oauth") {
        /**
         * POST /oauth/token - 获取访问令牌
         * 
         * 支持 application/json 和 application/x-www-form-urlencoded 两种请求格式
         * 与 Android SDK 完全兼容
         */
        post("/token") {
            try {
                val contentType = call.request.contentType()
                
                val tokenRequest = when {
                    contentType.match(ContentType.Application.Json) -> {
                        call.receive<TokenRequest>()
                    }
                    contentType.match(ContentType.Application.FormUrlEncoded) -> {
                        val parameters = call.receiveParameters()
                        TokenRequest(
                            grantType = parameters["grant_type"] ?: "authorization_code",
                            code = parameters["code"] ?: "",
                            clientId = parameters["client_id"] ?: "",
                            clientSecret = parameters["client_secret"] ?: "",
                            redirectUri = parameters["redirect_uri"],
                            codeVerifier = parameters["code_verifier"]
                        )
                    }
                    else -> {
                        call.respond(
                            HttpStatusCode.BadRequest,
                            ErrorResponse(
                                error = ErrorResponse.INVALID_REQUEST,
                                errorDescription = "不支持的Content-Type",
                                errorCode = ErrorResponse.ERROR_INVALID_PARAMS
                            )
                        )
                        return@post
                    }
                }
                
                val result = oauthService.exchangeCodeForToken(tokenRequest)
                
                result.fold(
                    onSuccess = { tokenResponse ->
                        call.respond(HttpStatusCode.OK, tokenResponse)
                    },
                    onFailure = { error ->
                        val errorResponse = when (error.message) {
                            "无效的授权码", "授权码已过期" -> ErrorResponse(
                                error = ErrorResponse.INVALID_GRANT,
                                errorDescription = error.message!!,
                                errorCode = ErrorResponse.ERROR_AUTH_FAILED
                            )
                            "无效的应用ID", "无效的应用密钥" -> ErrorResponse(
                                error = ErrorResponse.INVALID_CLIENT,
                                errorDescription = error.message!!,
                                errorCode = ErrorResponse.ERROR_AUTH_FAILED
                            )
                            "PKCE 验证失败", "缺少 PKCE 代码验证器", "无效的 PKCE 代码验证器" -> ErrorResponse(
                                error = ErrorResponse.INVALID_PKCE,
                                errorDescription = error.message!!,
                                errorCode = ErrorResponse.ERROR_AUTH_FAILED
                            )
                            else -> ErrorResponse(
                                error = ErrorResponse.SERVER_ERROR,
                                errorDescription = error.message ?: "未知错误",
                                errorCode = ErrorResponse.ERROR_UNKNOWN
                            )
                        }
                        call.respond(HttpStatusCode.BadRequest, errorResponse)
                    }
                )
            } catch (e: Exception) {
                call.respond(
                    HttpStatusCode.BadRequest,
                    ErrorResponse(
                        error = ErrorResponse.INVALID_REQUEST,
                        errorDescription = "请求格式错误: ${e.message}",
                        errorCode = ErrorResponse.ERROR_INVALID_PARAMS
                    )
                )
            }
        }
        
        /**
         * POST /oauth/refresh_token - 刷新访问令牌
         */
        post("/refresh_token") {
            try {
                val contentType = call.request.contentType()
                
                val refreshRequest = when {
                    contentType.match(ContentType.Application.Json) -> {
                        call.receive<RefreshTokenRequest>()
                    }
                    contentType.match(ContentType.Application.FormUrlEncoded) -> {
                        val parameters = call.receiveParameters()
                        RefreshTokenRequest(
                            grantType = parameters["grant_type"] ?: "refresh_token",
                            refreshToken = parameters["refresh_token"] ?: "",
                            clientId = parameters["client_id"] ?: "",
                            clientSecret = parameters["client_secret"] ?: ""
                        )
                    }
                    else -> {
                        call.respond(
                            HttpStatusCode.BadRequest,
                            ErrorResponse(
                                error = ErrorResponse.INVALID_REQUEST,
                                errorDescription = "不支持的Content-Type",
                                errorCode = ErrorResponse.ERROR_INVALID_PARAMS
                            )
                        )
                        return@post
                    }
                }
                
                val result = oauthService.refreshAccessToken(refreshRequest)
                
                result.fold(
                    onSuccess = { tokenResponse ->
                        call.respond(HttpStatusCode.OK, tokenResponse)
                    },
                    onFailure = { error ->
                        val errorResponse = when (error.message) {
                            "无效的刷新令牌", "刷新令牌已过期" -> ErrorResponse(
                                error = ErrorResponse.INVALID_GRANT,
                                errorDescription = error.message!!,
                                errorCode = ErrorResponse.ERROR_TOKEN_EXPIRED
                            )
                            "无效的应用ID", "无效的应用密钥" -> ErrorResponse(
                                error = ErrorResponse.INVALID_CLIENT,
                                errorDescription = error.message!!,
                                errorCode = ErrorResponse.ERROR_AUTH_FAILED
                            )
                            else -> ErrorResponse(
                                error = ErrorResponse.SERVER_ERROR,
                                errorDescription = error.message ?: "未知错误",
                                errorCode = ErrorResponse.ERROR_UNKNOWN
                            )
                        }
                        call.respond(HttpStatusCode.BadRequest, errorResponse)
                    }
                )
            } catch (e: Exception) {
                call.respond(
                    HttpStatusCode.BadRequest,
                    ErrorResponse(
                        error = ErrorResponse.INVALID_REQUEST,
                        errorDescription = "请求格式错误: ${e.message}",
                        errorCode = ErrorResponse.ERROR_INVALID_PARAMS
                    )
                )
            }
        }
        
        /**
         * GET /oauth/userinfo - 获取用户信息
         * 
         * 需要有效的访问令牌，支持 Bearer 认证
         */
        authenticate("auth-jwt") {
            get("/userinfo") {
                try {
                    // 从 Authorization header 获取访问令牌
                    val authHeader = call.request.headers["Authorization"]
                    val accessToken = authHeader?.removePrefix("Bearer ")
                    
                    if (accessToken.isNullOrBlank()) {
                        call.respond(
                            HttpStatusCode.Unauthorized,
                            ErrorResponse(
                                error = ErrorResponse.INVALID_GRANT,
                                errorDescription = "缺少访问令牌",
                                errorCode = ErrorResponse.ERROR_AUTH_FAILED
                            )
                        )
                        return@get
                    }
                    
                    val result = oauthService.getUserInfo(accessToken)
                    
                    result.fold(
                        onSuccess = { userInfo ->
                            call.respond(HttpStatusCode.OK, userInfo)
                        },
                        onFailure = { error ->
                            val errorResponse = when (error.message) {
                                "无效的访问令牌", "访问令牌已过期", "令牌已被撤销" -> ErrorResponse(
                                    error = ErrorResponse.EXPIRED_TOKEN,
                                    errorDescription = error.message!!,
                                    errorCode = ErrorResponse.ERROR_TOKEN_EXPIRED
                                )
                                else -> ErrorResponse(
                                    error = ErrorResponse.SERVER_ERROR,
                                    errorDescription = error.message ?: "未知错误",
                                    errorCode = ErrorResponse.ERROR_UNKNOWN
                                )
                            }
                            call.respond(HttpStatusCode.Unauthorized, errorResponse)
                        }
                    )
                } catch (e: Exception) {
                    call.respond(
                        HttpStatusCode.InternalServerError,
                        ErrorResponse(
                            error = ErrorResponse.SERVER_ERROR,
                            errorDescription = "服务器内部错误: ${e.message}",
                            errorCode = ErrorResponse.ERROR_UNKNOWN
                        )
                    )
                }
            }
        }
        
        /**
         * GET /oauth/authorize - 授权页面 (用于测试)
         * 
         * 在实际的小红书应用中，这个页面是在小红书App内显示的
         * 这里提供一个简单的测试页面
         */
        get("/authorize") {
            val clientId = call.request.queryParameters["client_id"]
            val redirectUri = call.request.queryParameters["redirect_uri"]
            val scope = call.request.queryParameters["scope"] ?: "basic_info,user_profile"
            val state = call.request.queryParameters["state"]
            val codeChallenge = call.request.queryParameters["code_challenge"]
            val codeChallengeMethod = call.request.queryParameters["code_challenge_method"]
            
            if (clientId.isNullOrBlank()) {
                call.respond(
                    HttpStatusCode.BadRequest,
                    ErrorResponse(
                        error = ErrorResponse.INVALID_REQUEST,
                        errorDescription = "缺少client_id参数",
                        errorCode = ErrorResponse.ERROR_INVALID_PARAMS
                    )
                )
                return@get
            }
            
            // 生成测试授权码（在真实环境中，这个过程需要用户交互）
            val result = oauthService.generateAuthCode(
                appId = clientId,
                userId = "test_user_123", // 使用默认测试用户
                scopes = scope,
                redirectUri = redirectUri,
                codeChallenge = codeChallenge,
                codeChallengeMethod = codeChallengeMethod,
                state = state
            )
            
            result.fold(
                onSuccess = { authCode ->
                    if (!redirectUri.isNullOrBlank()) {
                        val separator = if (redirectUri.contains("?")) "&" else "?"
                        val stateParam = if (state != null) "&state=$state" else ""
                        call.respondRedirect("$redirectUri${separator}code=$authCode$stateParam")
                    } else {
                        call.respond(HttpStatusCode.OK, mapOf("code" to authCode, "state" to state))
                    }
                },
                onFailure = { error ->
                    call.respond(
                        HttpStatusCode.BadRequest,
                        ErrorResponse(
                            error = ErrorResponse.INVALID_REQUEST,
                            errorDescription = error.message ?: "授权失败",
                            errorCode = ErrorResponse.ERROR_AUTH_FAILED
                        )
                    )
                }
            )
        }
    }
}