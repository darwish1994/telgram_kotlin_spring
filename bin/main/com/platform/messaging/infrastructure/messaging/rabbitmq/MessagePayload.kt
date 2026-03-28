package com.platform.messaging.infrastructure.messaging.rabbitmq

import com.platform.messaging.domain.model.ContentType
import com.platform.messaging.domain.model.Message
import com.platform.messaging.domain.model.MessageContent
import com.platform.messaging.domain.model.enums.MessageDirection
import com.platform.messaging.domain.model.enums.MessageStatus
import java.time.Instant

/**
 * Serializable payload exchanged over RabbitMQ.
 * Intentionally flat — avoids domain class coupling with the broker.
 */
data class MessagePayload(
    val messageId: String,
    val instanceId: String,
    val channelId: String,
    val companyId: String,
    val direction: MessageDirection,
    val status: MessageStatus,
    val recipientId: String,
    val senderId: String?,
    val contentType: ContentType,
    val text: String?,
    val caption: String?,
    val mediaUrl: String?,
    val mediaFileName: String?,
    val mediaMimeType: String?,
    val mediaSize: Long?,
    val replyToMessageId: String?,
    val providerMessageId: String?,
    val retryCount: Int,
    val maxRetries: Int,
    val metadata: Map<String, String>,
    val createdAt: Instant
) {
    fun toDomain() = Message(
        id = messageId,
        instanceId = instanceId,
        channelId = channelId,
        companyId = companyId,
        direction = direction,
        status = status,
        recipientId = recipientId,
        senderId = senderId,
        content = MessageContent(
            type = contentType,
            text = text,
            caption = caption,
            mediaUrl = mediaUrl,
            mediaFileName = mediaFileName,
            mediaMimeType = mediaMimeType,
            mediaSize = mediaSize,
            replyToMessageId = replyToMessageId
        ),
        providerMessageId = providerMessageId,
        retryCount = retryCount,
        maxRetries = maxRetries,
        metadata = metadata,
        createdAt = createdAt
    )

    companion object {
        fun fromDomain(message: Message) = MessagePayload(
            messageId = message.id ?: error("Message must be persisted before publishing"),
            instanceId = message.instanceId,
            channelId = message.channelId,
            companyId = message.companyId,
            direction = message.direction,
            status = message.status,
            recipientId = message.recipientId,
            senderId = message.senderId,
            contentType = message.content.type,
            text = message.content.text,
            caption = message.content.caption,
            mediaUrl = message.content.mediaUrl,
            mediaFileName = message.content.mediaFileName,
            mediaMimeType = message.content.mediaMimeType,
            mediaSize = message.content.mediaSize,
            replyToMessageId = message.content.replyToMessageId,
            providerMessageId = message.providerMessageId,
            retryCount = message.retryCount,
            maxRetries = message.maxRetries,
            metadata = message.metadata,
            createdAt = message.createdAt
        )
    }
}
