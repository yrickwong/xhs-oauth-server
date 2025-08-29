package com.xiaohongshu.oauth.plugins

import com.xiaohongshu.oauth.models.database.*
import io.ktor.server.application.*
import org.jetbrains.exposed.sql.Database
import org.jetbrains.exposed.sql.SchemaUtils
import org.jetbrains.exposed.sql.transactions.transaction

fun Application.configureDatabase() {
    val config = environment.config
    
    val url = config.property("oauth.database.url").getString()
    val driver = config.property("oauth.database.driver").getString()
    val user = config.property("oauth.database.user").getString()
    val password = config.property("oauth.database.password").getString()
    
    Database.connect(
        url = url,
        driver = driver,
        user = user,
        password = password
    )
    
    // 创建数据库表
    transaction {
        SchemaUtils.create(
            Users,
            Applications,
            AuthCodes,
            AccessTokens,
            RefreshTokens
        )
        
        // 创建默认测试数据
        initializeDefaultData()
    }
}

private fun initializeDefaultData() {
    // 创建默认应用
    ApplicationEntity.findById("test_app_id") ?: ApplicationEntity.new("test_app_id") {
        name = "测试应用"
        secret = "test_app_secret"
        redirectUris = "http://localhost:3000/callback,com.xiaohongshu.demo://oauth/callback"
        description = "用于测试的默认应用"
    }
    
    // 创建测试用户
    UserEntity.findById("test_user_123") ?: UserEntity.new("test_user_123") {
        openId = "open_id_123456"
        unionId = "union_id_123456"
        nickname = "测试用户"
        avatar = "https://avatars.githubusercontent.com/u/1?v=4"
        isVerified = true
        gender = "male"
        location = "上海市"
    }
}