package com.example.smsbook.sms

import java.security.MessageDigest

/**
 * 去重基石：把「发件号 + 时间戳 + 正文」哈希成唯一指纹。
 * 不用短信 _id，因为删除短信/恢复备份后 _id 会变；指纹只依赖内容本身，稳定可靠。
 */
object Fingerprint {
    fun of(address: String, date: Long, body: String): String {
        val raw = "$address|$date|${body.trim()}"
        val digest = MessageDigest.getInstance("SHA-256").digest(raw.toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }
    }
}
