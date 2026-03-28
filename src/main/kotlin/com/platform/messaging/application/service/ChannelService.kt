package com.platform.messaging.application.service

import com.platform.messaging.domain.exception.DuplicateEntityException
import com.platform.messaging.domain.exception.EntityNotFoundException
import com.platform.messaging.domain.model.Channel
import com.platform.messaging.domain.port.input.ChannelUseCase
import com.platform.messaging.domain.port.output.ChannelRepositoryPort
import com.platform.messaging.domain.port.output.CompanyRepositoryPort
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import java.time.Instant

@Service
class ChannelService(
    private val channelRepository: ChannelRepositoryPort,
    private val companyRepository: CompanyRepositoryPort
) : ChannelUseCase {

    private val log = LoggerFactory.getLogger(ChannelService::class.java)

    override fun createChannel(channel: Channel): Channel {
        companyRepository.findById(channel.companyId)
            ?: throw EntityNotFoundException("Company", channel.companyId)

        if (channelRepository.existsByCompanyIdAndName(channel.companyId, channel.name)) {
            throw DuplicateEntityException("Channel", "name", channel.name)
        }

        val toSave = channel.copy(createdAt = Instant.now(), updatedAt = Instant.now())
        return channelRepository.save(toSave).also {
            log.info("Created channel id={} companyId={}", it.id, it.companyId)
        }
    }

    override fun getChannelById(id: String): Channel =
        channelRepository.findById(id) ?: throw EntityNotFoundException("Channel", id)

    override fun getChannelsByCompanyId(companyId: String, page: Int, size: Int): List<Channel> =
        channelRepository.findByCompanyId(companyId, page, size)

    override fun updateChannel(id: String, channel: Channel): Channel {
        val existing = getChannelById(id)
        val updated = existing.copy(
            name = channel.name,
            description = channel.description,
            metadata = channel.metadata,
            updatedAt = Instant.now()
        )
        return channelRepository.save(updated).also {
            log.info("Updated channel id={}", id)
        }
    }

    override fun deactivateChannel(id: String): Channel {
        val existing = getChannelById(id)
        val updated = existing.copy(active = false, updatedAt = Instant.now())
        return channelRepository.save(updated).also {
            log.info("Deactivated channel id={}", id)
        }
    }

    override fun deleteChannel(id: String) {
        getChannelById(id) // ensure exists
        channelRepository.deleteById(id)
        log.info("Deleted channel id={}", id)
    }
}
