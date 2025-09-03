package com.xiaohongshu.oauth.models.response

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * OAuth 令牌响应数据模型 - 新API格式
 */
@Serializable
data class TokenResponse(
    @SerialName("code")
    val code: Int,

    @SerialName("success")
    val success: Boolean,

    @SerialName("msg")
    val msg: String,

    @SerialName("data")
    val data: TokenData?
)

@Serializable
data class TokenData(
    @SerialName("accessToken")
    val accessToken: String,
    
    @SerialName("expiresIn")
    val expiresIn: Long,
    
    @SerialName("refreshToken")
    val refreshToken: String? = null,
    
    @SerialName("openId")
    val openId: String? = null,
    
    @SerialName("scope")
    val scope: String? = null,
    
    @SerialName("unionid")
    val unionId: String? = null
)