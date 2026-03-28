package com.platform.messaging.application.dto.request

import com.platform.messaging.domain.model.ContentType
import io.swagger.v3.oas.annotations.media.Schema
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull

@Schema(description = "Request body for sending a message")
data class SendMessageRequest(
    @Schema(description = "ID of the instance to send the message through", example = "inst_abc123")
    @field:NotBlank(message = "instanceId is required")
    val instanceId: String,

    @Schema(description = "Telegram chat_id or user_id of the recipient", example = "123456789")
    @field:NotBlank(message = "recipientId (chat_id / user_id) is required")
    val recipientId: String,

    @Schema(description = "Message content")
    @field:NotNull(message = "content is required")
    val content: MessageContentRequest,

    @Schema(description = "ISO-8601 datetime to schedule the message for future delivery. Omit to send immediately.", example = "2025-12-31T10:00:00Z")
    val scheduledAt: String? = null,

    @Schema(description = "Arbitrary key-value metadata")
    val metadata: Map<String, String> = emptyMap()
)

@Schema(description = "The content payload of a message")
data class MessageContentRequest(
    @Schema(description = "Content type", example = "TEXT")
    @field:NotNull(message = "content type is required")
    val type: ContentType,

    @Schema(description = "Text body. Required for TEXT type.", example = "Hello!")
    val text: String? = null,

    @Schema(description = "Caption for media messages (PHOTO, VIDEO, DOCUMENT, etc.)", example = "Check this out!")
    val caption: String? = null,

    @Schema(description = "Publicly accessible URL of the media file", example = "https://example.com/photo.jpg")
    val mediaUrl: String? = null,

    @Schema(description = "File name to use for the media upload", example = "photo.jpg")
    val mediaFileName: String? = null,

    @Schema(description = "MIME type of the media file", example = "image/jpeg")
    val mediaMimeType: String? = null,

    @Schema(description = "ID of the message to reply to")
    val replyToMessageId: String? = null,

    @Schema(description = "Extra provider-specific key-value parameters")
    val extra: Map<String, String> = emptyMap()
)
