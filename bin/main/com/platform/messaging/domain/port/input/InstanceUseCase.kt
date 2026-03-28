package com.platform.messaging.domain.port.input

import com.platform.messaging.domain.model.Instance
import com.platform.messaging.domain.model.enums.InstanceStatus

interface InstanceUseCase {
    fun createInstance(instance: Instance): Instance
    fun getInstanceById(id: String): Instance
    fun getInstancesByChannelId(channelId: String, page: Int, size: Int): List<Instance>
    fun getInstancesByCompanyId(companyId: String, page: Int, size: Int): List<Instance>
    fun updateInstance(id: String, instance: Instance): Instance
    fun updateInstanceStatus(id: String, status: InstanceStatus, errorMessage: String? = null): Instance
    fun connectInstance(id: String): Instance
    fun disconnectInstance(id: String): Instance
    fun deleteInstance(id: String)
}
