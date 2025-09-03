package com.xiaohongshu.oauth.models.response

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * 用户授权响应数据模型
 */
@Serializable
data class AuthorizeResponse(
    @SerialName("code")
    val code: Int,

    @SerialName("success")
    val success: Boolean,

    @SerialName("msg")
    val msg: String,

    @SerialName("data")
    val data: AuthorizeData?
)

@Serializable
data class AuthorizeData(
    @SerialName("code")
    val code: String,

    @SerialName("state")
    val state: String
)