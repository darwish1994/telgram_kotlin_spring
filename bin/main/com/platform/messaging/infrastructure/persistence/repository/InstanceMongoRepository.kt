package com.platform.messaging.infrastructure.persistence.repository

import com.platform.messaging.domain.model.enums.InstanceStatus
import com.platform.messaging.infrastructure.persistence.document.InstanceDocument
import org.springframework.data.domain.Pageable
import org.springframework.data.mongodb.repository.MongoRepository
import org.springframework.stereotype.Repository

@Repository
interface InstanceMongoRepository : MongoRepository<InstanceDocument, String> {
    fun findByChannelId(channelId: String, pageable: Pageable): List<InstanceDocument>
    fun findByCompanyId(companyId: String, pageable: Pageable): List<InstanceDocument>
    fun findByCompanyIdAndStatus(companyId: String, status: InstanceStatus): List<InstanceDocument>
}
