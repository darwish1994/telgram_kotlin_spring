package com.platform.messaging.infrastructure.messaging.rabbitmq

import com.platform.messaging.domain.model.enums.MessageStatus
import com.platform.messaging.domain.port.input.MessageUseCase
import com.platform.messaging.domain.port.output.InstanceRepositoryPort
import com.platform.messaging.domain.port.output.MessagingClientPort
import com.rabbitmq.client.Channel
import org.slf4j.LoggerFactory
import org.springframework.amqp.rabbit.annotation.RabbitListener
import org.springframework.amqp.support.AmqpHeaders
import org.springframework.messaging.handler.annotation.Header
import org.springframework.stereotype.Component

/**
 * Consumes outbound messages from RabbitMQ and delivers them via the appropriate
 * messaging client (Telegram MTProto, etc.).
 *
 * Manual acknowledgement ensures a message is only acked after successful delivery.
 * Failed messages are nacked → routed to DLQ after maxRetries exhausted.
 */
@Component
class OutboundMessageConsumer(
    private val messageUseCase: MessageUseCase,
    private val instanceRepository: InstanceRepositoryPort,
    private val messagingClient: MessagingClientPort
) {

    private val log = LoggerFactory.getLogger(OutboundMessageConsumer::class.java)

    @RabbitListener(
        queues = ["\${messaging.rabbitmq.outbound.queue}"],
        ackMode = "MANUAL",
        containerFactory = "rabbitListenerContainerFactory"
    )
    fun consume(
        payload: MessagePayload,
        channel: Channel,
        @Header(AmqpHeaders.DELIVERY_TAG) deliveryTag: Long
    ) {
        log.info("Processing outbound message id={} instanceId={}", payload.messageId, payload.instanceId)

        try {
            messageUseCase.updateMessageStatus(payload.messageId, MessageStatus.SENDING)

            val instance = instanceRepository.findById(payload.instanceId)
                ?: throw IllegalStateException("Instance ${payload.instanceId} not found")

            val message = payload.toDomain()
            val providerMessageId = messagingClient.sendMessage(instance, message)

            messageUseCase.markMessageSent(payload.messageId, providerMessageId, payload.recipientId)

            channel.basicAck(deliveryTag, false)
            log.info("Message id={} delivered, providerMsgId={}", payload.messageId, providerMessageId)

        } catch (ex: Exception) {
            log.error("Failed to deliver message id={}: {}", payload.messageId, ex.message, ex)

            val canRetry = payload.retryCount < payload.maxRetries
            messageUseCase.updateMessageStatus(
                payload.messageId,
                if (canRetry) MessageStatus.QUEUED else MessageStatus.FAILED,
                ex.message
            )

            // nack without requeue → goes to DLQ; retry is handled by re-publishing upstream
            channel.basicNack(deliveryTag, false, false)
        }
    }
}
