package com.stageflow.config;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.security.SecurityRequirement;
@Configuration
@Profile("dev-ssr")
public class OpenApiConfig {
    @Bean public OpenAPI stageFlowApi() {
        return new OpenAPI().info(new Info().title("StageFlow API")
                .version("0.1.0-provisoire")
                .description("Contrats métier provisoires : réponses 503 tant que l'adaptateur n'est pas raccordé."))
            .components(new Components().addSecuritySchemes("bearerAuth",
                new SecurityScheme().type(SecurityScheme.Type.HTTP).scheme("bearer").bearerFormat("JWT")))
            .addSecurityItem(new SecurityRequirement().addList("bearerAuth"));
    }
}
