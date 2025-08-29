package com.xiaohongshu.oauth.models.database

import org.jetbrains.exposed.dao.UUIDEntity
import org.jetbrains.exposed.dao.UUIDEntityClass
import org.jetbrains.exposed.dao.id.EntityID
import org.jetbrains.exposed.dao.id.UUIDTable
import org.jetbrains.exposed.sql.javatime.CurrentDateTime
import org.jetbrains.exposed.sql.javatime.datetime
import java.time.LocalDateTime
import java.util.*

/**
 * 访问令牌表 - 存储OAuth访问令牌信息
 */
object AccessTokens : UUIDTable("access_tokens") {
    val token = varchar("token", 500).uniqueIndex()
    val appId = varchar("app_id", 100).references(Applications.id)
    val userId = varchar("user_id", 50).references(Users.id)
    val scopes = text("scopes") // 逗号分隔的权限范围
    val tokenType = varchar("token_type", 20).default("Bearer")
    val isRevoked = bool("is_revoked").default(false)
    val expiresAt = datetime("expires_at")
    val createdAt = datetime("created_at").defaultExpression(CurrentDateTime)
}

/**
 * 访问令牌实体类
 */
class AccessTokenEntity(id: EntityID<UUID>) : UUIDEntity(id) {
    companion object : UUIDEntityClass<AccessTokenEntity>(AccessTokens)
    
    var token by AccessTokens.token
    var appId by AccessTokens.appId
    var userId by AccessTokens.userId
    var scopes by AccessTokens.scopes
    var tokenType by AccessTokens.tokenType
    var isRevoked by AccessTokens.isRevoked
    var expiresAt by AccessTokens.expiresAt
    var createdAt by AccessTokens.createdAt
}

/**
 * 刷新令牌表 - 存储OAuth刷新令牌信息
 */
object RefreshTokens : UUIDTable("refresh_tokens") {
    val token = varchar("token", 500).uniqueIndex()
    val appId = varchar("app_id", 100).references(Applications.id)
    val userId = varchar("user_id", 50).references(Users.id)
    val accessTokenId = uuid("access_token_id").references(AccessTokens.id)
    val isUsed = bool("is_used").default(false)
    val expiresAt = datetime("expires_at")
    val createdAt = datetime("created_at").defaultExpression(CurrentDateTime)
}

/**
 * 刷新令牌实体类
 */
class RefreshTokenEntity(id: EntityID<UUID>) : UUIDEntity(id) {
    companion object : UUIDEntityClass<RefreshTokenEntity>(RefreshTokens)
    
    var token by RefreshTokens.token
    var appId by RefreshTokens.appId
    var userId by RefreshTokens.userId
    var accessTokenId by RefreshTokens.accessTokenId
    var isUsed by RefreshTokens.isUsed
    var expiresAt by RefreshTokens.expiresAt
    var createdAt by RefreshTokens.createdAt
}