package com.xiaohongshu.oauth.services

import com.xiaohongshu.oauth.models.database.*
import com.xiaohongshu.oauth.models.request.AuthInfoRequest
import com.xiaohongshu.oauth.models.request.AuthorizeRequest
import com.xiaohongshu.oauth.models.request.RefreshTokenRequest
import com.xiaohongshu.oauth.models.request.TokenRequest
import com.xiaohongshu.oauth.models.response.AuthInfoResponse
import com.xiaohongshu.oauth.models.response.AuthInfoData
import com.xiaohongshu.oauth.models.response.AuthorizeResponse
import com.xiaohongshu.oauth.models.response.AuthorizeData
import com.xiaohongshu.oauth.models.response.ErrorResponse
import com.xiaohongshu.oauth.models.response.ScopeInfo
import com.xiaohongshu.oauth.models.response.TokenResponse
import com.xiaohongshu.oauth.models.response.TokenData
import com.xiaohongshu.oauth.models.response.UserInfoResponse
import com.xiaohongshu.oauth.utils.CryptoUtils
import com.xiaohongshu.oauth.utils.JWTUtils
import com.xiaohongshu.oauth.utils.ValidationUtils
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.config.*
import org.jetbrains.exposed.sql.and
import org.jetbrains.exposed.sql.transactions.transaction
import java.time.LocalDateTime
import java.time.ZoneOffset

/**
 * OAuth 核心服务类
 * 
 * 处理 OAuth 2.0 + PKCE 授权流程的核心逻辑
 */
class OAuthService(private val config: ApplicationConfig) {
    
    private val jwtSecret = config.property("oauth.jwt.secret").getString()
    private val jwtIssuer = config.property("oauth.jwt.issuer").getString()
    private val jwtAudience = config.property("oauth.jwt.audience").getString()
    private val jwtExpiration = config.property("oauth.jwt.expiration").getString().toLong()
    
    private val authCodeExpiration = config.property("oauth.security.auth-code-expiration").getString().toLong()
    private val refreshTokenExpiration = config.property("oauth.security.refresh-token-expiration").getString().toLong()
    
