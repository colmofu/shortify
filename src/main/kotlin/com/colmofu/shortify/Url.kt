package com.colmofu.shortify

import org.springframework.data.annotation.Id
import org.springframework.data.relational.core.mapping.Table

@Table("urls")
data class Url(
    val fullUrl: String,
    val shortUrl: String?,
    @Id val id: Long?,
)
