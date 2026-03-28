package com.platform.messaging.infrastructure.messaging.telegram

import com.platform.messaging.domain.model.Instance
import com.platform.messaging.domain.model.Message
import com.platform.messaging.domain.port.output.ConnectResult
import com.platform.messaging.domain.port.output.MessagingClientPort
import org.slf4j.LoggerFactory
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty
import org.springframework.stereotype.Component

/**
 * Mock Telegram client for local development and integration tests.
 *
 * Activate with: messaging.telegram.mock=true
 */
@Component
@ConditionalOnProperty(name = ["messaging.telegram.mock"], havingValue = "true")
class MockTelegramClient : MessagingClientPort {

    private val log = LoggerFactory.getLogger(MockTelegramClient::class.java)

    override fun connect(instance: Instance): ConnectResult {
        log.info("[MOCK] Connecting instance id={}", instance.id)
        return ConnectResult.Success(sessionString = "mock_session_${instance.id}")
    }

    override fun disconnect(instance: Instance) {
        log.info("[MOCK] Disconnecting instance id={}", instance.id)
    }

    override fun sendMessage(instance: Instance, message: Message): String {
        val providerMessageId = "mock_${System.currentTimeMillis()}"
        log.info(
            "[MOCK] Sent {} message via instance id={} to={} providerMsgId={}",
            message.content.type, instance.id, message.recipientId, providerMessageId
        )
        return providerMessageId
    }

    override fun startUpdateListener(instance: Instance, handler: (Message) -> Unit) {
        log.info("[MOCK] Update listener started for instance id={} (no-op)", instance.id)
    }

    override fun stopUpdateListener(instanceId: String) {
        log.info("[MOCK] Update listener stopped for instance id={}", instanceId)
    }
}
