package com.colmofu.shortify

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.sqids.Sqids

@Configuration
class SqidsConfig {
    @Bean
    fun sqids(): Sqids = Sqids.builder().build()
}
