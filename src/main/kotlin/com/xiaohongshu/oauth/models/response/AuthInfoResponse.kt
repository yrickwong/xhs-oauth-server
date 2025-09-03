package com.xiaohongshu.oauth.models.response

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * 获取授权信息响应数据模型
 */
@Serializable
data class AuthInfoResponse(
    @SerialName("code")
    val code: Int,

    @SerialName("success")
    val success: Boolean,

    @SerialName("msg")
    val msg: String,

    @SerialName("data")
    val data: AuthInfoData?
)

@Serializable
data class AuthInfoData(
    @SerialName("authorized")
    val authorized: Boolean,

    @SerialName("code")
    val code: String = "",

    @SerialName("state")
    val state: String = "",

    @SerialName("appName")
    val appName: String = "",

    @SerialName("appIcon")
    val appIcon: String = "",

    @SerialName("entity")
    val entity: String = "",

    @SerialName("appType")
    val appType: String = "移动应用",

    @SerialName("scopes")
    val scopes: List<ScopeInfo> = emptyList()
)

@Serializable
data class ScopeInfo(
    @SerialName("scope")
    val scope: String,

    @SerialName("title")
    val title: String,

    @SerialName("subTitle")
    val subTitle: String,

    @SerialName("mandatory")
    val mandatory: Boolean = true
)