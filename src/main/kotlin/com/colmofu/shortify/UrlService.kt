package com.colmofu.shortify

import org.springframework.data.redis.core.StringRedisTemplate
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Service

@Service
class UrlService(
    private val db: UrlRepository,
    private val redisTemplate: StringRedisTemplate,
) {
    companion object {
        private const val DEFAULT_COUNTER_START_VALUE = 10000L
    }

    fun getExistingUrl(fullUrl: String): Url? = db.findByFullUrl(fullUrl)

    fun getNextId(): Long {
        val key = "counter"
        return redisTemplate.opsForValue().increment(key) ?: DEFAULT_COUNTER_START_VALUE
    }

    fun save(url: Url): Url {
        db.insert(url.id, url.fullUrl, url.shortUrl)
        return url
    }

    fun getUrl(id: Long): Url? = db.findByIdOrNull(id)
}
