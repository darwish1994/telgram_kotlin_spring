package com.platform.messaging.infrastructure.persistence.adapter

import com.platform.messaging.domain.model.Channel
import com.platform.messaging.domain.port.output.ChannelRepositoryPort
import com.platform.messaging.infrastructure.persistence.document.ChannelDocument
import com.platform.messaging.infrastructure.persistence.repository.ChannelMongoRepository
import org.springframework.data.domain.PageRequest
import org.springframework.stereotype.Component

@Component
class ChannelPersistenceAdapter(
    private val repository: ChannelMongoRepository
) : ChannelRepositoryPort {

    override fun save(channel: Channel): Channel =
        repository.save(ChannelDocument.fromDomain(channel)).toDomain()

    override fun findById(id: String): Channel? =
        repository.findById(id).orElse(null)?.toDomain()

    override fun findByCompanyId(companyId: String, page: Int, size: Int): List<Channel> =
        repository.findByCompanyId(companyId, PageRequest.of(page, size)).map { it.toDomain() }

    override fun existsByCompanyIdAndName(companyId: String, name: String): Boolean =
        repository.existsByCompanyIdAndName(companyId, name)

    override fun deleteById(id: String) =
        repository.deleteById(id)
}
