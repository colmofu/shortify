package com.colmofu.shortify

import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import org.sqids.Sqids

@RestController
@RequestMapping("/")
class UrlController(
    private val sqids: Sqids,
    private val service: UrlService,
) {
    private val logger: Logger = LoggerFactory.getLogger(UrlController::class.java)

    @GetMapping
    fun healthcheck(): ResponseEntity<String> = ResponseEntity.ok("OK")

    @PostMapping
    fun createShortUrl(
        @RequestBody url: Url,
    ): ResponseEntity<Url> {
        logger.info("POST request: full url: '{}'", url.fullUrl)

        val existingUrl: Url? = service.getExistingUrl(url.fullUrl)
        logger.info("DEBUG 2: existingUrl: {}", existingUrl)
        if (existingUrl != null) {
            return ResponseEntity.ok(existingUrl)
        }

        val id: Long = service.getNextId()
        val shortUrl: String = sqids.encode(listOf(id))
        val updatedUrl: Url =
            url.copy(
                shortUrl = shortUrl,
                id = id,
            )

        val newUrl = service.save(updatedUrl)
        logger.info("Successful POST request: full url: '{}',shortened alias '{}'.", url.fullUrl, newUrl.shortUrl)
        return ResponseEntity.ok(newUrl)
    }

    @GetMapping("/{shortUrl}")
    fun getFullUrl(
        @PathVariable shortUrl: String,
    ): ResponseEntity<Url> {
        logger.info("GET request: alias: {}", shortUrl)
        val id: List<Long> = sqids.decode(shortUrl)
        val url = service.getUrl(id[0])
        return if (url != null) {
            logger.info("Successful GET request: alias '{}', resolved URL '{}'", url.shortUrl, url.fullUrl)
            ResponseEntity.ok(url)
        } else {
            logger.info("Unsuccessful GET request: alias '{}',", shortUrl)
            ResponseEntity.notFound().build()
        }
    }
}
