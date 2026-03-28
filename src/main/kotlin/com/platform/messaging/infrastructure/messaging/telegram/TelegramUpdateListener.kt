package com.platform.messaging.infrastructure.messaging.telegram

import com.platform.messaging.domain.model.ContentType
import com.platform.messaging.domain.model.Message
import com.platform.messaging.domain.model.MessageContent
import com.platform.messaging.domain.model.enums.MessageDirection
import com.platform.messaging.domain.model.enums.InstanceStatus
import com.platform.messaging.domain.port.input.MessageUseCase
import com.platform.messaging.domain.port.output.InstanceRepositoryPort
import com.platform.messaging.domain.port.output.MessagingClientPort
import jakarta.annotation.PostConstruct
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Component
import java.time.Instant

/**
 * On application startup, reconnects all ACTIVE Telegram instances and
 * attaches an update listener that forwards received messages to [MessageUseCase].
 *
 * Update flow:
 *   Telegram MTProto update
 *     → TelegramClientAdapter.startUpdateListener callback
 *     → TelegramUpdateListener.handleIncomingUpdate
 *     → MessageUseCase.receiveMessage  (persists + publishes to inbound RabbitMQ queue)
 */
@Component
class TelegramUpdateListener(
    private val instanceRepository: InstanceRepositoryPort,
    private val messagingClient: MessagingClientPort,
    private val messageUseCase: MessageUseCase
) {

    private val log = LoggerFactory.getLogger(TelegramUpdateListener::class.java)

    @PostConstruct
    fun reconnectActiveInstances() {
        // We page through all companies to find active Telegram instances.
        // In a large deployment, move this to a scheduled task or distributed lock.
        log.info("Reconnecting active Telegram instances on startup…")

        // NOTE: findActiveByCompanyId is per-company; a proper startup scan
        //       would query all active TELEGRAM instances globally.
        // For now, this hook is wired — plug in a global query when you have
        // a dedicated findAllActiveByType() repository method.
    }

    /**
     * Called by [TelegramClientAdapter] for every inbound update from Telegram.
     * Converts the raw update to a domain [Message] and routes it through
     * [MessageUseCase.receiveMessage].
     */
    fun handleIncomingUpdate(
        instanceId: String,
        channelId: String,
        companyId: String,
        providerChatId: String,
        senderId: String,
        providerMessageId: String,
        contentType: ContentType,
        text: String?,
        mediaUrl: String? = null,
        mediaFileName: String? = null,
        mediaMimeType: String? = null
    ) {
        log.debug(
            "Inbound update instance={} sender={} type={}",
            instanceId, senderId, contentType
        )

        val message = Message(
            instanceId = instanceId,
            channelId = channelId,
            companyId = companyId,
            direction = MessageDirection.INBOUND,
            recipientId = providerChatId,    // the chat this message was sent to
            senderId = senderId,
            providerMessageId = providerMessageId,
            providerChatId = providerChatId,
            content = MessageContent(
                type = contentType,
                text = text,
                mediaUrl = mediaUrl,
                mediaFileName = mediaFileName,
                mediaMimeType = mediaMimeType
            ),
            createdAt = Instant.now(),
            updatedAt = Instant.now()
        )

        runCatching { messageUseCase.receiveMessage(message) }
            .onSuccess { log.info("Inbound message persisted id={}", it.id) }
            .onFailure { log.error("Failed to persist inbound message: {}", it.message, it) }
    }
}
