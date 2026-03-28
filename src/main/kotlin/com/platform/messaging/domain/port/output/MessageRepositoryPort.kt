package com.platform.messaging.domain.port.output

import com.platform.messaging.domain.model.Message
import com.platform.messaging.domain.model.enums.MessageStatus

interface MessageRepositoryPort {
    fun save(message: Message): Message
    fun findById(id: String): Message?
    fun findByInstanceId(instanceId: String, page: Int, size: Int): List<Message>
    fun findByCompanyId(companyId: String, page: Int, size: Int): List<Message>
    fun updateStatus(id: String, status: MessageStatus, error: String?): Message?
    fun updateProviderIds(id: String, providerMessageId: String, providerChatId: String): Message?
}
