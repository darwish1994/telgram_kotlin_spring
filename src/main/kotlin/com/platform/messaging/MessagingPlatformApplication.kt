package com.platform.messaging

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication
import org.springframework.scheduling.annotation.EnableAsync
import org.springframework.scheduling.annotation.EnableScheduling

@SpringBootApplication
@EnableAsync
@EnableScheduling
class MessagingPlatformApplication

fun main(args: Array<String>) {
    runApplication<MessagingPlatformApplication>(*args)
}
