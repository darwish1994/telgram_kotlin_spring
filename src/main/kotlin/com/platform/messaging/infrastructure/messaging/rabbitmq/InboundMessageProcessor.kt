package com.platform.messaging.infrastructure.messaging.rabbitmq

import com.rabbitmq.client.Channel
import org.slf4j.LoggerFactory
import org.springframework.amqp.rabbit.annotation.RabbitListener
import org.springframework.amqp.support.AmqpHeaders
import org.springframework.messaging.handler.annotation.Header
import org.springframework.stereotype.Component

/**
 * Consumes inbound messages from RabbitMQ.
 *
 * In a production setup this would fan-out to webhooks, WebSocket sessions,
 * or downstream microservices. Here we log and acknowledge.
 *
 * Extend this consumer to push events to WebSocket channels, call customer webhooks,
 * or route to other queues/topics.
 */
@Component
class InboundMessageProcessor {

    private val log = LoggerFactory.getLogger(InboundMessageProcessor::class.java)

    @RabbitListener(
        queues = ["\${messaging.rabbitmq.inbound.queue}"],
        ackMode = "MANUAL",
        containerFactory = "rabbitListenerContainerFactory"
    )
    fun process(
        payload: MessagePayload,
        channel: Channel,
        @Header(AmqpHeaders.DELIVERY_TAG) deliveryTag: Long
    ) {
        log.info(
            "Inbound message received id={} instanceId={} sender={} type={}",
            payload.messageId, payload.instanceId, payload.senderId, payload.contentType
        )

        try {
            // TODO: dispatch to registered webhook URLs per company/channel
            // TODO: push to WebSocket sessions for real-time dashboards
            // TODO: trigger automation flows or bots

            channel.basicAck(deliveryTag, false)
            log.debug("Inbound message id={} processed successfully", payload.messageId)

        } catch (ex: Exception) {
            log.error("Failed to process inbound message id={}", payload.messageId, ex)
            channel.basicNack(deliveryTag, false, false)
        }
    }
}
