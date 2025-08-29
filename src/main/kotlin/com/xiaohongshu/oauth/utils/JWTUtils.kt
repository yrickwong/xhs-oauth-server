package com.xiaohongshu.oauth.utils

import com.auth0.jwt.JWT
import com.auth0.jwt.algorithms.Algorithm
import com.auth0.jwt.interfaces.DecodedJWT
import java.time.Instant
import java.time.temporal.ChronoUnit
import java.util.*

/**
 * JWT 工具类
 * 
 * 负责 JWT 令牌的生成、验证和解析
 */
object JWTUtils {
    
    /**
     * 生成访问令牌
     */
    fun generateAccessToken(
        secret: String,
        issuer: String,
        audience: String,
        userId: String,
        appId: String,
        scopes: String,
        expirationSeconds: Long = 3600
    ): String {
        val algorithm = Algorithm.HMAC256(secret)
        val now = Instant.now()
        val expiration = now.plus(expirationSeconds, ChronoUnit.SECONDS)
        
        return JWT.create()
            .withIssuer(issuer)
            .withAudience(audience)
            .withSubject(userId)
            .withClaim("app_id", appId)
            .withClaim("scopes", scopes)
            .withClaim("type", "access_token")
            .withIssuedAt(Date.from(now))
            .withExpiresAt(Date.from(expiration))
            .withJWTId(UUID.randomUUID().toString())
            .sign(algorithm)
    }
    
    /**
     * 生成刷新令牌
     */
    fun generateRefreshToken(
        secret: String,
        issuer: String,
        audience: String,
        userId: String,
        appId: String,
        accessTokenId: String,
        expirationSeconds: Long = 2592000 // 30 days
    ): String {
        val algorithm = Algorithm.HMAC256(secret)
        val now = Instant.now()
        val expiration = now.plus(expirationSeconds, ChronoUnit.SECONDS)
        
        return JWT.create()
            .withIssuer(issuer)
            .withAudience(audience)
            .withSubject(userId)
            .withClaim("app_id", appId)
            .withClaim("access_token_id", accessTokenId)
            .withClaim("type", "refresh_token")
            .withIssuedAt(Date.from(now))
            .withExpiresAt(Date.from(expiration))
            .withJWTId(UUID.randomUUID().toString())
            .sign(algorithm)
    }
    
    /**
     * 验证并解析 JWT 令牌
     */
    fun verifyToken(token: String, secret: String, issuer: String, audience: String): DecodedJWT? {
        return try {
            val algorithm = Algorithm.HMAC256(secret)
            val verifier = JWT.require(algorithm)
                .withIssuer(issuer)
                .withAudience(audience)
                .build()
            
            verifier.verify(token)
        } catch (e: Exception) {
            null
        }
    }
    
    /**
     * 检查令牌是否过期
     */
    fun isTokenExpired(decodedJWT: DecodedJWT): Boolean {
        val expiration = decodedJWT.expiresAt
        return expiration?.before(Date()) ?: true
    }
    
    /**
     * 从令牌中提取用户ID
     */
    fun extractUserId(decodedJWT: DecodedJWT): String? {
        return decodedJWT.subject
    }
    
    /**
     * 从令牌中提取应用ID
     */
    fun extractAppId(decodedJWT: DecodedJWT): String? {
        return decodedJWT.getClaim("app_id")?.asString()
    }
    
    /**
     * 从令牌中提取权限范围
     */
    fun extractScopes(decodedJWT: DecodedJWT): String? {
        return decodedJWT.getClaim("scopes")?.asString()
    }
}