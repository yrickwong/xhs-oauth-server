package com.xiaohongshu.oauth.models.request

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * OAuth 令牌请求数据模型
 * 
 * 与 Android SDK 中的 TokenRequest 保持一致
 */
@Serializable
data class TokenRequest(
    @SerialName("grant_type")
    val grantType: String = "authorization_code",
    
    @SerialName("code")
    val code: String,
    
    @SerialName("client_id")
    val clientId: String,
    
    @SerialName("client_secret")
    val clientSecret: String,
    
    @SerialName("redirect_uri")
    val redirectUri: String? = null,
    
    @SerialName("code_verifier")
    val codeVerifier: String? = null
)

/**
 * 刷新令牌请求数据模型
 */
@Serializable
data class RefreshTokenRequest(
    @SerialName("grant_type")
    val grantType: String = "refresh_token",
    
    @SerialName("refresh_token")
    val refreshToken: String,
    
    @SerialName("client_id")
    val clientId: String,
    
    @SerialName("client_secret")
    val clientSecret: String
)