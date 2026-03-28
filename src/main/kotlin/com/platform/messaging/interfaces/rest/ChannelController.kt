package com.platform.messaging.interfaces.rest

import com.platform.messaging.application.dto.request.CreateChannelRequest
import com.platform.messaging.application.dto.response.ApiResponse
import com.platform.messaging.application.dto.response.ChannelResponse
import com.platform.messaging.application.dto.response.PagedResponse
import com.platform.messaging.domain.model.Channel
import com.platform.messaging.domain.port.input.ChannelUseCase
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.responses.ApiResponses
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.*

@Tag(name = "Channels", description = "Manage channels within a company")
@RestController
@RequestMapping("/v1/companies/{companyId}/channels")
class ChannelController(private val channelUseCase: ChannelUseCase) {

    @Operation(summary = "Create a channel", description = "Creates a new channel under the specified company.")
    @ApiResponses(
        io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Channel created"),
        io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Validation error"),
        io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Company not found"),
        io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Missing or invalid API key"),
    )
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    fun create(
        @Parameter(description = "Company ID") @PathVariable companyId: String,
        @Valid @RequestBody request: CreateChannelRequest
    ): ApiResponse<ChannelResponse> {
        val channel = channelUseCase.createChannel(
            Channel(
                companyId = companyId,
                name = request.name,
                description = request.description,
                metadata = request.metadata
            )
        )
        return ApiResponse.ok(ChannelResponse.from(channel))
    }

    @Operation(summary = "List channels", description = "Returns a paginated list of channels for the given company.")
    @ApiResponses(
        io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Paginated channel list"),
        io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Missing or invalid API key"),
    )
    @GetMapping
    fun list(
        @Parameter(description = "Company ID") @PathVariable companyId: String,
        @Parameter(description = "Page number (0-based)") @RequestParam(defaultValue = "0") page: Int,
        @Parameter(description = "Page size") @RequestParam(defaultValue = "20") size: Int
    ): ApiResponse<PagedResponse<ChannelResponse>> {
        val channels = channelUseCase.getChannelsByCompanyId(companyId, page, size)
        return ApiResponse.ok(
            PagedResponse(items = channels.map { ChannelResponse.from(it) }, page = page, size = size)
        )
    }

    @Operation(summary = "Get a channel by ID")
    @ApiResponses(
        io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Channel found"),
        io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Channel not found"),
        io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Missing or invalid API key"),
    )
    @GetMapping("/{id}")
    fun getById(
        @Parameter(description = "Company ID") @PathVariable companyId: String,
        @Parameter(description = "Channel ID") @PathVariable id: String
    ): ApiResponse<ChannelResponse> =
        ApiResponse.ok(ChannelResponse.from(channelUseCase.getChannelById(id)))

    @Operation(summary = "Update a channel")
    @ApiResponses(
        io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Channel updated"),
        io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Validation error"),
        io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Channel not found"),
        io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Missing or invalid API key"),
    )
    @PutMapping("/{id}")
    fun update(
        @Parameter(description = "Company ID") @PathVariable companyId: String,
        @Parameter(description = "Channel ID") @PathVariable id: String,
        @Valid @RequestBody request: CreateChannelRequest
    ): ApiResponse<ChannelResponse> {
        val updated = channelUseCase.updateChannel(
            id,
            Channel(companyId = companyId, name = request.name, description = request.description, metadata = request.metadata)
        )
        return ApiResponse.ok(ChannelResponse.from(updated))
    }

    @Operation(summary = "Delete a channel")
    @ApiResponses(
        io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "204", description = "Channel deleted"),
        io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Channel not found"),
        io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Missing or invalid API key"),
    )
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun delete(
        @Parameter(description = "Company ID") @PathVariable companyId: String,
        @Parameter(description = "Channel ID") @PathVariable id: String
    ) = channelUseCase.deleteChannel(id)
}
