package com.mpaz.backend.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    private static final String ESQUEMA_JWT = "bearerAuth";

    @Bean
    public OpenAPI mpazOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("MPAZ PsicoEvalúa API")
                        .version("1.0.0")
                        .description("""
                                Backend del MVP académico MPAZ PsicoEvalúa.
                                Usa solo datos ficticios. No emite diagnósticos ni recomendaciones clínicas.
                                Para probar: inicia sesión con psic.demo / demo1234 y usa el botón Authorize.
                                """)
                        .contact(new Contact().name("Proyecto MPAZ · DSY1105")))
                .components(new Components()
                        .addSecuritySchemes(ESQUEMA_JWT, new SecurityScheme()
                                .name(ESQUEMA_JWT)
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")))
                .addSecurityItem(new SecurityRequirement().addList(ESQUEMA_JWT));
    }
}
