package com.example.backend.infrastructure.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("API de Benefícios")
                        .version("1.0.0")
                        .description("API REST para gerenciamento de benefícios e transferências entre contas.\n\n" +
                                "Esta API fornece endpoints para:\n" +
                                "- Criar novos benefícios\n" +
                                "- Consultar benefícios existentes\n" +
                                "- Listar todos os benefícios\n" +
                                "- Realizar transferências entre benefícios\n" +
                                "- Monitorar a saúde do sistema\n\n" +
                                "**Arquitetura:** Clean Architecture + DDD\n" +
                                "**Backend:** Spring Boot 3.2.5\n" +
                                "**EJB Layer:** WildFly 32\n" +
                                "**Banco de Dados:** PostgreSQL")
                        .contact(new Contact()
                                .name("Equipe de Desenvolvimento")
                                .email("dev@example.com"))
                        .license(new License()
                                .name("MIT")
                                .url("https://opensource.org/licenses/MIT")))
                .servers(List.of(
                        new Server()
                                .url("http://localhost:8081")
                                .description("Servidor Local - Backend Spring Boot"),
                        new Server()
                                .url("http://localhost:8080")
                                .description("Servidor Local - WildFly (EJB)")
                ));
    }
}

