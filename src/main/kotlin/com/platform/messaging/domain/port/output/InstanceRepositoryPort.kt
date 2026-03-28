package com.platform.messaging.domain.port.output

import com.platform.messaging.domain.model.Instance
import com.platform.messaging.domain.model.enums.InstanceStatus

interface InstanceRepositoryPort {
    fun save(instance: Instance): Instance
    fun findById(id: String): Instance?
    fun findByChannelId(channelId: String, page: Int, size: Int): List<Instance>
    fun findByCompanyId(companyId: String, page: Int, size: Int): List<Instance>
    fun findActiveByCompanyId(companyId: String): List<Instance>
    fun updateStatus(id: String, status: InstanceStatus, errorMessage: String?): Instance?
    fun deleteById(id: String)
}
