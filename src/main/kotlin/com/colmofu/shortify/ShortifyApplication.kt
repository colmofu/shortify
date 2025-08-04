package com.colmofu.shortify

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication

@SpringBootApplication
class ShortifyApplication

fun main(args: Array<String>) {
    runApplication<ShortifyApplication>(*args)
}
