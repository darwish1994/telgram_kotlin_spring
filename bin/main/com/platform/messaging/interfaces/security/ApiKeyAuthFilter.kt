package com.platform.messaging.interfaces.security

import jakarta.servlet.FilterChain
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.slf4j.MDC
import org.springframework.beans.factory.annotation.Value
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.authority.SimpleGrantedAuthority
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.stereotype.Component
import org.springframework.web.filter.OncePerRequestFilter
import java.util.UUID

@Component
class ApiKeyAuthFilter(
    @Value("\${app.security.api-key}") private val validApiKey: String,
    @Value("\${app.security.api-key-header}") private val apiKeyHeader: String
) : OncePerRequestFilter() {

    override fun doFilterInternal(
        request: HttpServletRequest,
        response: HttpServletResponse,
        chain: FilterChain
    ) {
        // Attach a trace ID for structured log correlation
        val traceId = request.getHeader("X-Trace-Id") ?: UUID.randomUUID().toString()
        MDC.put("traceId", traceId)
        response.setHeader("X-Trace-Id", traceId)

        val apiKey = request.getHeader(apiKeyHeader)

        if (!apiKey.isNullOrBlank() && apiKey == validApiKey) {
            val auth = UsernamePasswordAuthenticationToken(
                "api-key-principal",
                null,
                listOf(SimpleGrantedAuthority("ROLE_API"))
            )
            SecurityContextHolder.getContext().authentication = auth
        }

        try {
            chain.doFilter(request, response)
        } finally {
            MDC.clear()
        }
    }
}
