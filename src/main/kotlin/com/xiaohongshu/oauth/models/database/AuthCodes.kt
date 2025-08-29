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
 * 授权码表 - 存储OAuth授权码和PKCE验证信息
 */
object AuthCodes : UUIDTable("auth_codes") {
    val code = varchar("code", 100).uniqueIndex()
    val appId = varchar("app_id", 100).references(Applications.id)
    val userId = varchar("user_id", 50).references(Users.id)
    val scopes = text("scopes") // 逗号分隔的权限范围
    val redirectUri = varchar("redirect_uri", 500).nullable()
    
    // PKCE 相关字段
    val codeChallenge = varchar("code_challenge", 200).nullable()
    val codeChallengeMethod = varchar("code_challenge_method", 10).nullable()
    val state = varchar("state", 100).nullable()
    
    val isUsed = bool("is_used").default(false)
    val expiresAt = datetime("expires_at")
    val createdAt = datetime("created_at").defaultExpression(CurrentDateTime)
}

/**
 * 授权码实体类
 */
class AuthCodeEntity(id: EntityID<UUID>) : UUIDEntity(id) {
    companion object : UUIDEntityClass<AuthCodeEntity>(AuthCodes)
    
    var code by AuthCodes.code
    var appId by AuthCodes.appId
    var userId by AuthCodes.userId
    var scopes by AuthCodes.scopes
    var redirectUri by AuthCodes.redirectUri
    var codeChallenge by AuthCodes.codeChallenge
    var codeChallengeMethod by AuthCodes.codeChallengeMethod
    var state by AuthCodes.state
    var isUsed by AuthCodes.isUsed
    var expiresAt by AuthCodes.expiresAt
    var createdAt by AuthCodes.createdAt
}