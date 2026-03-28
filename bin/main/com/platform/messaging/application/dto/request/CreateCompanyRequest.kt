package com.platform.messaging.application.dto.request

import io.swagger.v3.oas.annotations.media.Schema
import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size

@Schema(description = "Request body for creating or updating a company")
data class CreateCompanyRequest(
    @Schema(description = "Company name", example = "Acme Corp", minLength = 2, maxLength = 100)
    @field:NotBlank(message = "Company name is required")
    @field:Size(min = 2, max = 100, message = "Name must be 2–100 characters")
    val name: String,

    @Schema(description = "Company contact email", example = "admin@acme.com")
    @field:NotBlank(message = "Email is required")
    @field:Email(message = "Must be a valid email address")
    val email: String,

    @Schema(description = "Arbitrary key-value metadata", example = "{\"region\": \"us-east-1\"}")
    val metadata: Map<String, String> = emptyMap()
)
