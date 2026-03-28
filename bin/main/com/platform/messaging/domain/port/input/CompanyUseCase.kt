package com.platform.messaging.domain.port.input

import com.platform.messaging.domain.model.Company

interface CompanyUseCase {
    fun createCompany(company: Company): Company
    fun getCompanyById(id: String): Company
    fun getCompanyByApiKey(apiKey: String): Company
    fun listCompanies(page: Int, size: Int): List<Company>
    fun updateCompany(id: String, company: Company): Company
    fun deactivateCompany(id: String): Company
    fun regenerateApiKey(id: String): Company
}
