package com.xiaohongshu.oauth.utils

import java.security.MessageDigest
import java.security.SecureRandom
import java.util.*

/**
 * 加密工具类
 * 
 * 提供 PKCE、授权码生成等加密相关功能
 */
object CryptoUtils {
    
    private val secureRandom = SecureRandom()
    private const val CHARSET = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789-._~"
    
    /**
     * 生成随机授权码
     */
    fun generateAuthCode(length: Int = 32): String {
        return generateRandomString(length)
    }
    
    /**
     * 生成随机字符串
     */
    fun generateRandomString(length: Int): String {
        return (1..length)
            .map { CHARSET[secureRandom.nextInt(CHARSET.length)] }
            .joinToString("")
    }
    
    /**
     * SHA-256 哈希
     */
    fun sha256(input: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val hash = digest.digest(input.toByteArray())
        return Base64.getUrlEncoder().withoutPadding().encodeToString(hash)
    }
    
    /**
     * 验证 PKCE 代码挑战
     * 
     * @param codeVerifier PKCE 代码验证器
     * @param codeChallenge PKCE 代码挑战
     * @param method 挑战方法 (plain 或 S256)
     * @return 验证是否成功
     */
    fun verifyPKCEChallenge(codeVerifier: String, codeChallenge: String, method: String?): Boolean {
        return when (method?.uppercase()) {
            "S256" -> {
                val computedChallenge = sha256(codeVerifier)
                computedChallenge == codeChallenge
            }
            "PLAIN", null -> {
                codeVerifier == codeChallenge
            }
            else -> false
        }
    }
    
    /**
     * 生成 UUID
     */
    fun generateUUID(): String {
        return UUID.randomUUID().toString()
    }
    
    /**
     * 生成状态值
     */
    fun generateState(): String {
        return generateUUID().replace("-", "")
    }
}