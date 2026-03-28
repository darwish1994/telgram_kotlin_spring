package com.platform.messaging.interfaces.rest

import com.platform.messaging.application.dto.request.SendMessageRequest
import com.platform.messaging.application.dto.response.ApiResponse
import com.platform.messaging.application.dto.response.MessageResponse
import com.platform.messaging.application.dto.response.PagedResponse
import com.platform.messaging.domain.model.Message
import com.platform.messaging.domain.model.MessageContent
import com.platform.messaging.domain.model.enums.MessageDirection
import com.platform.messaging.domain.port.input.InstanceUseCase
import com.platform.messaging.domain.port.input.MessageUseCase
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.responses.ApiResponses
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.*
import java.time.Instant

@Tag(name = "Messages", description = "Send and retrieve messages")
@RestController
@RequestMapping("/v1/messages")
class MessageController(
    private val messageUseCase: MessageUseCase,
    private val instanceUseCase: InstanceUseCase
) {

    @Operation(
        summary = "Send a message",
        description = "Queues a message for delivery via the specified instance. Returns `202 Accepted` immediately; delivery is asynchronous."
    )
    @ApiResponses(
        io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "202", description = "Message accepted and queued"),
        io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Validation error"),
        io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Instance not found"),
        io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Missing or invalid API key"),
    )
    @PostMapping
    @ResponseStatus(HttpStatus.ACCEPTED)
    fun send(
        @Valid @RequestBody request: SendMessageRequest
    ): ApiResponse<MessageResponse> {
        val instance = instanceUseCase.getInstanceById(request.instanceId)

        val message = Message(
            instanceId = request.instanceId,
            channelId = instance.channelId,
            companyId = instance.companyId,
            direction = MessageDirection.OUTBOUND,
            recipientId = request.recipientId,
            content = MessageContent(
                type = request.content.type,
                text = request.content.text,
                caption = request.content.caption,
                mediaUrl = request.content.mediaUrl,
                mediaFileName = request.content.mediaFileName,
                mediaMimeType = request.content.mediaMimeType,
                replyToMessageId = request.content.replyToMessageId,
                extra = request.content.extra
            ),
            scheduledAt = request.scheduledAt?.let { Instant.parse(it) },
            metadata = request.metadata
        )

        val queued = messageUseCase.sendMessage(message)
        return ApiResponse.ok(MessageResponse.from(queued))
    }

    @Operation(summary = "Get a message by ID")
    @ApiResponses(
        io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Message found"),
        io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Message not found"),
        io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Missing or invalid API key"),
    )
    @GetMapping("/{id}")
    fun getById(
        @Parameter(description = "Message ID") @PathVariable id: String
    ): ApiResponse<MessageResponse> =
        ApiResponse.ok(MessageResponse.from(messageUseCase.getMessageById(id)))

    @Operation(summary = "List messages by instance", description = "Returns a paginated list of messages for the given instance.")
    @ApiResponses(
        io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Paginated message list"),
        io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Missing or invalid API key"),
    )
    @GetMapping
    fun listByInstance(
        @Parameter(description = "Instance ID", required = true) @RequestParam instanceId: String,
        @Parameter(description = "Page number (0-based)") @RequestParam(defaultValue = "0") page: Int,
        @Parameter(description = "Page size") @RequestParam(defaultValue = "20") size: Int
    ): ApiResponse<PagedResponse<MessageResponse>> {
        val messages = messageUseCase.getMessagesByInstanceId(instanceId, page, size)
        return ApiResponse.ok(
            PagedResponse(items = messages.map { MessageResponse.from(it) }, page = page, size = size)
        )
    }

    @Operation(summary = "List messages by company", description = "Returns a paginated list of all messages belonging to the given company.")
    @ApiResponses(
        io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Paginated message list"),
        io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Missing or invalid API key"),
    )
    @GetMapping("/company/{companyId}")
    fun listByCompany(
        @Parameter(description = "Company ID") @PathVariable companyId: String,
        @Parameter(description = "Page number (0-based)") @RequestParam(defaultValue = "0") page: Int,
        @Parameter(description = "Page size") @RequestParam(defaultValue = "20") size: Int
    ): ApiResponse<PagedResponse<MessageResponse>> {
        val messages = messageUseCase.getMessagesByCompanyId(companyId, page, size)
        return ApiResponse.ok(
            PagedResponse(items = messages.map { MessageResponse.from(it) }, page = page, size = size)
        )
    }
}
