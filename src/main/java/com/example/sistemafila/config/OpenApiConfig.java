package com.example.sistemafila.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI apiInfo() {
        return new OpenAPI()
                .info(new Info()
                        .title("Sistema de Fila de Espera")
                        .description("API para gestão de filas com prioridades, histórico e métricas")
                        .version("1.0.0"));
    }
}
