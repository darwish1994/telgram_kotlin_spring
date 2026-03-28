package com.platform.messaging.interfaces.rest

import com.platform.messaging.application.dto.request.CreateCompanyRequest
import com.platform.messaging.application.dto.response.ApiResponse
import com.platform.messaging.application.dto.response.CompanyResponse
import com.platform.messaging.application.dto.response.PagedResponse
import com.platform.messaging.domain.model.Company
import com.platform.messaging.domain.port.input.CompanyUseCase
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.responses.ApiResponses
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.*

@Tag(name = "Companies", description = "Manage companies and their API keys")
@RestController
@RequestMapping("/v1/companies")
class CompanyController(private val companyUseCase: CompanyUseCase) {

    @Operation(summary = "Create a company", description = "Creates a new company and generates an API key for it.")
    @ApiResponses(
        io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Company created"),
        io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Validation error"),
        io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Missing or invalid API key"),
    )
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    fun create(@Valid @RequestBody request: CreateCompanyRequest): ApiResponse<CompanyResponse> {
        val company = companyUseCase.createCompany(
            Company(name = request.name, email = request.email, apiKey = "", metadata = request.metadata)
        )
        return ApiResponse.ok(CompanyResponse.from(company))
    }

    @Operation(summary = "Get a company by ID")
    @ApiResponses(
        io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Company found"),
        io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Company not found"),
        io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Missing or invalid API key"),
    )
    @GetMapping("/{id}")
    fun getById(
        @Parameter(description = "Company ID") @PathVariable id: String
    ): ApiResponse<CompanyResponse> {
        val company = companyUseCase.getCompanyById(id)
        return ApiResponse.ok(CompanyResponse.from(company))
    }

    @Operation(summary = "List companies", description = "Returns a paginated list of all companies.")
    @ApiResponses(
        io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Paginated company list"),
        io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Missing or invalid API key"),
    )
    @GetMapping
    fun list(
        @Parameter(description = "Page number (0-based)") @RequestParam(defaultValue = "0") page: Int,
        @Parameter(description = "Page size") @RequestParam(defaultValue = "20") size: Int
    ): ApiResponse<PagedResponse<CompanyResponse>> {
        val companies = companyUseCase.listCompanies(page, size)
        return ApiResponse.ok(
            PagedResponse(items = companies.map { CompanyResponse.from(it) }, page = page, size = size)
        )
    }

    @Operation(summary = "Update a company")
    @ApiResponses(
        io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Company updated"),
        io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Validation error"),
        io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Company not found"),
        io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Missing or invalid API key"),
    )
    @PutMapping("/{id}")
    fun update(
        @Parameter(description = "Company ID") @PathVariable id: String,
        @Valid @RequestBody request: CreateCompanyRequest
    ): ApiResponse<CompanyResponse> {
        val updated = companyUseCase.updateCompany(
            id,
            Company(name = request.name, email = request.email, apiKey = "", metadata = request.metadata)
        )
        return ApiResponse.ok(CompanyResponse.from(updated))
    }

    @Operation(summary = "Deactivate a company", description = "Soft-deletes the company by setting its active flag to false.")
    @ApiResponses(
        io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Company deactivated"),
        io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Company not found"),
        io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Missing or invalid API key"),
    )
    @DeleteMapping("/{id}")
    fun deactivate(
        @Parameter(description = "Company ID") @PathVariable id: String
    ): ApiResponse<CompanyResponse> {
        val deactivated = companyUseCase.deactivateCompany(id)
        return ApiResponse.ok(CompanyResponse.from(deactivated))
    }

    @Operation(summary = "Regenerate API key", description = "Issues a new API key for the company. The old key is immediately invalidated.")
    @ApiResponses(
        io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "New API key generated"),
        io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Company not found"),
        io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Missing or invalid API key"),
    )
    @PostMapping("/{id}/regenerate-key")
    fun regenerateApiKey(
        @Parameter(description = "Company ID") @PathVariable id: String
    ): ApiResponse<CompanyResponse> {
        val updated = companyUseCase.regenerateApiKey(id)
        return ApiResponse.ok(CompanyResponse.from(updated))
    }
}
