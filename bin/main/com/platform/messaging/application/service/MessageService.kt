package com.platform.messaging.application.service

import com.platform.messaging.domain.exception.EntityNotFoundException
import com.platform.messaging.domain.exception.InstanceNotActiveException
import com.platform.messaging.domain.model.Message
import com.platform.messaging.domain.model.enums.InstanceStatus
import com.platform.messaging.domain.model.enums.MessageStatus
import com.platform.messaging.domain.port.input.MessageUseCase
import com.platform.messaging.domain.port.output.InstanceRepositoryPort
import com.platform.messaging.domain.port.output.MessagePublisherPort
import com.platform.messaging.domain.port.output.MessageRepositoryPort
import org.slf4j.LoggerFactory
import org.slf4j.MDC
import org.springframework.stereotype.Service
import java.time.Instant

@Service
class MessageService(
    private val messageRepository: MessageRepositoryPort,
    private val instanceRepository: InstanceRepositoryPort,
    private val messagePublisher: MessagePublisherPort
) : MessageUseCase {

    private val log = LoggerFactory.getLogger(MessageService::class.java)

    override fun sendMessage(message: Message): Message {
        val instance = instanceRepository.findById(message.instanceId)
            ?: throw EntityNotFoundException("Instance", message.instanceId)

        if (instance.status != InstanceStatus.ACTIVE) {
            throw InstanceNotActiveException(message.instanceId)
        }

        val persisted = messageRepository.save(
            message.copy(
                status = MessageStatus.PENDING,
                createdAt = Instant.now(),
                updatedAt = Instant.now()
            )
        )

        messagePublisher.publishOutbound(persisted)

        val queued = messageRepository.updateStatus(persisted.id!!, MessageStatus.QUEUED, null)
            ?: persisted

        log.info("Queued outbound message id={} instanceId={} recipient={}",
            queued.id, queued.instanceId, queued.recipientId)

        return queued
    }

    override fun markMessageSent(messageId: String, providerMessageId: String, providerChatId: String): Message {
        val updated = messageRepository.updateProviderIds(messageId, providerMessageId, providerChatId)
            ?: throw EntityNotFoundException("Message", messageId)
        return messageRepository.updateStatus(messageId, MessageStatus.SENT, null)
            ?: updated
    }

    override fun receiveMessage(message: Message): Message {
        val persisted = messageRepository.save(
            message.copy(
                status = MessageStatus.DELIVERED,
                createdAt = Instant.now(),
                updatedAt = Instant.now()
            )
        )
        messagePublisher.publishInbound(persisted)

        log.info("Received inbound message id={} instanceId={} sender={}",
            persisted.id, persisted.instanceId, persisted.senderId)

        return persisted
    }

    override fun getMessageById(id: String): Message =
        messageRepository.findById(id) ?: throw EntityNotFoundException("Message", id)

    override fun getMessagesByInstanceId(instanceId: String, page: Int, size: Int): List<Message> =
        messageRepository.findByInstanceId(instanceId, page, size)

    override fun getMessagesByCompanyId(companyId: String, page: Int, size: Int): List<Message> =
        messageRepository.findByCompanyId(companyId, page, size)

    override fun updateMessageStatus(messageId: String, status: MessageStatus, error: String?): Message {
        return messageRepository.updateStatus(messageId, status, error)
            ?: throw EntityNotFoundException("Message", messageId)
    }
}
