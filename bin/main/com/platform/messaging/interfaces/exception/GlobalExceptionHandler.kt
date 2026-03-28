package com.platform.messaging.interfaces.exception

import com.platform.messaging.application.dto.response.ApiResponse
import com.platform.messaging.application.dto.response.ErrorDetail
import com.platform.messaging.domain.exception.*
import org.slf4j.LoggerFactory
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.validation.FieldError
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice

@RestControllerAdvice
class GlobalExceptionHandler {

    private val log = LoggerFactory.getLogger(GlobalExceptionHandler::class.java)

    @ExceptionHandler(EntityNotFoundException::class)
    fun handleNotFound(ex: EntityNotFoundException): ResponseEntity<ApiResponse<Nothing>> {
        log.debug("Not found: {}", ex.message)
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
            .body(ApiResponse.fail("NOT_FOUND", ex.message ?: "Resource not found"))
    }

    @ExceptionHandler(DuplicateEntityException::class)
    fun handleDuplicate(ex: DuplicateEntityException): ResponseEntity<ApiResponse<Nothing>> {
        log.debug("Duplicate: {}", ex.message)
        return ResponseEntity.status(HttpStatus.CONFLICT)
            .body(ApiResponse.fail("CONFLICT", ex.message ?: "Resource already exists"))
    }

    @ExceptionHandler(InvalidInstanceConfigException::class, BusinessRuleViolationException::class)
    fun handleBadRequest(ex: DomainException): ResponseEntity<ApiResponse<Nothing>> {
        log.debug("Bad request: {}", ex.message)
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
            .body(ApiResponse.fail("BAD_REQUEST", ex.message ?: "Invalid request"))
    }

    @ExceptionHandler(InstanceNotActiveException::class)
    fun handleInstanceNotActive(ex: InstanceNotActiveException): ResponseEntity<ApiResponse<Nothing>> {
        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY)
            .body(ApiResponse.fail("INSTANCE_NOT_ACTIVE", ex.message ?: "Instance is not active"))
    }

    @ExceptionHandler(UnauthorizedException::class)
    fun handleUnauthorized(ex: UnauthorizedException): ResponseEntity<ApiResponse<Nothing>> {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
            .body(ApiResponse.fail("UNAUTHORIZED", ex.message ?: "Unauthorized"))
    }

    @ExceptionHandler(MethodArgumentNotValidException::class)
    fun handleValidation(ex: MethodArgumentNotValidException): ResponseEntity<ApiResponse<Nothing>> {
        val details = ex.bindingResult.allErrors.map { error ->
            when (error) {
                is FieldError -> "${error.field}: ${error.defaultMessage}"
                else -> error.defaultMessage ?: "Validation error"
            }
        }
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
            ApiResponse(
                success = false,
                error = ErrorDetail("VALIDATION_ERROR", "Validation failed", details)
            )
        )
    }

    @ExceptionHandler(Exception::class)
    fun handleGeneric(ex: Exception): ResponseEntity<ApiResponse<Nothing>> {
        log.error("Unexpected error: {}", ex.message, ex)
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
            .body(ApiResponse.fail("INTERNAL_ERROR", "An unexpected error occurred"))
    }
}
