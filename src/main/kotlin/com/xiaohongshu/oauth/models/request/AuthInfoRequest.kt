package com.xiaohongshu.oauth.models.request

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * 获取授权信息请求数据模型
 */
@Serializable
data class AuthInfoRequest(
    @SerialName("appId")
    val appId: String,

    @SerialName("state")
    val state: String? = null
)