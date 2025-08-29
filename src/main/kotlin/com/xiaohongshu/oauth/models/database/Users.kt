package com.xiaohongshu.oauth.models.database

import org.jetbrains.exposed.dao.Entity
import org.jetbrains.exposed.dao.EntityClass
import org.jetbrains.exposed.dao.id.EntityID
import org.jetbrains.exposed.dao.id.IdTable
import org.jetbrains.exposed.sql.javatime.CurrentDateTime
import org.jetbrains.exposed.sql.javatime.datetime
import java.time.LocalDateTime

/**
 * 用户表 - 存储小红书用户信息
 */
object Users : IdTable<String>("users") {
    override val id = varchar("user_id", 50).entityId()
    override val primaryKey = PrimaryKey(id)
    
    val openId = varchar("open_id", 100).uniqueIndex()
    val unionId = varchar("union_id", 100).uniqueIndex().nullable()
    val nickname = varchar("nickname", 100)
    val avatar = text("avatar").nullable()
    val isVerified = bool("is_verified").default(false)
    val gender = varchar("gender", 20).nullable()
    val location = varchar("location", 200).nullable()
    val createdAt = datetime("created_at").defaultExpression(CurrentDateTime)
    val updatedAt = datetime("updated_at").defaultExpression(CurrentDateTime)
}

/**
 * 用户实体类
 */
class UserEntity(id: EntityID<String>) : Entity<String>(id) {
    companion object : EntityClass<String, UserEntity>(Users)
    
    var openId by Users.openId
    var unionId by Users.unionId
    var nickname by Users.nickname
    var avatar by Users.avatar
    var isVerified by Users.isVerified
    var gender by Users.gender
    var location by Users.location
    var createdAt by Users.createdAt
    var updatedAt by Users.updatedAt
}