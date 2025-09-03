package com.xiaohongshu.oauth.models.request

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * OAuth 令牌请求数据模型 - 新API格式
 */
@Serializable
data class TokenRequest(
    @SerialName("appId")
    val appId: String,
    
    @SerialName("appSecret")
    val appSecret: String,
    
    @SerialName("scopes")
    val scopes: List<String>? = null,
    
    @SerialName("code")
    val code: String
)

/**
 * 刷新令牌请求数据模型 - 新API格式
 */
@Serializable
data class RefreshTokenRequest(
    @SerialName("appId")
    val appId: String,
    
    @SerialName("refresh_token")
    val refreshToken: String
)