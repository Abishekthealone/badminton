package com.badminton.winzz.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;


@Configuration
public class SwaggerConfig {

    // Must match the name used in addSecurityItem(...) below
    private static final String BEARER_SCHEME = "bearerAuth";

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Winzz - Badminton Tournament API")
                        .version("1.0")
                        .description("""
                                Backend for creating badminton tournaments, building teams,
                                running a round-robin schedule, entering scores and viewing standings.

                                **Tournament lifecycle:** PLANNED -> TEAMS_CONFIRMED -> IN_PROGRESS -> COMPLETED

                                **Auth:** call `POST /auth/token`, then click **Authorize** and paste the `accessToken`.
                                Access tokens expire after 15 minutes; use `POST /auth/refresh` to get a new one.

                                **Errors:** business errors return `{"error": "message"}` with
                                404 (not found), 409 (conflict) or 422 (business rule broken).
                                """))
                .servers(List.of(new Server().url("http://localhost:8080").description("Local")))
                // Tells Swagger UI HOW to send the token: header "Authorization: Bearer <token>"
                .components(new Components()
                        .addSecuritySchemes(BEARER_SCHEME, new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")
                                .description("Paste the accessToken from POST /auth/token")))
                // Applies the token to EVERY endpoint by default.
                // Public endpoints opt out with @SecurityRequirements (empty) in their controller.
                .addSecurityItem(new SecurityRequirement().addList(BEARER_SCHEME));
    }
}
