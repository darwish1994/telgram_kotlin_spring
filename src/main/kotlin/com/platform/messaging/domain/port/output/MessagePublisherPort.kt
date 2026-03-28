package com.platform.messaging.domain.port.output

import com.platform.messaging.domain.model.Message

/**
 * Driven port — publishes domain messages to the async messaging layer (RabbitMQ).
 */
interface MessagePublisherPort {
    /** Push an outbound message to the send queue. */
    fun publishOutbound(message: Message)

    /** Push a received inbound message for downstream processing / webhooks. */
    fun publishInbound(message: Message)
}
