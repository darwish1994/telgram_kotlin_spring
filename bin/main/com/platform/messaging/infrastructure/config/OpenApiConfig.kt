package com.platform.messaging.infrastructure.config

import io.swagger.v3.oas.models.Components
import io.swagger.v3.oas.models.OpenAPI
import io.swagger.v3.oas.models.info.Contact
import io.swagger.v3.oas.models.info.Info
import io.swagger.v3.oas.models.security.SecurityRequirement
import io.swagger.v3.oas.models.security.SecurityScheme
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class OpenApiConfig {

    @Bean
    fun openApi(): OpenAPI = OpenAPI()
        .info(
            Info()
                .title("Messaging Platform API")
                .description(
                    """
                    Multi-channel messaging platform for managing companies, channels, instances, and messages.

                    ## Authentication
                    All `/v1/**` endpoints require an API key passed in the `X-API-Key` header.
                    Obtain your API key by creating a company — the `apiKey` field in the response is your key.
                    """.trimIndent()
                )
                .version("1.0.0")
                .contact(Contact().name("Platform Team"))
        )
        .components(
            Components().addSecuritySchemes(
                "ApiKeyAuth",
                SecurityScheme()
                    .type(SecurityScheme.Type.APIKEY)
                    .`in`(SecurityScheme.In.HEADER)
                    .name("X-API-Key")
                    .description("API key issued per company. Pass the value of the `apiKey` field from the company response.")
            )
        )
        .addSecurityItem(SecurityRequirement().addList("ApiKeyAuth"))
}
