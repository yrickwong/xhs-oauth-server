package com.xiaohongshu.oauth.models.response

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * OAuth 令牌响应数据模型
 * 
 * 与 Android SDK 中的 TokenResponse 保持一致
 */
@Serializable
data class TokenResponse(
    @SerialName("access_token")
    val accessToken: String,
    
    @SerialName("token_type")
    val tokenType: String = "Bearer",
    
    @SerialName("expires_in")
    val expiresIn: Long,
    
    @SerialName("refresh_token")
    val refreshToken: String? = null,
    
    @SerialName("scope")
    val scope: String? = null,
    
    @SerialName("open_id")
    val openId: String? = null,
    
    @SerialName("union_id")
    val unionId: String? = null
)