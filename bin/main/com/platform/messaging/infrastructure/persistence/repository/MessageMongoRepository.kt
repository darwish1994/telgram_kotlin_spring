package com.platform.messaging.infrastructure.persistence.repository

import com.platform.messaging.infrastructure.persistence.document.MessageDocument
import org.springframework.data.domain.Pageable
import org.springframework.data.mongodb.repository.MongoRepository
import org.springframework.stereotype.Repository

@Repository
interface MessageMongoRepository : MongoRepository<MessageDocument, String> {
    fun findByInstanceIdOrderByCreatedAtDesc(instanceId: String, pageable: Pageable): List<MessageDocument>
    fun findByCompanyIdOrderByCreatedAtDesc(companyId: String, pageable: Pageable): List<MessageDocument>
}
