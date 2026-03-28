package com.platform.messaging.infrastructure.persistence.document

import com.platform.messaging.domain.model.Company
import org.springframework.data.annotation.Id
import org.springframework.data.annotation.Version
import org.springframework.data.mongodb.core.index.Indexed
import org.springframework.data.mongodb.core.mapping.Document
import java.time.Instant

@Document(collection = "companies")
data class CompanyDocument(
    @Id val id: String? = null,
    val name: String,
    @Indexed(unique = true) val apiKey: String,
    val email: String,
    val active: Boolean = true,
    val metadata: Map<String, String> = emptyMap(),
    val createdAt: Instant = Instant.now(),
    val updatedAt: Instant = Instant.now(),
    @Version val version: Long? = null
) {
    fun toDomain() = Company(
        id = id,
        name = name,
        apiKey = apiKey,
        email = email,
        active = active,
        metadata = metadata,
        createdAt = createdAt,
        updatedAt = updatedAt
    )

    companion object {
        fun fromDomain(company: Company) = CompanyDocument(
            id = company.id,
            name = company.name,
            apiKey = company.apiKey,
            email = company.email,
            active = company.active,
            metadata = company.metadata,
            createdAt = company.createdAt,
            updatedAt = company.updatedAt
        )
    }
}
