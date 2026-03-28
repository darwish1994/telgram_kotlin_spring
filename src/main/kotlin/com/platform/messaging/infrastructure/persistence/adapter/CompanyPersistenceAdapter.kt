package com.platform.messaging.infrastructure.persistence.adapter

import com.platform.messaging.domain.model.Company
import com.platform.messaging.domain.port.output.CompanyRepositoryPort
import com.platform.messaging.infrastructure.persistence.document.CompanyDocument
import com.platform.messaging.infrastructure.persistence.repository.CompanyMongoRepository
import org.springframework.data.domain.PageRequest
import org.springframework.stereotype.Component

@Component
class CompanyPersistenceAdapter(
    private val repository: CompanyMongoRepository
) : CompanyRepositoryPort {

    override fun save(company: Company): Company =
        repository.save(CompanyDocument.fromDomain(company)).toDomain()

    override fun findById(id: String): Company? =
        repository.findById(id).orElse(null)?.toDomain()

    override fun findByApiKey(apiKey: String): Company? =
        repository.findByApiKey(apiKey)?.toDomain()

    override fun findAll(page: Int, size: Int): List<Company> =
        repository.findAllBy(PageRequest.of(page, size)).map { it.toDomain() }

    override fun existsByApiKey(apiKey: String): Boolean =
        repository.existsByApiKey(apiKey)

    override fun deleteById(id: String) =
        repository.deleteById(id)
}
