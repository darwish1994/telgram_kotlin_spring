package com.platform.messaging.application.dto.response

import com.platform.messaging.domain.model.Company
import java.time.Instant

data class CompanyResponse(
    val id: String,
    val name: String,
    val email: String,
    val apiKey: String,
    val active: Boolean,
    val metadata: Map<String, String>,
    val createdAt: Instant,
    val updatedAt: Instant
) {
    companion object {
        fun from(company: Company) = CompanyResponse(
            id = company.id!!,
            name = company.name,
            email = company.email,
            apiKey = company.apiKey,
            active = company.active,
            metadata = company.metadata,
            createdAt = company.createdAt,
            updatedAt = company.updatedAt
        )
    }
}
