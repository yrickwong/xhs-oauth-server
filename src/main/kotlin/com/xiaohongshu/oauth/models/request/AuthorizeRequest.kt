package com.xiaohongshu.oauth.models.request

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * 用户授权请求数据模型
 */
@Serializable
data class AuthorizeRequest(
    @SerialName("appId")
    val appId: String,

    @SerialName("scopes")
    val scopes: List<String>,

    @SerialName("state")
    val state: String
)