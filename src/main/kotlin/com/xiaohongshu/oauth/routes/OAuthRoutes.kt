package com.xiaohongshu.oauth.routes

import com.xiaohongshu.oauth.models.request.AuthInfoRequest
import com.xiaohongshu.oauth.models.request.AuthorizeRequest
import com.xiaohongshu.oauth.models.request.RefreshTokenRequest
import com.xiaohongshu.oauth.models.request.TokenRequest
import com.xiaohongshu.oauth.models.response.AuthInfoResponse
import com.xiaohongshu.oauth.models.response.AuthorizeResponse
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
    
    // 新的小红书API路径结构
    route("/api/sns/v1/oauth2") {
        
        /**
         * POST /api/sns/v1/oauth2/auth_info - 获取授权信息
         */
        post("/auth_info") {
            try {
                val request = call.receive<AuthInfoRequest>()
                val result = oauthService.getAuthInfo(request)
                
                result.fold(
                    onSuccess = { response ->
                        call.respond(HttpStatusCode.OK, response)
                    },
                    onFailure = { error ->
                        val errorResponse = AuthInfoResponse(
                            code = 1,
                            success = false,
                            msg = error.message ?: "获取授权信息失败",
                            data = null
                        )
                        call.respond(HttpStatusCode.BadRequest, errorResponse)
                    }
                )
            } catch (e: Exception) {
                val errorResponse = AuthInfoResponse(
                    code = 1,
                    success = false,
                    msg = "请求格式错误: ${e.message}",
                    data = null
                )
                call.respond(HttpStatusCode.BadRequest, errorResponse)
            }
        }
        
        /**
         * POST /api/sns/v1/oauth2/authorize - 用户授权确认
         */
        post("/authorize") {
            try {
                val request = call.receive<AuthorizeRequest>()
                val result = oauthService.authorizeUser(request)
                
                result.fold(
                    onSuccess = { response ->
                        call.respond(HttpStatusCode.OK, response)
                    },
                    onFailure = { error ->
                        val errorResponse = AuthorizeResponse(
                            code = 1,
                            success = false,
                            msg = error.message ?: "授权失败",
                            data = null
                        )
                        call.respond(HttpStatusCode.BadRequest, errorResponse)
                    }
                )
            } catch (e: Exception) {
                val errorResponse = AuthorizeResponse(
                    code = 1,
                    success = false,
                    msg = "请求格式错误: ${e.message}",
                    data = null
                )
                call.respond(HttpStatusCode.BadRequest, errorResponse)
            }
        }
        /**
         * POST /api/sns/v1/oauth2/access_token - 获取访问令牌
         */
        post("/access_token") {
            try {
                val request = call.receive<TokenRequest>()
                val result = oauthService.exchangeCodeForToken(request)
                
                result.fold(
                    onSuccess = { response ->
                        call.respond(HttpStatusCode.OK, response)
                    },
                    onFailure = { error ->
                        val errorResponse = com.xiaohongshu.oauth.models.response.TokenResponse(
                            code = 1,
                            success = false,
                            msg = error.message ?: "获取访问令牌失败",
                            data = null
                        )
                        call.respond(HttpStatusCode.BadRequest, errorResponse)
                    }
                )
            } catch (e: Exception) {
                val errorResponse = com.xiaohongshu.oauth.models.response.TokenResponse(
                    code = 1,
                    success = false,
                    msg = "请求格式错误: ${e.message}",
                    data = null
                )
                call.respond(HttpStatusCode.BadRequest, errorResponse)
            }
        }
        
        /**
         * POST /api/sns/v1/oauth2/refresh_token - 刷新访问令牌
         */
        post("/refresh_token") {
            try {
                val request = call.receive<RefreshTokenRequest>()
                val result = oauthService.refreshAccessToken(request)
                
                result.fold(
                    onSuccess = { response ->
                        call.respond(HttpStatusCode.OK, response)
                    },
                    onFailure = { error ->
                        val errorResponse = com.xiaohongshu.oauth.models.response.TokenResponse(
                            code = 1,
                            success = false,
                            msg = error.message ?: "刷新令牌失败",
                            data = null
                        )
                        call.respond(HttpStatusCode.BadRequest, errorResponse)
                    }
                )
            } catch (e: Exception) {
                val errorResponse = com.xiaohongshu.oauth.models.response.TokenResponse(
                    code = 1,
                    success = false,
                    msg = "请求格式错误: ${e.message}",
                    data = null
                )
                call.respond(HttpStatusCode.BadRequest, errorResponse)
            }
        }
    }
    
    // 保留v2路径用于用户信息接口
    route("/api/sns/v2/user") {
        /**
         * POST /api/sns/v2/user/account_info - 获取用户信息
         */
        post("/account_info") {
            try {
                // 假设请求体包含access_token
                val parameters = call.receiveText()
                val result = oauthService.getUserInfo(parameters)
                
                result.fold(
                    onSuccess = { userInfo ->
                        call.respond(HttpStatusCode.OK, userInfo)
                    },
                    onFailure = { error ->
                        call.respond(
                            HttpStatusCode.Unauthorized,
                            ErrorResponse(
                                error = ErrorResponse.EXPIRED_TOKEN,
                                errorDescription = error.message ?: "获取用户信息失败",
                                errorCode = ErrorResponse.ERROR_TOKEN_EXPIRED
                            )
                        )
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
    
    // 保留旧的oauth路径用于向后兼容
    route("/oauth") {
        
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
    
    // 标准OAuth路径 - 用于Demo App调用
    route("/oauth") {
        
        /**
         * POST /oauth/token - 获取访问令牌 (标准OAuth格式)
         */
        post("/token") {
            try {
                val contentType = call.request.contentType()
                
                // 支持表单和JSON两种格式
                val tokenRequest = if (contentType.match(ContentType.Application.FormUrlEncoded)) {
                    // 处理表单格式
                    val parameters = call.receiveParameters()
                    TokenRequest(
                        appId = parameters["client_id"] ?: "",
                        appSecret = parameters["client_secret"] ?: "",
                        code = parameters["code"] ?: "",
                        scopes = parameters["scope"]?.split(",")
                    )
                } else {
                    // 处理JSON格式
                    call.receive<TokenRequest>()
                }
                
                val result = oauthService.exchangeCodeForToken(tokenRequest)
                
                result.fold(
                    onSuccess = { response ->
                        // 转换为标准OAuth格式
                        val standardResponse = mapOf(
                            "access_token" to response.data?.accessToken,
                            "token_type" to "Bearer",
                            "expires_in" to response.data?.expiresIn,
                            "refresh_token" to response.data?.refreshToken,
                            "scope" to response.data?.scope,
                            "open_id" to response.data?.openId,
                            "union_id" to response.data?.unionId
                        )
                        call.respond(HttpStatusCode.OK, standardResponse)
                    },
                    onFailure = { error ->
                        val errorResponse = mapOf(
                            "error" to "invalid_grant",
                            "error_description" to (error.message ?: "获取访问令牌失败")
                        )
                        call.respond(HttpStatusCode.BadRequest, errorResponse)
                    }
                )
            } catch (e: Exception) {
                val errorResponse = mapOf(
                    "error" to "invalid_request",
                    "error_description" to "请求格式错误: ${e.message}"
                )
                call.respond(HttpStatusCode.BadRequest, errorResponse)
            }
        }
        
        /**
         * POST /oauth/refresh_token - 刷新访问令牌 (标准OAuth格式)
         */
        post("/refresh_token") {
            try {
                val contentType = call.request.contentType()
                
                // 支持表单和JSON两种格式
                val refreshRequest = if (contentType.match(ContentType.Application.FormUrlEncoded)) {
                    val parameters = call.receiveParameters()
                    RefreshTokenRequest(
                        appId = parameters["client_id"] ?: "",
                        refreshToken = parameters["refresh_token"] ?: ""
                    )
                } else {
                    call.receive<RefreshTokenRequest>()
                }
                
                val result = oauthService.refreshAccessToken(refreshRequest)
                
                result.fold(
                    onSuccess = { response ->
                        // 转换为标准OAuth格式
                        val standardResponse = mapOf(
                            "access_token" to response.data?.accessToken,
                            "token_type" to "Bearer",
                            "expires_in" to response.data?.expiresIn,
                            "refresh_token" to response.data?.refreshToken,
                            "scope" to response.data?.scope,
                            "open_id" to response.data?.openId,
                            "union_id" to response.data?.unionId
                        )
                        call.respond(HttpStatusCode.OK, standardResponse)
                    },
                    onFailure = { error ->
                        val errorResponse = mapOf(
                            "error" to "invalid_grant",
                            "error_description" to (error.message ?: "刷新令牌失败")
                        )
                        call.respond(HttpStatusCode.BadRequest, errorResponse)
                    }
                )
            } catch (e: Exception) {
                val errorResponse = mapOf(
                    "error" to "invalid_request",
                    "error_description" to "请求格式错误: ${e.message}"
                )
                call.respond(HttpStatusCode.BadRequest, errorResponse)
            }
        }
    }
}