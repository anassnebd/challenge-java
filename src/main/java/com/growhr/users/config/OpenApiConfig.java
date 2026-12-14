package com.growhr.users.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(info = @Info(
		title = "Users API",
		version = "1.0.0",
		description = "Génération d'utilisateurs, import en base H2, authentification JWT et consultation de profil."
))
@SecurityScheme(
		name = "bearerAuth",
		type = SecuritySchemeType.HTTP,
		scheme = "bearer",
		bearerFormat = "JWT",
		description = "Jeton retourné par POST /api/auth. Coller uniquement la valeur du jeton."
)
public class OpenApiConfig {
}
