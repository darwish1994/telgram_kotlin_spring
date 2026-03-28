package com.platform.messaging.application.dto.request

import io.swagger.v3.oas.annotations.media.Schema
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size

@Schema(description = "Request body for creating or updating a channel")
data class CreateChannelRequest(
    @Schema(description = "Channel name", example = "Support", minLength = 2, maxLength = 100)
    @field:NotBlank(message = "Channel name is required")
    @field:Size(min = 2, max = 100, message = "Name must be 2–100 characters")
    val name: String,

    @Schema(description = "Optional channel description", example = "Customer support channel")
    val description: String? = null,

    @Schema(description = "Arbitrary key-value metadata")
    val metadata: Map<String, String> = emptyMap()
)
