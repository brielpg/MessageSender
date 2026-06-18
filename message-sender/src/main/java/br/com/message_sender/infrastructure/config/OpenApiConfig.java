package br.com.message_sender.infrastructure.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        SecurityScheme securityScheme = new SecurityScheme()
                .type(SecurityScheme.Type.APIKEY)
                .in(SecurityScheme.In.HEADER)
                .name("X-API-Key")
                .description("API key for authentication");

        SecurityRequirement securityRequirement = new SecurityRequirement()
                .addList("X-API-Key");

        return new OpenAPI()
                .info(new Info()
                        .title("MessageSender API")
                        .description("Client management API for MessageSender platform")
                        .version("1.0.0"))
                .addSecurityItem(securityRequirement)
                .schemaRequirement("X-API-Key", securityScheme);
    }
}
