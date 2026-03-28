package com.platform.messaging.application.dto.response

import com.platform.messaging.domain.model.Message
import com.platform.messaging.domain.model.MessageContent
import com.platform.messaging.domain.model.enums.MessageDirection
import com.platform.messaging.domain.model.enums.MessageStatus
import java.time.Instant

data class MessageResponse(
    val id: String,
    val instanceId: String,
    val channelId: String,
    val companyId: String,
    val direction: MessageDirection,
    val status: MessageStatus,
    val recipientId: String,
    val senderId: String?,
    val content: MessageContent,
    val providerMessageId: String?,
    val retryCount: Int,
    val lastError: String?,
    val metadata: Map<String, String>,
    val sentAt: Instant?,
    val deliveredAt: Instant?,
    val createdAt: Instant,
    val updatedAt: Instant
) {
    companion object {
        fun from(message: Message) = MessageResponse(
            id = message.id!!,
            instanceId = message.instanceId,
            channelId = message.channelId,
            companyId = message.companyId,
            direction = message.direction,
            status = message.status,
            recipientId = message.recipientId,
            senderId = message.senderId,
            content = message.content,
            providerMessageId = message.providerMessageId,
            retryCount = message.retryCount,
            lastError = message.lastError,
            metadata = message.metadata,
            sentAt = message.sentAt,
            deliveredAt = message.deliveredAt,
            createdAt = message.createdAt,
            updatedAt = message.updatedAt
        )
    }
}
