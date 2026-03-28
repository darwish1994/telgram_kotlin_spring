package com.platform.messaging.infrastructure.persistence.document

import com.platform.messaging.domain.model.ContentType
import com.platform.messaging.domain.model.Message
import com.platform.messaging.domain.model.MessageContent
import com.platform.messaging.domain.model.enums.MessageDirection
import com.platform.messaging.domain.model.enums.MessageStatus
import org.springframework.data.annotation.Id
import org.springframework.data.annotation.Version
import org.springframework.data.mongodb.core.index.CompoundIndex
import org.springframework.data.mongodb.core.index.CompoundIndexes
import org.springframework.data.mongodb.core.index.Indexed
import org.springframework.data.mongodb.core.mapping.Document
import java.time.Instant

@Document(collection = "messages")
@CompoundIndexes(
    CompoundIndex(def = "{'instanceId': 1, 'createdAt': -1}"),
    CompoundIndex(def = "{'companyId': 1, 'createdAt': -1}"),
    CompoundIndex(def = "{'status': 1, 'createdAt': -1}")
)
data class MessageDocument(
    @Id val id: String? = null,
    @Indexed val instanceId: String,
    @Indexed val channelId: String,
    @Indexed val companyId: String,
    val direction: MessageDirection,
    val status: MessageStatus = MessageStatus.PENDING,
    val recipientId: String,
    val senderId: String? = null,
    val content: MessageContentEmbedded,
    val providerMessageId: String? = null,
    val providerChatId: String? = null,
    val retryCount: Int = 0,
    val maxRetries: Int = 3,
    val lastError: String? = null,
    val metadata: Map<String, String> = emptyMap(),
    val scheduledAt: Instant? = null,
    val sentAt: Instant? = null,
    val deliveredAt: Instant? = null,
    val createdAt: Instant = Instant.now(),
    val updatedAt: Instant = Instant.now(),
    @Version val version: Long? = null
) {
    fun toDomain() = Message(
        id = id,
        instanceId = instanceId,
        channelId = channelId,
        companyId = companyId,
        direction = direction,
        status = status,
        recipientId = recipientId,
        senderId = senderId,
        content = content.toDomain(),
        providerMessageId = providerMessageId,
        providerChatId = providerChatId,
        retryCount = retryCount,
        maxRetries = maxRetries,
        lastError = lastError,
        metadata = metadata,
        scheduledAt = scheduledAt,
        sentAt = sentAt,
        deliveredAt = deliveredAt,
        createdAt = createdAt,
        updatedAt = updatedAt
    )

    companion object {
        fun fromDomain(message: Message) = MessageDocument(
            id = message.id,
            instanceId = message.instanceId,
            channelId = message.channelId,
            companyId = message.companyId,
            direction = message.direction,
            status = message.status,
            recipientId = message.recipientId,
            senderId = message.senderId,
            content = MessageContentEmbedded.fromDomain(message.content),
            providerMessageId = message.providerMessageId,
            providerChatId = message.providerChatId,
            retryCount = message.retryCount,
            maxRetries = message.maxRetries,
            lastError = message.lastError,
            metadata = message.metadata,
            scheduledAt = message.scheduledAt,
            sentAt = message.sentAt,
            deliveredAt = message.deliveredAt,
            createdAt = message.createdAt,
            updatedAt = message.updatedAt
        )
    }
}

data class MessageContentEmbedded(
    val type: ContentType,
    val text: String? = null,
    val caption: String? = null,
    val mediaUrl: String? = null,
    val mediaFileName: String? = null,
    val mediaMimeType: String? = null,
    val mediaSize: Long? = null,
    val replyToMessageId: String? = null,
    val extra: Map<String, String> = emptyMap()
) {
    fun toDomain() = MessageContent(
        type = type,
        text = text,
        caption = caption,
        mediaUrl = mediaUrl,
        mediaFileName = mediaFileName,
        mediaMimeType = mediaMimeType,
        mediaSize = mediaSize,
        replyToMessageId = replyToMessageId,
        extra = extra
    )

    companion object {
        fun fromDomain(content: MessageContent) = MessageContentEmbedded(
            type = content.type,
            text = content.text,
            caption = content.caption,
            mediaUrl = content.mediaUrl,
            mediaFileName = content.mediaFileName,
            mediaMimeType = content.mediaMimeType,
            mediaSize = content.mediaSize,
            replyToMessageId = content.replyToMessageId,
            extra = content.extra
        )
    }
}
