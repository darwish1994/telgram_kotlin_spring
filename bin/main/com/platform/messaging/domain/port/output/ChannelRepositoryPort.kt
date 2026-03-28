package com.platform.messaging.domain.port.output

import com.platform.messaging.domain.model.Channel

interface ChannelRepositoryPort {
    fun save(channel: Channel): Channel
    fun findById(id: String): Channel?
    fun findByCompanyId(companyId: String, page: Int, size: Int): List<Channel>
    fun existsByCompanyIdAndName(companyId: String, name: String): Boolean
    fun deleteById(id: String)
}
