package com.colmofu.shortify

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication
import org.springframework.data.jdbc.repository.config.EnableJdbcRepositories

@SpringBootApplication
@EnableJdbcRepositories
class ShortifyApplication

fun main(args: Array<String>) {
    @Suppress("SpreadOperator")
    runApplication<ShortifyApplication>(*args)
}
