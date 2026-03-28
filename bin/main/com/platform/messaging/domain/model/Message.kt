package com.platform.messaging.domain.model

import com.platform.messaging.domain.model.enums.MessageDirection
import com.platform.messaging.domain.model.enums.MessageStatus
import java.time.Instant

data class Message(
    val id: String? = null,
    val instanceId: String,
    val channelId: String,
    val companyId: String,
    val direction: MessageDirection,
    val status: MessageStatus = MessageStatus.PENDING,

    // Routing
    val recipientId: String,           // Telegram chat_id / user_id
    val senderId: String? = null,      // null for OUTBOUND (we are the sender)

    // Content
    val content: MessageContent,

    // Provider-level tracking
    val providerMessageId: String? = null,   // Telegram message_id after send
    val providerChatId: String? = null,

    // Retry tracking
    val retryCount: Int = 0,
    val maxRetries: Int = 3,
    val lastError: String? = null,

    val metadata: Map<String, String> = emptyMap(),
    val scheduledAt: Instant? = null,
    val sentAt: Instant? = null,
    val deliveredAt: Instant? = null,
    val createdAt: Instant = Instant.now(),
    val updatedAt: Instant = Instant.now()
) {
    fun canRetry(): Boolean = retryCount < maxRetries && status != MessageStatus.CANCELLED
}

data class MessageContent(
    val type: ContentType,
    val text: String? = null,
    val caption: String? = null,
    val mediaUrl: String? = null,
    val mediaFileName: String? = null,
    val mediaMimeType: String? = null,
    val mediaSize: Long? = null,
    val replyToMessageId: String? = null,
    val extra: Map<String, String> = emptyMap()
)

enum class ContentType {
    TEXT,
    PHOTO,
    VIDEO,
    AUDIO,
    VOICE,
    DOCUMENT,
    STICKER,
    LOCATION,
    CONTACT
}
