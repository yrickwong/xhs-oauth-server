package com.xiaohongshu.oauth.models.response

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * 网络错误响应数据模型
 * 
 * 与 Android SDK 中的 ErrorResponse 保持一致
 */
@Serializable
data class ErrorResponse(
    @SerialName("error")
    val error: String,
    
    @SerialName("error_description")
    val errorDescription: String? = null,
    
    @SerialName("error_code")
    val errorCode: Int = 0
) {
    companion object {
        // OAuth 标准错误类型
        const val INVALID_REQUEST = "invalid_request"
        const val INVALID_CLIENT = "invalid_client"
        const val INVALID_GRANT = "invalid_grant"
        const val UNAUTHORIZED_CLIENT = "unauthorized_client"
        const val UNSUPPORTED_GRANT_TYPE = "unsupported_grant_type"
        const val INVALID_SCOPE = "invalid_scope"
        const val ACCESS_DENIED = "access_denied"
        
        // 自定义错误类型
        const val EXPIRED_TOKEN = "expired_token"
        const val INVALID_PKCE = "invalid_pkce_challenge"
        const val SERVER_ERROR = "server_error"
        
        // 错误码定义（与 Android SDK XHSError 保持一致）
        const val ERROR_NETWORK = 1001
        const val ERROR_INVALID_PARAMS = 1002
        const val ERROR_AUTH_FAILED = 1003
        const val ERROR_TOKEN_EXPIRED = 1004
        const val ERROR_APP_NOT_INSTALLED = 1005
        const val ERROR_UNSUPPORTED = 1006
        const val ERROR_UNKNOWN = 1999
    }
}