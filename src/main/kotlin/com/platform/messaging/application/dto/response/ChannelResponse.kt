package com.platform.messaging.application.dto.response

import com.platform.messaging.domain.model.Channel
import java.time.Instant

data class ChannelResponse(
    val id: String,
    val companyId: String,
    val name: String,
    val description: String?,
    val active: Boolean,
    val metadata: Map<String, String>,
    val createdAt: Instant,
    val updatedAt: Instant
) {
    companion object {
        fun from(channel: Channel) = ChannelResponse(
            id = channel.id!!,
            companyId = channel.companyId,
            name = channel.name,
            description = channel.description,
            active = channel.active,
            metadata = channel.metadata,
            createdAt = channel.createdAt,
            updatedAt = channel.updatedAt
        )
    }
}
