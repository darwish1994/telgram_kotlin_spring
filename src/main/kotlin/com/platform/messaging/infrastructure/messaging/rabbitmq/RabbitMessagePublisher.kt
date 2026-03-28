package com.platform.messaging.infrastructure.messaging.rabbitmq

import com.platform.messaging.domain.model.Message
import com.platform.messaging.domain.port.output.MessagePublisherPort
import org.slf4j.LoggerFactory
import org.springframework.amqp.rabbit.core.RabbitTemplate
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Component

@Component
class RabbitMessagePublisher(
    private val rabbitTemplate: RabbitTemplate,
    @Value("\${messaging.rabbitmq.outbound.exchange}") private val outboundExchange: String,
    @Value("\${messaging.rabbitmq.outbound.routing-key}") private val outboundRoutingKey: String,
    @Value("\${messaging.rabbitmq.inbound.exchange}") private val inboundExchange: String,
    @Value("\${messaging.rabbitmq.inbound.routing-key}") private val inboundRoutingKey: String,
) : MessagePublisherPort {

    private val log = LoggerFactory.getLogger(RabbitMessagePublisher::class.java)

    override fun publishOutbound(message: Message) {
        val payload = MessagePayload.fromDomain(message)
        rabbitTemplate.convertAndSend(outboundExchange, outboundRoutingKey, payload)
        log.debug("Published outbound message id={} to exchange={}", message.id, outboundExchange)
    }

    override fun publishInbound(message: Message) {
        val payload = MessagePayload.fromDomain(message)
        rabbitTemplate.convertAndSend(inboundExchange, inboundRoutingKey, payload)
        log.debug("Published inbound message id={} to exchange={}", message.id, inboundExchange)
    }
}
