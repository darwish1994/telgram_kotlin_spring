package com.platform.messaging.interfaces.rest

import com.platform.messaging.application.dto.request.CreateInstanceRequest
import com.platform.messaging.application.dto.response.ApiResponse
import com.platform.messaging.application.dto.response.InstanceResponse
import com.platform.messaging.application.dto.response.PagedResponse
import com.platform.messaging.domain.model.Instance
import com.platform.messaging.domain.model.TelegramConfig
import com.platform.messaging.domain.model.enums.InstanceType
import com.platform.messaging.domain.port.input.InstanceUseCase
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.responses.ApiResponses
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.*

@Tag(name = "Instances", description = "Manage messaging instances (e.g. Telegram bots or user accounts) within a channel")
@RestController
@RequestMapping("/v1/channels/{channelId}/instances")
class InstanceController(private val instanceUseCase: InstanceUseCase) {

    @Operation(
        summary = "Create an instance",
        description = "Creates a new messaging instance under the given channel. For `TELEGRAM` type, `telegramConfig` is required and must contain either `botToken` (bot mode) or `phoneNumber` (user account mode)."
    )
    @ApiResponses(
        io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Instance created"),
        io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Validation error or missing telegramConfig"),
        io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Channel not found"),
        io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Missing or invalid API key"),
    )
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    fun create(
        @Parameter(description = "Channel ID") @PathVariable channelId: String,
        @Parameter(description = "Company ID", required = true) @RequestParam companyId: String,
        @Valid @RequestBody request: CreateInstanceRequest
    ): ApiResponse<InstanceResponse> {
        val telegramConfig = if (request.type == InstanceType.TELEGRAM) {
            val cfg = requireNotNull(request.telegramConfig) { "telegramConfig required for TELEGRAM type" }
            TelegramConfig(
                apiId = cfg.apiId,
                apiHash = cfg.apiHash,
                phoneNumber = cfg.phoneNumber,
                botToken = cfg.botToken,
                sessionString = cfg.sessionString,
                datacenter = cfg.datacenter,
                useTestDc = cfg.useTestDc
            )
        } else null

        val instance = instanceUseCase.createInstance(
            Instance(
                channelId = channelId,
                companyId = companyId,
                name = request.name,
                type = request.type,
                telegramConfig = telegramConfig,
                metadata = request.metadata
            )
        )
        return ApiResponse.ok(InstanceResponse.from(instance))
    }

    @Operation(summary = "List instances", description = "Returns a paginated list of instances for the given channel.")
    @ApiResponses(
        io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Paginated instance list"),
        io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Missing or invalid API key"),
    )
    @GetMapping
    fun list(
        @Parameter(description = "Channel ID") @PathVariable channelId: String,
        @Parameter(description = "Page number (0-based)") @RequestParam(defaultValue = "0") page: Int,
        @Parameter(description = "Page size") @RequestParam(defaultValue = "20") size: Int
    ): ApiResponse<PagedResponse<InstanceResponse>> {
        val instances = instanceUseCase.getInstancesByChannelId(channelId, page, size)
        return ApiResponse.ok(
            PagedResponse(items = instances.map { InstanceResponse.from(it) }, page = page, size = size)
        )
    }

    @Operation(summary = "Get an instance by ID")
    @ApiResponses(
        io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Instance found"),
        io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Instance not found"),
        io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Missing or invalid API key"),
    )
    @GetMapping("/{id}")
    fun getById(
        @Parameter(description = "Channel ID") @PathVariable channelId: String,
        @Parameter(description = "Instance ID") @PathVariable id: String
    ): ApiResponse<InstanceResponse> =
        ApiResponse.ok(InstanceResponse.from(instanceUseCase.getInstanceById(id)))

    @Operation(
        summary = "Connect an instance",
        description = "Initiates the connection to the messaging provider. For Telegram, this triggers the MTProto handshake."
    )
    @ApiResponses(
        io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Connection initiated"),
        io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Instance not found"),
        io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Missing or invalid API key"),
    )
    @PostMapping("/{id}/connect")
    fun connect(
        @Parameter(description = "Channel ID") @PathVariable channelId: String,
        @Parameter(description = "Instance ID") @PathVariable id: String
    ): ApiResponse<InstanceResponse> =
        ApiResponse.ok(InstanceResponse.from(instanceUseCase.connectInstance(id)))

    @Operation(summary = "Disconnect an instance", description = "Gracefully disconnects the instance from the messaging provider.")
    @ApiResponses(
        io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Instance disconnected"),
        io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Instance not found"),
        io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Missing or invalid API key"),
    )
    @PostMapping("/{id}/disconnect")
    fun disconnect(
        @Parameter(description = "Channel ID") @PathVariable channelId: String,
        @Parameter(description = "Instance ID") @PathVariable id: String
    ): ApiResponse<InstanceResponse> =
        ApiResponse.ok(InstanceResponse.from(instanceUseCase.disconnectInstance(id)))

    @Operation(summary = "Delete an instance")
    @ApiResponses(
        io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "204", description = "Instance deleted"),
        io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Instance not found"),
        io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Missing or invalid API key"),
    )
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun delete(
        @Parameter(description = "Channel ID") @PathVariable channelId: String,
        @Parameter(description = "Instance ID") @PathVariable id: String
    ) = instanceUseCase.deleteInstance(id)
}
