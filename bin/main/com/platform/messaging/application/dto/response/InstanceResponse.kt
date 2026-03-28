package com.platform.messaging.application.dto.response

import com.platform.messaging.domain.model.Instance
import com.platform.messaging.domain.model.enums.InstanceStatus
import com.platform.messaging.domain.model.enums.InstanceType
import java.time.Instant

data class InstanceResponse(
    val id: String,
    val channelId: String,
    val companyId: String,
    val name: String,
    val type: InstanceType,
    val status: InstanceStatus,
    val telegramConfig: TelegramConfigSummary?,
    val metadata: Map<String, String>,
    val lastConnectedAt: Instant?,
    val errorMessage: String?,
    val createdAt: Instant,
    val updatedAt: Instant
) {
    companion object {
        fun from(instance: Instance) = InstanceResponse(
            id = instance.id!!,
            channelId = instance.channelId,
            companyId = instance.companyId,
            name = instance.name,
            type = instance.type,
            status = instance.status,
            telegramConfig = instance.telegramConfig?.let {
                TelegramConfigSummary(
                    apiId = it.apiId,
                    phoneNumber = it.phoneNumber?.let { p -> maskPhone(p) },
                    isBotMode = it.isBotMode(),
                    hasSession = !it.sessionString.isNullOrBlank()
                )
            },
            metadata = instance.metadata,
            lastConnectedAt = instance.lastConnectedAt,
            errorMessage = instance.errorMessage,
            createdAt = instance.createdAt,
            updatedAt = instance.updatedAt
        )

        private fun maskPhone(phone: String): String =
            if (phone.length > 5) phone.take(4) + "****" + phone.takeLast(2) else "****"
    }
}

data class TelegramConfigSummary(
    val apiId: Int,
    val phoneNumber: String?,
    val isBotMode: Boolean,
    val hasSession: Boolean
)
