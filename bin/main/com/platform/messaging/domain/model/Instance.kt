package com.platform.messaging.domain.model

import com.platform.messaging.domain.model.enums.InstanceStatus
import com.platform.messaging.domain.model.enums.InstanceType
import java.time.Instant

data class Instance(
    val id: String? = null,
    val channelId: String,
    val companyId: String,
    val name: String,
    val type: InstanceType,
    val status: InstanceStatus = InstanceStatus.INACTIVE,
    val telegramConfig: TelegramConfig? = null,   // populated when type == TELEGRAM
    val metadata: Map<String, String> = emptyMap(),
    val lastConnectedAt: Instant? = null,
    val errorMessage: String? = null,
    val createdAt: Instant = Instant.now(),
    val updatedAt: Instant = Instant.now()
) {
    fun telegramConfig(): TelegramConfig =
        telegramConfig ?: error("Instance $id is not a Telegram instance or config is missing")
}
