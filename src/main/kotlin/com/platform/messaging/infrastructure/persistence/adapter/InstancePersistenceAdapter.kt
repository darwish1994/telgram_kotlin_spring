package com.platform.messaging.infrastructure.persistence.adapter

import com.platform.messaging.domain.model.Instance
import com.platform.messaging.domain.model.enums.InstanceStatus
import com.platform.messaging.domain.port.output.InstanceRepositoryPort
import com.platform.messaging.infrastructure.persistence.document.InstanceDocument
import com.platform.messaging.infrastructure.persistence.repository.InstanceMongoRepository
import org.springframework.data.domain.PageRequest
import org.springframework.data.mongodb.core.MongoTemplate
import org.springframework.data.mongodb.core.query.Criteria
import org.springframework.data.mongodb.core.query.Query
import org.springframework.data.mongodb.core.query.Update
import org.springframework.stereotype.Component
import java.time.Instant

@Component
class InstancePersistenceAdapter(
    private val repository: InstanceMongoRepository,
    private val mongoTemplate: MongoTemplate
) : InstanceRepositoryPort {

    override fun save(instance: Instance): Instance =
        repository.save(InstanceDocument.fromDomain(instance)).toDomain()

    override fun findById(id: String): Instance? =
        repository.findById(id).orElse(null)?.toDomain()

    override fun findByChannelId(channelId: String, page: Int, size: Int): List<Instance> =
        repository.findByChannelId(channelId, PageRequest.of(page, size)).map { it.toDomain() }

    override fun findByCompanyId(companyId: String, page: Int, size: Int): List<Instance> =
        repository.findByCompanyId(companyId, PageRequest.of(page, size)).map { it.toDomain() }

    override fun findActiveByCompanyId(companyId: String): List<Instance> =
        repository.findByCompanyIdAndStatus(companyId, InstanceStatus.ACTIVE).map { it.toDomain() }

    override fun updateStatus(id: String, status: InstanceStatus, errorMessage: String?): Instance? {
        val query = Query.query(Criteria.where("_id").`is`(id))
        val update = Update()
            .set("status", status)
            .set("errorMessage", errorMessage)
            .set("updatedAt", Instant.now())

        if (status == InstanceStatus.ACTIVE) {
            update.set("lastConnectedAt", Instant.now())
        }

        mongoTemplate.updateFirst(query, update, InstanceDocument::class.java)
        return findById(id)
    }

    override fun deleteById(id: String) =
        repository.deleteById(id)
}
