package com.platform.messaging.application.service

import com.platform.messaging.domain.exception.DuplicateEntityException
import com.platform.messaging.domain.exception.EntityNotFoundException
import com.platform.messaging.domain.model.Company
import com.platform.messaging.domain.port.input.CompanyUseCase
import com.platform.messaging.domain.port.output.CompanyRepositoryPort
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import java.time.Instant
import java.util.UUID

@Service
class CompanyService(
    private val companyRepository: CompanyRepositoryPort
) : CompanyUseCase {

    private val log = LoggerFactory.getLogger(CompanyService::class.java)

    override fun createCompany(company: Company): Company {
        val apiKey = generateApiKey()
        if (companyRepository.existsByApiKey(apiKey)) {
            // Extremely unlikely — retry once
            return createCompany(company)
        }
        val toSave = company.copy(apiKey = apiKey, createdAt = Instant.now(), updatedAt = Instant.now())
        return companyRepository.save(toSave).also {
            log.info("Created company id={} name={}", it.id, it.name)
        }
    }

    override fun getCompanyById(id: String): Company =
        companyRepository.findById(id) ?: throw EntityNotFoundException("Company", id)

    override fun getCompanyByApiKey(apiKey: String): Company =
        companyRepository.findByApiKey(apiKey) ?: throw EntityNotFoundException("Company", "apiKey=$apiKey")

    override fun listCompanies(page: Int, size: Int): List<Company> =
        companyRepository.findAll(page, size)

    override fun updateCompany(id: String, company: Company): Company {
        val existing = getCompanyById(id)
        val updated = existing.copy(
            name = company.name,
            email = company.email,
            metadata = company.metadata,
            updatedAt = Instant.now()
        )
        return companyRepository.save(updated).also {
            log.info("Updated company id={}", id)
        }
    }

    override fun deactivateCompany(id: String): Company {
        val existing = getCompanyById(id)
        val updated = existing.copy(active = false, updatedAt = Instant.now())
        return companyRepository.save(updated).also {
            log.info("Deactivated company id={}", id)
        }
    }

    override fun regenerateApiKey(id: String): Company {
        val existing = getCompanyById(id)
        val updated = existing.copy(apiKey = generateApiKey(), updatedAt = Instant.now())
        return companyRepository.save(updated).also {
            log.info("Regenerated API key for company id={}", id)
        }
    }

    private fun generateApiKey(): String = "mpk_${UUID.randomUUID().toString().replace("-", "")}"
}
