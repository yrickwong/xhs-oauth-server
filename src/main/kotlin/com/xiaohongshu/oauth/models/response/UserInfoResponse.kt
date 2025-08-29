package com.xiaohongshu.oauth.models.response

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * 用户信息响应数据模型
 * 
 * 与 Android SDK 中的 UserInfoResponse 保持一致
 */
@Serializable
data class UserInfoResponse(
    @SerialName("open_id")
    val openId: String? = null,
    
    @SerialName("union_id")
    val unionId: String? = null,
    
    @SerialName("nickname")
    val nickname: String? = null,
    
    @SerialName("avatar")
    val avatar: String? = null,
    
    @SerialName("user_id")
    val userId: String? = null,
    
    @SerialName("is_verified")
    val isVerified: Boolean = false,
    
    @SerialName("gender")
    val gender: String? = null,
    
    @SerialName("location")
    val location: String? = null
)