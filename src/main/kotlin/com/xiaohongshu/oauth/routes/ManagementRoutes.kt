package com.xiaohongshu.oauth.routes

import com.xiaohongshu.oauth.models.database.*
import com.xiaohongshu.oauth.utils.CryptoUtils
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import kotlinx.serialization.Serializable
import org.jetbrains.exposed.sql.and
import org.jetbrains.exposed.sql.transactions.transaction
import java.time.LocalDateTime

@Serializable
data class CreateAppRequest(
    val name: String,
    val description: String? = null,
    val redirectUris: List<String> = emptyList(),
    val scopes: List<String> = listOf("basic_info", "user_profile")
)

@Serializable
data class CreateUserRequest(
    val nickname: String,
    val avatar: String? = null,
    val gender: String? = null,
    val location: String? = null,
    val isVerified: Boolean = false
)

@Serializable
data class AppResponse(
    val appId: String,
    val name: String,
    val secret: String,
    val redirectUris: List<String>,
    val scopes: List<String>,
    val description: String?,
    val isActive: Boolean,
    val createdAt: String
)

@Serializable
data class UserResponse(
    val userId: String,
    val openId: String,
    val unionId: String?,
    val nickname: String,
    val avatar: String?,
    val isVerified: Boolean,
    val gender: String?,
    val location: String?,
    val createdAt: String
)

@Serializable
data class TokenStatusResponse(
    val tokenCount: Int,
    val activeTokens: Int,
    val expiredTokens: Int,
    val revokedTokens: Int
)

