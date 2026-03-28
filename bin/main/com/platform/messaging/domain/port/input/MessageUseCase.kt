package com.platform.messaging.domain.port.input

import com.platform.messaging.domain.model.Message
import com.platform.messaging.domain.model.enums.MessageStatus

interface MessageUseCase {
    /** Validates and enqueues an outbound message. Returns the persisted Message with QUEUED status. */
    fun sendMessage(message: Message): Message

    /** Called by the worker after actual delivery; updates status and provider IDs. */
    fun markMessageSent(messageId: String, providerMessageId: String, providerChatId: String): Message

    /** Called when an inbound message arrives from the platform. */
    fun receiveMessage(message: Message): Message

    fun getMessageById(id: String): Message
    fun getMessagesByInstanceId(instanceId: String, page: Int, size: Int): List<Message>
    fun getMessagesByCompanyId(companyId: String, page: Int, size: Int): List<Message>
    fun updateMessageStatus(messageId: String, status: MessageStatus, error: String? = null): Message
}
