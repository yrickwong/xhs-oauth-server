package com.xiaohongshu.oauth.models.database

import org.jetbrains.exposed.dao.Entity
import org.jetbrains.exposed.dao.EntityClass
import org.jetbrains.exposed.dao.id.EntityID
import org.jetbrains.exposed.dao.id.IdTable
import org.jetbrains.exposed.sql.javatime.CurrentDateTime
import org.jetbrains.exposed.sql.javatime.datetime
import java.time.LocalDateTime

/**
 * 第三方应用表 - 存储注册的第三方应用信息
 */
object Applications : IdTable<String>("applications") {
    override val id = varchar("app_id", 100).entityId()
    override val primaryKey = PrimaryKey(id)
    
    val name = varchar("name", 200)
    val secret = varchar("secret", 200)
    val redirectUris = text("redirect_uris") // JSON 数组形式存储多个重定向URI
    val scopes = text("scopes").default("basic_info,user_profile") // 允许的权限范围
    val description = text("description").nullable()
    val isActive = bool("is_active").default(true)
    val createdAt = datetime("created_at").defaultExpression(CurrentDateTime)
    val updatedAt = datetime("updated_at").defaultExpression(CurrentDateTime)
}

/**
 * 应用实体类
 */
class ApplicationEntity(id: EntityID<String>) : Entity<String>(id) {
    companion object : EntityClass<String, ApplicationEntity>(Applications)
    
    var name by Applications.name
    var secret by Applications.secret
    var redirectUris by Applications.redirectUris
    var scopes by Applications.scopes
    var description by Applications.description
    var isActive by Applications.isActive
    var createdAt by Applications.createdAt
    var updatedAt by Applications.updatedAt
}