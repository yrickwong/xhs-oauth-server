package com.xiaohongshu.oauth.utils

/**
 * 验证工具类
 * 
 * 提供各种数据验证功能
 */
object ValidationUtils {
    
    /**
     * 验证授权类型
     */
    fun isValidGrantType(grantType: String): Boolean {
        return grantType in listOf("authorization_code", "refresh_token")
    }
    
    /**
     * 验证权限范围
     */
    fun isValidScope(scope: String): Boolean {
        val validScopes = setOf(
            "basic_info",
            "user_profile", 
            "read_notes",
            "write_notes",
            "read_followers"
        )
        
        return scope.split(",").all { it.trim() in validScopes }
    }
    
    /**
     * 验证重定向 URI
     */
    fun isValidRedirectUri(redirectUri: String): Boolean {
        if (redirectUri.isBlank()) return false
        
        // 允许 HTTP/HTTPS 和自定义协议
        return redirectUri.startsWith("http://") || 
               redirectUri.startsWith("https://") ||
               redirectUri.matches(Regex("^[a-zA-Z][a-zA-Z0-9+.-]*://.*"))
    }
    
    /**
     * 验证客户端凭证
     */
    fun isValidClientCredentials(clientId: String?, clientSecret: String?): Boolean {
        return !clientId.isNullOrBlank() && !clientSecret.isNullOrBlank()
    }
    
    /**
     * 验证 PKCE 挑战方法
     */
    fun isValidPKCEMethod(method: String?): Boolean {
        return method == null || method.uppercase() in listOf("PLAIN", "S256")
    }
    
    /**
     * 验证 PKCE 代码挑战
     */
    fun isValidPKCEChallenge(challenge: String?, method: String?): Boolean {
        if (challenge.isNullOrBlank()) return method == null
        
        return when (method?.uppercase()) {
            "S256" -> challenge.matches(Regex("^[A-Za-z0-9_-]+$")) && challenge.length >= 43 && challenge.length <= 128
            "PLAIN", null -> challenge.length >= 43 && challenge.length <= 128
            else -> false
        }
    }
    
    /**
     * 验证代码验证器
     */
    fun isValidPKCEVerifier(verifier: String?): Boolean {
        if (verifier.isNullOrBlank()) return false
        return verifier.matches(Regex("^[A-Za-z0-9._~-]+$")) && 
               verifier.length >= 43 && 
               verifier.length <= 128
    }
}