package com.colmofu.shortify

import org.springframework.data.redis.core.StringRedisTemplate
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Service

@Service
class UrlService(
    private val db: UrlRepository,
    private val redisTemplate: StringRedisTemplate,
) {
    fun getExistingUrl(fullUrl: String): Url? = db.findByFullUrl(fullUrl)

    fun getNextId(): Long {
        val key = "counter"
        return redisTemplate.opsForValue().increment(key) ?: 1L
    }

    fun save(url: Url): Url {
        db.insert(url.id, url.fullUrl, url.shortUrl)
        return url
    }

    fun getUrl(id: Long): Url? = db.findByIdOrNull(id)
}
