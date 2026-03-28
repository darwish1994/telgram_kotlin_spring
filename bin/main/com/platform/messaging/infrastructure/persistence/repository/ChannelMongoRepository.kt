package com.platform.messaging.infrastructure.persistence.repository

import com.platform.messaging.infrastructure.persistence.document.ChannelDocument
import org.springframework.data.domain.Pageable
import org.springframework.data.mongodb.repository.MongoRepository
import org.springframework.stereotype.Repository

@Repository
interface ChannelMongoRepository : MongoRepository<ChannelDocument, String> {
    fun findByCompanyId(companyId: String, pageable: Pageable): List<ChannelDocument>
    fun existsByCompanyIdAndName(companyId: String, name: String): Boolean
}
