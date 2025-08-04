package com.colmofu.shortify

import org.springframework.data.jdbc.repository.query.Modifying
import org.springframework.data.jdbc.repository.query.Query
import org.springframework.data.repository.CrudRepository

interface UrlRepository : CrudRepository<Url, Long> {
    fun findByFullUrl(url: String): Url?

    @Modifying
    @Query("INSERT INTO urls (id, full_url, short_url) VALUES (:id, :fullUrl, :shortUrl)")
    fun insert(
        id: Long?,
        fullUrl: String,
        shortUrl: String?,
    )
}
