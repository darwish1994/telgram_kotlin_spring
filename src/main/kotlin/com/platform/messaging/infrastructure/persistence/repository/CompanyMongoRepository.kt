package com.platform.messaging.infrastructure.persistence.repository

import com.platform.messaging.infrastructure.persistence.document.CompanyDocument
import org.springframework.data.domain.Pageable
import org.springframework.data.mongodb.repository.MongoRepository
import org.springframework.stereotype.Repository

@Repository
interface CompanyMongoRepository : MongoRepository<CompanyDocument, String> {
    fun findByApiKey(apiKey: String): CompanyDocument?
    fun existsByApiKey(apiKey: String): Boolean
    fun findAllBy(pageable: Pageable): List<CompanyDocument>
}