    /**
     * 获取授权信息 - 新API
     */
    fun getAuthInfo(request: AuthInfoRequest): Result<AuthInfoResponse> = transaction {
        try {
            // 验证应用
            val app = ApplicationEntity.findById(request.appId)
                ?: return@transaction Result.failure(Exception("无效的应用ID"))
            
            if (!app.isActive) {
                return@transaction Result.failure(Exception("应用已被禁用"))
            }
            
            // 模拟检查用户是否已授权（这里简化处理）
            val isAuthorized = false // 实际应检查用户session
            
            val response = if (isAuthorized) {
                // 已授权，直接返回授权码
                val authCode = CryptoUtils.generateAuthCode()
                AuthInfoResponse(
                    code = 0,
                    success = true,
                    msg = "成功",
                    data = AuthInfoData(
                        authorized = true,
                        code = authCode,
                        state = request.state ?: "",
                        appName = "",
                        appIcon = "",
                        entity = "",
                        appType = "移动应用",
                        scopes = emptyList()
                    )
                )
            } else {
                // 未授权，返回授权页信息
                val scopes = listOf(
                    ScopeInfo(
                        scope = "snsapi_userinfo",
                        title = "获取用户信息",
                        subTitle = "获取您的昵称、头像等基本信息",
                        mandatory = true
                    )
                )
                
                AuthInfoResponse(
                    code = 0,
                    success = true,
                    msg = "成功",
                    data = AuthInfoData(
                        authorized = false,
                        code = "",
                        state = request.state ?: "",
                        appName = app.name,
                        appIcon = "",
                        entity = "",
                        appType = "移动应用",
                        scopes = scopes
                    )
                )
            }
            
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * 用户授权确认 - 新API
     */
    fun authorizeUser(request: AuthorizeRequest): Result<AuthorizeResponse> = transaction {
        try {
            // 验证应用
            val app = ApplicationEntity.findById(request.appId)
                ?: return@transaction Result.failure(Exception("无效的应用ID"))
            
            if (!app.isActive) {
                return@transaction Result.failure(Exception("应用已被禁用"))
            }
            
            // 生成授权码
            val authCode = CryptoUtils.generateAuthCode()
            val expiresAt = LocalDateTime.now().plusSeconds(authCodeExpiration)
            
            // 保存授权码
            AuthCodeEntity.new {
                code = authCode
                this.appId = request.appId
                this.userId = "test_user_123" // 模拟用户ID
                this.scopes = request.scopes.joinToString(",")
                this.state = request.state
                this.codeChallenge = null
                this.codeChallengeMethod = null
                this.expiresAt = expiresAt
            }
            
            val response = AuthorizeResponse(
                code = 0,
                success = true,
                msg = "成功",
                data = AuthorizeData(
                    code = authCode,
                    state = request.state
                )
            )
            
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * 生成授权码
     * 
     * 模拟用户在小红书 App 中完成授权后生成授权码的过程
     */
    fun generateAuthCode(
        appId: String,
        userId: String,
        scopes: String,
        redirectUri: String?,
        codeChallenge: String?,
        codeChallengeMethod: String?,
        state: String?
    ): Result<String> = transaction {
        try {
            // 验证应用
            val app = ApplicationEntity.findById(appId)
                ?: return@transaction Result.failure(Exception("无效的应用ID"))
            
            if (!app.isActive) {
                return@transaction Result.failure(Exception("应用已被禁用"))
            }
            
            // 验证用户
            val user = UserEntity.findById(userId)
                ?: return@transaction Result.failure(Exception("无效的用户ID"))
            
            // 验证权限范围
            if (!ValidationUtils.isValidScope(scopes)) {
                return@transaction Result.failure(Exception("无效的权限范围"))
            }
            
            // 验证 PKCE 参数
            if (!ValidationUtils.isValidPKCEMethod(codeChallengeMethod)) {
                return@transaction Result.failure(Exception("无效的 PKCE 挑战方法"))
            }
            
            if (!ValidationUtils.isValidPKCEChallenge(codeChallenge, codeChallengeMethod)) {
                return@transaction Result.failure(Exception("无效的 PKCE 挑战码"))
            }
            
            // 生成授权码
            val authCode = CryptoUtils.generateAuthCode()
            val expiresAt = LocalDateTime.now().plusSeconds(authCodeExpiration)
            
            // 保存授权码
            AuthCodeEntity.new {
                code = authCode
                this.appId = appId
                this.userId = userId
                this.scopes = scopes
                this.redirectUri = redirectUri
                this.codeChallenge = codeChallenge
                this.codeChallengeMethod = codeChallengeMethod
                this.state = state
                this.expiresAt = expiresAt
            }
            
            Result.success(authCode)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * 授权码换取访问令牌 - 新API格式
     */
    fun exchangeCodeForToken(request: TokenRequest): Result<com.xiaohongshu.oauth.models.response.TokenResponse> = transaction {
        try {
            // 查找授权码
            val authCodeEntity = AuthCodeEntity.find {
                (AuthCodes.code eq request.code) and 
                (AuthCodes.isUsed eq false) and
                (AuthCodes.appId eq request.appId)
            }.firstOrNull() ?: return@transaction Result.failure(Exception("无效的授权码"))
            
            // 检查授权码是否过期
            if (authCodeEntity.expiresAt.isBefore(LocalDateTime.now())) {
                return@transaction Result.failure(Exception("授权码已过期"))
            }
            
            // 验证应用凭证
            val app = ApplicationEntity.findById(request.appId)
                ?: return@transaction Result.failure(Exception("无效的应用ID"))
            
            if (app.secret != request.appSecret) {
                return@transaction Result.failure(Exception("无效的应用密钥"))
            }
            
            // 当前版本暂时跳过PKCE验证（下期支持）
            // 下期将支持: code_verifier, redirect_uri, grant_type 参数
            
            // 标记授权码为已使用
            authCodeEntity.isUsed = true
            
            // 获取用户信息
            val user = UserEntity.findById(authCodeEntity.userId)
                ?: return@transaction Result.failure(Exception("用户不存在"))
            
            // 生成访问令牌
            val accessTokenValue = JWTUtils.generateAccessToken(
                secret = jwtSecret,
                issuer = jwtIssuer,
                audience = jwtAudience,
                userId = authCodeEntity.userId,
                appId = request.appId,
                scopes = authCodeEntity.scopes,
                expirationSeconds = jwtExpiration
            )
            
            // 保存访问令牌
            val accessToken = AccessTokenEntity.new {
                token = accessTokenValue
                appId = request.appId
                userId = authCodeEntity.userId
                scopes = authCodeEntity.scopes
                expiresAt = LocalDateTime.now().plusSeconds(jwtExpiration)
            }
            
            // 生成刷新令牌
            val refreshTokenValue = JWTUtils.generateRefreshToken(
                secret = jwtSecret,
                issuer = jwtIssuer,
                audience = jwtAudience,
                userId = authCodeEntity.userId,
                appId = request.appId,
                accessTokenId = accessToken.id.value.toString(),
                expirationSeconds = refreshTokenExpiration
            )
            
            // 保存刷新令牌
            RefreshTokenEntity.new {
                token = refreshTokenValue
                appId = request.appId
                userId = authCodeEntity.userId
                accessTokenId = accessToken.id.value
                expiresAt = LocalDateTime.now().plusSeconds(refreshTokenExpiration)
            }
            
            // 构建响应 - 新格式
            val response = com.xiaohongshu.oauth.models.response.TokenResponse(
                code = 0,
                success = true,
                msg = "成功",
                data = TokenData(
                    accessToken = accessTokenValue,
                    expiresIn = jwtExpiration,
                    refreshToken = refreshTokenValue,
                    openId = user.openId,
                    scope = request.scopes?.joinToString(",") ?: "snsapi_userinfo",
                    unionId = user.unionId
                )
            )
            
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * 刷新访问令牌 - 新API格式
     */
    fun refreshAccessToken(request: RefreshTokenRequest): Result<com.xiaohongshu.oauth.models.response.TokenResponse> = transaction {
        try {
            // 验证应用
            val app = ApplicationEntity.findById(request.appId)
                ?: return@transaction Result.failure(Exception("无效的应用ID"))
            
            if (!app.isActive) {
                return@transaction Result.failure(Exception("应用已被禁用"))
            }
            
            // 查找刷新令牌
            val refreshTokenEntity = RefreshTokenEntity.find {
                (RefreshTokens.token eq request.refreshToken) and
                (RefreshTokens.isUsed eq false) and
                (RefreshTokens.appId eq request.appId)
            }.firstOrNull() ?: return@transaction Result.failure(Exception("无效的刷新令牌"))
            
            // 检查刷新令牌是否过期
            if (refreshTokenEntity.expiresAt.isBefore(LocalDateTime.now())) {
                return@transaction Result.failure(Exception("刷新令牌已过期"))
            }
            
            // 标记旧的刷新令牌为已使用
            refreshTokenEntity.isUsed = true
            
            // 撤销关联的访问令牌
            val oldAccessToken = AccessTokenEntity.findById(refreshTokenEntity.accessTokenId)
            oldAccessToken?.isRevoked = true
            
            // 获取用户信息
            val user = UserEntity.findById(refreshTokenEntity.userId)
                ?: return@transaction Result.failure(Exception("用户不存在"))
            
            // 生成新的访问令牌
            val newAccessTokenValue = JWTUtils.generateAccessToken(
                secret = jwtSecret,
                issuer = jwtIssuer,
                audience = jwtAudience,
                userId = refreshTokenEntity.userId,
                appId = request.appId,
                scopes = oldAccessToken?.scopes ?: "basic_info,user_profile",
                expirationSeconds = jwtExpiration
            )
            
            // 保存新访问令牌
            val newAccessToken = AccessTokenEntity.new {
                token = newAccessTokenValue
                appId = request.appId
                userId = refreshTokenEntity.userId
                scopes = oldAccessToken?.scopes ?: "basic_info,user_profile"
                expiresAt = LocalDateTime.now().plusSeconds(jwtExpiration)
            }
            
            // 生成新刷新令牌
            val newRefreshTokenValue = JWTUtils.generateRefreshToken(
                secret = jwtSecret,
                issuer = jwtIssuer,
                audience = jwtAudience,
                userId = refreshTokenEntity.userId,
                appId = request.appId,
                accessTokenId = newAccessToken.id.value.toString(),
                expirationSeconds = refreshTokenExpiration
            )
            
            // 保存新刷新令牌
            RefreshTokenEntity.new {
                token = newRefreshTokenValue
                appId = request.appId
                userId = refreshTokenEntity.userId
                accessTokenId = newAccessToken.id.value
                expiresAt = LocalDateTime.now().plusSeconds(refreshTokenExpiration)
            }
            
            // 构建响应 - 新格式
            val response = com.xiaohongshu.oauth.models.response.TokenResponse(
                code = 0,
                success = true,
                msg = "成功",
                data = TokenData(
                    accessToken = newAccessTokenValue,
                    expiresIn = jwtExpiration,
                    refreshToken = newRefreshTokenValue,
                    openId = user.openId,
                    scope = "snsapi_userinfo",
                    unionId = user.unionId
                )
            )
            
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * 获取用户信息
     */
    fun getUserInfo(accessToken: String): Result<UserInfoResponse> = transaction {
        try {
            // 验证访问令牌
            val decodedJWT = JWTUtils.verifyToken(accessToken, jwtSecret, jwtIssuer, jwtAudience)
                ?: return@transaction Result.failure(Exception("无效的访问令牌"))
            
            // 检查令牌是否过期
            if (JWTUtils.isTokenExpired(decodedJWT)) {
                return@transaction Result.failure(Exception("访问令牌已过期"))
            }
            
            // 检查令牌类型
            if (decodedJWT.getClaim("type")?.asString() != "access_token") {
                return@transaction Result.failure(Exception("无效的令牌类型"))
            }
            
            // 查找数据库中的令牌记录（检查是否被撤销）
            val tokenEntity = AccessTokenEntity.find {
                (AccessTokens.token eq accessToken) and
                (AccessTokens.isRevoked eq false)
            }.firstOrNull() ?: return@transaction Result.failure(Exception("令牌已被撤销"))
            
            // 获取用户信息
            val userId = JWTUtils.extractUserId(decodedJWT)
                ?: return@transaction Result.failure(Exception("无效的用户ID"))
            
            val user = UserEntity.findById(userId)
                ?: return@transaction Result.failure(Exception("用户不存在"))
            
            // 构建用户信息响应
            val response = UserInfoResponse(
                openId = user.openId,
                unionId = user.unionId,
                nickname = user.nickname,
                avatar = user.avatar,
                userId = user.id.value,
                isVerified = user.isVerified,
                gender = user.gender,
                location = user.location
            )
            
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}