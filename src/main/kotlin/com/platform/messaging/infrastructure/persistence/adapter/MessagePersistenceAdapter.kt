package com.platform.messaging.infrastructure.persistence.adapter

import com.platform.messaging.domain.model.Message
import com.platform.messaging.domain.model.enums.MessageStatus
import com.platform.messaging.domain.port.output.MessageRepositoryPort
import com.platform.messaging.infrastructure.persistence.document.MessageDocument
import com.platform.messaging.infrastructure.persistence.repository.MessageMongoRepository
import org.springframework.data.domain.PageRequest
import org.springframework.data.mongodb.core.MongoTemplate
import org.springframework.data.mongodb.core.query.Criteria
import org.springframework.data.mongodb.core.query.Query
import org.springframework.data.mongodb.core.query.Update
import org.springframework.stereotype.Component
import java.time.Instant

@Component
class MessagePersistenceAdapter(
    private val repository: MessageMongoRepository,
    private val mongoTemplate: MongoTemplate
) : MessageRepositoryPort {

    override fun save(message: Message): Message =
        repository.save(MessageDocument.fromDomain(message)).toDomain()

    override fun findById(id: String): Message? =
        repository.findById(id).orElse(null)?.toDomain()

    override fun findByInstanceId(instanceId: String, page: Int, size: Int): List<Message> =
        repository.findByInstanceIdOrderByCreatedAtDesc(instanceId, PageRequest.of(page, size))
            .map { it.toDomain() }

    override fun findByCompanyId(companyId: String, page: Int, size: Int): List<Message> =
        repository.findByCompanyIdOrderByCreatedAtDesc(companyId, PageRequest.of(page, size))
            .map { it.toDomain() }

    override fun updateStatus(id: String, status: MessageStatus, error: String?): Message? {
        val query = Query.query(Criteria.where("_id").`is`(id))
        val update = Update()
            .set("status", status)
            .set("updatedAt", Instant.now())

        if (error != null) update.set("lastError", error)
        if (status == MessageStatus.SENT) update.set("sentAt", Instant.now())
        if (status == MessageStatus.DELIVERED) update.set("deliveredAt", Instant.now())
        if (status == MessageStatus.FAILED) update.inc("retryCount", 1)

        mongoTemplate.updateFirst(query, update, MessageDocument::class.java)
        return findById(id)
    }

    override fun updateProviderIds(id: String, providerMessageId: String, providerChatId: String): Message? {
        val query = Query.query(Criteria.where("_id").`is`(id))
        val update = Update()
            .set("providerMessageId", providerMessageId)
            .set("providerChatId", providerChatId)
            .set("updatedAt", Instant.now())

        mongoTemplate.updateFirst(query, update, MessageDocument::class.java)
        return findById(id)
    }
}
