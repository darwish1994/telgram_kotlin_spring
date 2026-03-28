package com.platform.messaging.application.service

import com.platform.messaging.domain.exception.EntityNotFoundException
import com.platform.messaging.domain.exception.InstanceNotActiveException
import com.platform.messaging.domain.exception.InvalidInstanceConfigException
import com.platform.messaging.domain.model.Instance
import com.platform.messaging.domain.model.enums.InstanceStatus
import com.platform.messaging.domain.model.enums.InstanceType
import com.platform.messaging.domain.port.input.InstanceUseCase
import com.platform.messaging.domain.port.output.ChannelRepositoryPort
import com.platform.messaging.domain.port.output.InstanceRepositoryPort
import com.platform.messaging.domain.port.output.MessagingClientPort
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import java.time.Instant

@Service
class InstanceService(
    private val instanceRepository: InstanceRepositoryPort,
    private val channelRepository: ChannelRepositoryPort,
    private val messagingClient: MessagingClientPort
) : InstanceUseCase {

    private val log = LoggerFactory.getLogger(InstanceService::class.java)

    override fun createInstance(instance: Instance): Instance {
        channelRepository.findById(instance.channelId)
            ?: throw EntityNotFoundException("Channel", instance.channelId)

        validateInstanceConfig(instance)

        val toSave = instance.copy(
            status = InstanceStatus.INACTIVE,
            createdAt = Instant.now(),
            updatedAt = Instant.now()
        )
        return instanceRepository.save(toSave).also {
            log.info("Created instance id={} type={} channelId={}", it.id, it.type, it.channelId)
        }
    }

    override fun getInstanceById(id: String): Instance =
        instanceRepository.findById(id) ?: throw EntityNotFoundException("Instance", id)

    override fun getInstancesByChannelId(channelId: String, page: Int, size: Int): List<Instance> =
        instanceRepository.findByChannelId(channelId, page, size)

    override fun getInstancesByCompanyId(companyId: String, page: Int, size: Int): List<Instance> =
        instanceRepository.findByCompanyId(companyId, page, size)

    override fun updateInstance(id: String, instance: Instance): Instance {
        val existing = getInstanceById(id)
        validateInstanceConfig(instance)
        val updated = existing.copy(
            name = instance.name,
            telegramConfig = instance.telegramConfig,
            metadata = instance.metadata,
            updatedAt = Instant.now()
        )
        return instanceRepository.save(updated).also {
            log.info("Updated instance id={}", id)
        }
    }

    override fun updateInstanceStatus(id: String, status: InstanceStatus, errorMessage: String?): Instance {
        return instanceRepository.updateStatus(id, status, errorMessage)
            ?: throw EntityNotFoundException("Instance", id)
    }

    override fun connectInstance(id: String): Instance {
        val instance = getInstanceById(id)
        log.info("Connecting instance id={} type={}", id, instance.type)

        instanceRepository.updateStatus(id, InstanceStatus.CONNECTING, null)

        return try {
            when (messagingClient.connect(instance)) {
                is com.platform.messaging.domain.port.output.ConnectResult.Success -> {
                    val updated = instanceRepository.updateStatus(id, InstanceStatus.ACTIVE, null)
                        ?: throw EntityNotFoundException("Instance", id)
                    // Start update listener after successful connection
                    messagingClient.startUpdateListener(updated) { /* handled by TelegramUpdateListener */ }
                    log.info("Instance id={} connected successfully", id)
                    updated
                }
                is com.platform.messaging.domain.port.output.ConnectResult.NeedsPhoneCode -> {
                    instanceRepository.updateStatus(id, InstanceStatus.CONNECTING, "Waiting for phone code")
                        ?: throw EntityNotFoundException("Instance", id)
                }
                is com.platform.messaging.domain.port.output.ConnectResult.NeedsPassword -> {
                    instanceRepository.updateStatus(id, InstanceStatus.CONNECTING, "Waiting for 2FA password")
                        ?: throw EntityNotFoundException("Instance", id)
                }
                is com.platform.messaging.domain.port.output.ConnectResult.Failure -> {
                    val result = instanceRepository.updateStatus(id, InstanceStatus.ERROR, "Connection failed")
                        ?: throw EntityNotFoundException("Instance", id)
                    result
                }
            }
        } catch (ex: Exception) {
            log.error("Failed to connect instance id={}", id, ex)
            instanceRepository.updateStatus(id, InstanceStatus.ERROR, ex.message)
                ?: throw EntityNotFoundException("Instance", id)
        }
    }

    override fun disconnectInstance(id: String): Instance {
        val instance = getInstanceById(id)
        messagingClient.stopUpdateListener(id)
        messagingClient.disconnect(instance)
        return instanceRepository.updateStatus(id, InstanceStatus.INACTIVE, null)
            ?: throw EntityNotFoundException("Instance", id)
    }

    override fun deleteInstance(id: String) {
        val instance = getInstanceById(id)
        if (instance.status == InstanceStatus.ACTIVE) {
            messagingClient.stopUpdateListener(id)
            messagingClient.disconnect(instance)
        }
        instanceRepository.deleteById(id)
        log.info("Deleted instance id={}", id)
    }

    private fun validateInstanceConfig(instance: Instance) {
        when (instance.type) {
            InstanceType.TELEGRAM -> {
                val config = instance.telegramConfig
                    ?: throw InvalidInstanceConfigException("Telegram instance requires telegramConfig")
                if (config.apiId <= 0) throw InvalidInstanceConfigException("apiId must be positive")
                if (config.apiHash.isBlank()) throw InvalidInstanceConfigException("apiHash is required")
                if (config.phoneNumber == null && config.botToken == null)
                    throw InvalidInstanceConfigException("Telegram requires either phoneNumber or botToken")
            }
            else -> {
                // Future instance types validate here
            }
        }
    }
}
