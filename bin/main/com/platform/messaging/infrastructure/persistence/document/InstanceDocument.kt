package com.platform.messaging.infrastructure.persistence.document

import com.platform.messaging.domain.model.Instance
import com.platform.messaging.domain.model.TelegramConfig
import com.platform.messaging.domain.model.enums.InstanceStatus
import com.platform.messaging.domain.model.enums.InstanceType
import org.springframework.data.annotation.Id
import org.springframework.data.annotation.Version
import org.springframework.data.mongodb.core.index.Indexed
import org.springframework.data.mongodb.core.mapping.Document
import java.time.Instant

@Document(collection = "instances")
data class InstanceDocument(
    @Id val id: String? = null,
    @Indexed val channelId: String,
    @Indexed val companyId: String,
    val name: String,
    val type: InstanceType,
    val status: InstanceStatus = InstanceStatus.INACTIVE,
    val telegramConfig: TelegramConfigEmbedded? = null,
    val metadata: Map<String, String> = emptyMap(),
    val lastConnectedAt: Instant? = null,
    val errorMessage: String? = null,
    val createdAt: Instant = Instant.now(),
    val updatedAt: Instant = Instant.now(),
    @Version val version: Long? = null
) {
    fun toDomain() = Instance(
        id = id,
        channelId = channelId,
        companyId = companyId,
        name = name,
        type = type,
        status = status,
        telegramConfig = telegramConfig?.toDomain(),
        metadata = metadata,
        lastConnectedAt = lastConnectedAt,
        errorMessage = errorMessage,
        createdAt = createdAt,
        updatedAt = updatedAt
    )

    companion object {
        fun fromDomain(instance: Instance) = InstanceDocument(
            id = instance.id,
            channelId = instance.channelId,
            companyId = instance.companyId,
            name = instance.name,
            type = instance.type,
            status = instance.status,
            telegramConfig = instance.telegramConfig?.let { TelegramConfigEmbedded.fromDomain(it) },
            metadata = instance.metadata,
            lastConnectedAt = instance.lastConnectedAt,
            errorMessage = instance.errorMessage,
            createdAt = instance.createdAt,
            updatedAt = instance.updatedAt
        )
    }
}

data class TelegramConfigEmbedded(
    val apiId: Int,
    val apiHash: String,
    val phoneNumber: String? = null,
    val botToken: String? = null,
    val sessionString: String? = null,
    val datacenter: Int = 2,
    val useTestDc: Boolean = false
) {
    fun toDomain() = TelegramConfig(
        apiId = apiId,
        apiHash = apiHash,
        phoneNumber = phoneNumber,
        botToken = botToken,
        sessionString = sessionString,
        datacenter = datacenter,
        useTestDc = useTestDc
    )

    companion object {
        fun fromDomain(config: TelegramConfig) = TelegramConfigEmbedded(
            apiId = config.apiId,
            apiHash = config.apiHash,
            phoneNumber = config.phoneNumber,
            botToken = config.botToken,
            sessionString = config.sessionString,
            datacenter = config.datacenter,
            useTestDc = config.useTestDc
        )
    }
}
