package com.platform.messaging.application.dto.request

import com.platform.messaging.domain.model.enums.InstanceType
import io.swagger.v3.oas.annotations.media.Schema
import jakarta.validation.Valid
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Positive
import jakarta.validation.constraints.Size

@Schema(description = "Request body for creating a messaging instance")
data class CreateInstanceRequest(
    @Schema(description = "Instance name", example = "Telegram Bot #1", minLength = 2, maxLength = 100)
    @field:NotBlank(message = "Instance name is required")
    @field:Size(min = 2, max = 100, message = "Name must be 2–100 characters")
    val name: String,

    @Schema(description = "Messaging provider type", example = "TELEGRAM")
    @field:NotNull(message = "Instance type is required")
    val type: InstanceType,

    @Schema(description = "Telegram-specific configuration. Required when type is TELEGRAM.")
    @field:Valid
    val telegramConfig: TelegramConfigRequest? = null,

    @Schema(description = "Arbitrary key-value metadata")
    val metadata: Map<String, String> = emptyMap()
)

@Schema(description = "Telegram MTProto connection configuration")
data class TelegramConfigRequest(
    @Schema(description = "Telegram API ID from my.telegram.org", example = "12345678")
    @field:NotNull(message = "api_id is required")
    @field:Positive(message = "api_id must be a positive integer")
    val apiId: Int,

    @Schema(description = "Telegram API hash from my.telegram.org", example = "abc123def456...")
    @field:NotBlank(message = "api_hash is required")
    val apiHash: String,

    @Schema(description = "Phone number for user account mode (E.164 format). Mutually exclusive with botToken.", example = "+14155552671")
    val phoneNumber: String? = null,

    @Schema(description = "Bot token for bot mode. Mutually exclusive with phoneNumber.", example = "123456:ABC-DEF...")
    val botToken: String? = null,

    @Schema(description = "Base64-encoded MTProto session string for resuming an existing session")
    val sessionString: String? = null,

    @Schema(description = "Telegram datacenter ID (1–5). Defaults to 2 (Europe).", example = "2")
    val datacenter: Int = 2,

    @Schema(description = "Connect to Telegram's test DCs instead of production", example = "false")
    val useTestDc: Boolean = false
)
