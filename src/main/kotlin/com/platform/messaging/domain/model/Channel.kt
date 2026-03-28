package com.platform.messaging.domain.model

import java.time.Instant

data class Channel(
    val id: String? = null,
    val companyId: String,
    val name: String,
    val description: String? = null,
    val active: Boolean = true,
    val metadata: Map<String, String> = emptyMap(),
    val createdAt: Instant = Instant.now(),
    val updatedAt: Instant = Instant.now()
)