fun Route.managementRouting() {
    route("/admin") {
        
        /**
         * POST /admin/apps - 创建新应用
         */
        post("/apps") {
            try {
                val request = call.receive<CreateAppRequest>()
                
                val appResponse = transaction {
                    val appId = "app_" + CryptoUtils.generateRandomString(16)
                    val appSecret = CryptoUtils.generateRandomString(32)
                    
                    val app = ApplicationEntity.new(appId) {
                        name = request.name
                        secret = appSecret
                        redirectUris = request.redirectUris.joinToString(",")
                        scopes = request.scopes.joinToString(",")
                        description = request.description
                    }
                    
                    AppResponse(
                        appId = app.id.value,
                        name = app.name,
                        secret = app.secret,
                        redirectUris = app.redirectUris.split(",").filter { it.isNotBlank() },
                        scopes = app.scopes.split(",").filter { it.isNotBlank() },
                        description = app.description,
                        isActive = app.isActive,
                        createdAt = app.createdAt.toString()
                    )
                }
                
                call.respond(HttpStatusCode.Created, appResponse)
            } catch (e: Exception) {
                call.respond(HttpStatusCode.BadRequest, mapOf("error" to (e.message ?: "创建应用失败")))
            }
        }
        
        /**
         * GET /admin/apps - 获取应用列表
         */
        get("/apps") {
            try {
                val apps = transaction {
                    ApplicationEntity.all().map { app ->
                        AppResponse(
                            appId = app.id.value,
                            name = app.name,
                            secret = app.secret,
                            redirectUris = app.redirectUris.split(",").filter { it.isNotBlank() },
                            scopes = app.scopes.split(",").filter { it.isNotBlank() },
                            description = app.description,
                            isActive = app.isActive,
                            createdAt = app.createdAt.toString()
                        )
                    }
                }
                
                call.respond(HttpStatusCode.OK, apps)
            } catch (e: Exception) {
                call.respond(HttpStatusCode.InternalServerError, mapOf("error" to (e.message ?: "获取应用列表失败")))
            }
        }
        
        /**
         * POST /admin/users - 创建测试用户
         */
        post("/users") {
            try {
                val request = call.receive<CreateUserRequest>()
                
                val userResponse = transaction {
                    val userId = "user_" + CryptoUtils.generateRandomString(16)
                    val openId = "open_" + CryptoUtils.generateRandomString(16)
                    val unionId = "union_" + CryptoUtils.generateRandomString(16)
                    
                    val user = UserEntity.new(userId) {
                        this.openId = openId
                        this.unionId = unionId
                        nickname = request.nickname
                        avatar = request.avatar
                        gender = request.gender
                        location = request.location
                        isVerified = request.isVerified
                    }
                    
                    UserResponse(
                        userId = user.id.value,
                        openId = user.openId,
                        unionId = user.unionId,
                        nickname = user.nickname,
                        avatar = user.avatar,
                        isVerified = user.isVerified,
                        gender = user.gender,
                        location = user.location,
                        createdAt = user.createdAt.toString()
                    )
                }
                
                call.respond(HttpStatusCode.Created, userResponse)
            } catch (e: Exception) {
                call.respond(HttpStatusCode.BadRequest, mapOf("error" to (e.message ?: "创建用户失败")))
            }
        }
        
        /**
         * GET /admin/users - 获取用户列表
         */
        get("/users") {
            try {
                val users = transaction {
                    UserEntity.all().map { user ->
                        UserResponse(
                            userId = user.id.value,
                            openId = user.openId,
                            unionId = user.unionId,
                            nickname = user.nickname,
                            avatar = user.avatar,
                            isVerified = user.isVerified,
                            gender = user.gender,
                            location = user.location,
                            createdAt = user.createdAt.toString()
                        )
                    }
                }
                
                call.respond(HttpStatusCode.OK, users)
            } catch (e: Exception) {
                call.respond(HttpStatusCode.InternalServerError, mapOf("error" to (e.message ?: "获取用户列表失败")))
            }
        }
        
        /**
         * GET /admin/tokens/{appId} - 查看应用令牌状态
         */
        get("/tokens/{appId}") {
            try {
                val appId = call.parameters["appId"] ?: return@get call.respond(
                    HttpStatusCode.BadRequest, 
                    mapOf("error" to "缺少应用ID")
                )
                
                val tokenStatus = transaction {
                    val totalTokens = AccessTokenEntity.find { AccessTokens.appId eq appId }.count()
                    val activeTokens = AccessTokenEntity.find { 
                        (AccessTokens.appId eq appId) and 
                        (AccessTokens.isRevoked eq false) and
                        (AccessTokens.expiresAt greater LocalDateTime.now())
                    }.count()
                    val expiredTokens = AccessTokenEntity.find { 
                        (AccessTokens.appId eq appId) and 
                        (AccessTokens.expiresAt less LocalDateTime.now())
                    }.count()
                    val revokedTokens = AccessTokenEntity.find { 
                        (AccessTokens.appId eq appId) and 
                        (AccessTokens.isRevoked eq true)
                    }.count()
                    
                    TokenStatusResponse(
                        tokenCount = totalTokens.toInt(),
                        activeTokens = activeTokens.toInt(),
                        expiredTokens = expiredTokens.toInt(),
                        revokedTokens = revokedTokens.toInt()
                    )
                }
                
                call.respond(HttpStatusCode.OK, tokenStatus)
            } catch (e: Exception) {
                call.respond(HttpStatusCode.InternalServerError, mapOf("error" to (e.message ?: "获取令牌状态失败")))
            }
        }
        
        /**
         * DELETE /admin/tokens/{tokenId} - 撤销令牌
         */
        delete("/tokens/{tokenId}") {
            try {
                val tokenId = call.parameters["tokenId"] ?: return@delete call.respond(
                    HttpStatusCode.BadRequest,
                    mapOf("error" to "缺少令牌ID")
                )
                
                val result = transaction {
                    val token = AccessTokenEntity.find { AccessTokens.token eq tokenId }.firstOrNull()
                    if (token != null) {
                        token.isRevoked = true
                        "令牌已撤销"
                    } else {
                        null
                    }
                }
                
                if (result != null) {
                    call.respond(HttpStatusCode.OK, mapOf("message" to result))
                } else {
                    call.respond(HttpStatusCode.NotFound, mapOf("error" to "令牌不存在"))
                }
            } catch (e: Exception) {
                call.respond(HttpStatusCode.InternalServerError, mapOf("error" to (e.message ?: "撤销令牌失败")))
            }
        }
        
        /**
         * GET /admin/stats - 获取系统统计信息
         */
        get("/stats") {
            try {
                val stats = transaction {
                    mapOf(
                        "applications" to ApplicationEntity.all().count(),
                        "users" to UserEntity.all().count(),
                        "authCodes" to AuthCodeEntity.all().count(),
                        "accessTokens" to AccessTokenEntity.all().count(),
                        "refreshTokens" to RefreshTokenEntity.all().count(),
                        "activeAccessTokens" to AccessTokenEntity.find { 
                            (AccessTokens.isRevoked eq false) and
                            (AccessTokens.expiresAt greater LocalDateTime.now())
                        }.count(),
                        "timestamp" to System.currentTimeMillis()
                    )
                }
                
                call.respond(HttpStatusCode.OK, stats)
            } catch (e: Exception) {
                call.respond(HttpStatusCode.InternalServerError, mapOf("error" to (e.message ?: "获取统计信息失败")))
            }
        }
    }
}