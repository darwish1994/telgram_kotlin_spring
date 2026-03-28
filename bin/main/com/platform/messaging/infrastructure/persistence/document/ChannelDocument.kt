package com.platform.messaging.infrastructure.persistence.document

import com.platform.messaging.domain.model.Channel
import org.springframework.data.annotation.Id
import org.springframework.data.annotation.Version
import org.springframework.data.mongodb.core.index.CompoundIndex
import org.springframework.data.mongodb.core.index.Indexed
import org.springframework.data.mongodb.core.mapping.Document
import java.time.Instant

@Document(collection = "channels")
@CompoundIndex(def = "{'companyId': 1, 'name': 1}", unique = true)
data class ChannelDocument(
    @Id val id: String? = null,
    @Indexed val companyId: String,
    val name: String,
    val description: String? = null,
    val active: Boolean = true,
    val metadata: Map<String, String> = emptyMap(),
    val createdAt: Instant = Instant.now(),
    val updatedAt: Instant = Instant.now(),
    @Version val version: Long? = null
) {
    fun toDomain() = Channel(
        id = id,
        companyId = companyId,
        name = name,
        description = description,
        active = active,
        metadata = metadata,
        createdAt = createdAt,
        updatedAt = updatedAt
    )

    companion object {
        fun fromDomain(channel: Channel) = ChannelDocument(
            id = channel.id,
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
