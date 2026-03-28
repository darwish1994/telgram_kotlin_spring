package com.platform.messaging.infrastructure.messaging.rabbitmq

import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.amqp.core.*
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory
import org.springframework.amqp.rabbit.connection.ConnectionFactory
import org.springframework.amqp.rabbit.core.RabbitTemplate
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter
import org.springframework.amqp.support.converter.MessageConverter
import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class RabbitMQConfig(
    @Value("\${messaging.rabbitmq.outbound.exchange}") private val outboundExchange: String,
    @Value("\${messaging.rabbitmq.outbound.queue}") private val outboundQueue: String,
    @Value("\${messaging.rabbitmq.outbound.dlq}") private val outboundDlq: String,
    @Value("\${messaging.rabbitmq.outbound.routing-key}") private val outboundRoutingKey: String,
    @Value("\${messaging.rabbitmq.inbound.exchange}") private val inboundExchange: String,
    @Value("\${messaging.rabbitmq.inbound.queue}") private val inboundQueue: String,
    @Value("\${messaging.rabbitmq.inbound.dlq}") private val inboundDlq: String,
    @Value("\${messaging.rabbitmq.inbound.routing-key}") private val inboundRoutingKey: String,
) {

    // ── Outbound (send to Telegram) ────────────────────────────────────────────

    @Bean fun outboundDlqQueue(): Queue =
        QueueBuilder.durable(outboundDlq).build()

    @Bean fun outboundMainQueue(): Queue =
        QueueBuilder.durable(outboundQueue)
            .withArgument("x-dead-letter-exchange", "")
            .withArgument("x-dead-letter-routing-key", outboundDlq)
            .withArgument("x-message-ttl", 86_400_000L)   // 24 h TTL
            .build()

    @Bean fun outboundTopicExchange(): TopicExchange =
        TopicExchange(outboundExchange, true, false)

    @Bean fun outboundBinding(): Binding =
        BindingBuilder.bind(outboundMainQueue())
            .to(outboundTopicExchange())
            .with(outboundRoutingKey)

    // ── Inbound (received from Telegram) ──────────────────────────────────────

    @Bean fun inboundDlqQueue(): Queue =
        QueueBuilder.durable(inboundDlq).build()

    @Bean fun inboundMainQueue(): Queue =
        QueueBuilder.durable(inboundQueue)
            .withArgument("x-dead-letter-exchange", "")
            .withArgument("x-dead-letter-routing-key", inboundDlq)
            .withArgument("x-message-ttl", 86_400_000L)
            .build()

    @Bean fun inboundTopicExchange(): TopicExchange =
        TopicExchange(inboundExchange, true, false)

    @Bean fun inboundBinding(): Binding =
        BindingBuilder.bind(inboundMainQueue())
            .to(inboundTopicExchange())
            .with(inboundRoutingKey)

    // ── Infrastructure ────────────────────────────────────────────────────────

    @Bean
    fun messageConverter(objectMapper: ObjectMapper): MessageConverter =
        Jackson2JsonMessageConverter(objectMapper)

    @Bean
    fun rabbitTemplate(connectionFactory: ConnectionFactory, messageConverter: MessageConverter): RabbitTemplate =
        RabbitTemplate(connectionFactory).apply {
            this.messageConverter = messageConverter
            isChannelTransacted = true
            setConfirmCallback { _, ack, cause ->
                if (!ack) {
                    // Publisher confirm NACK — log and alert
                    org.slf4j.LoggerFactory.getLogger(RabbitMQConfig::class.java)
                        .error("RabbitMQ publisher NACK: {}", cause)
                }
            }
        }

    @Bean
    fun rabbitListenerContainerFactory(
        connectionFactory: ConnectionFactory,
        messageConverter: MessageConverter
    ): SimpleRabbitListenerContainerFactory =
        SimpleRabbitListenerContainerFactory().apply {
            setConnectionFactory(connectionFactory)
            setMessageConverter(messageConverter)
            setPrefetchCount(10)
            setConcurrentConsumers(3)
            setMaxConcurrentConsumers(10)
            setDefaultRequeueRejected(false)
        }
}
