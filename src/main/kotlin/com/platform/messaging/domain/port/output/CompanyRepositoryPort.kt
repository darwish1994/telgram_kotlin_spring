package com.platform.messaging.domain.port.output

import com.platform.messaging.domain.model.Company

interface CompanyRepositoryPort {
    fun save(company: Company): Company
    fun findById(id: String): Company?
    fun findByApiKey(apiKey: String): Company?
    fun findAll(page: Int, size: Int): List<Company>
    fun existsByApiKey(apiKey: String): Boolean
    fun deleteById(id: String)
}
