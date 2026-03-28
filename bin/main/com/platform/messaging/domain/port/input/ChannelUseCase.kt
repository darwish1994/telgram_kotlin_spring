package com.platform.messaging.domain.port.input

import com.platform.messaging.domain.model.Channel

interface ChannelUseCase {
    fun createChannel(channel: Channel): Channel
    fun getChannelById(id: String): Channel
    fun getChannelsByCompanyId(companyId: String, page: Int, size: Int): List<Channel>
    fun updateChannel(id: String, channel: Channel): Channel
    fun deactivateChannel(id: String): Channel
    fun deleteChannel(id: String)
}
