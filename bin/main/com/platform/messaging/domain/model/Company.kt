package com.platform.messaging.domain.model

import java.time.Instant

data class Company(
    val id: String? = null,
    val name: String,
    val apiKey: String,
    val email: String,
    val active: Boolean = true,
    val metadata: Map<String, String> = emptyMap(),
    val createdAt: Instant = Instant.now(),
    val updatedAt: Instant = Instant.now()
)
