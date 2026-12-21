package br.com.fiap.restaurante_api.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;
import io.swagger.v3.oas.models.tags.Tag;
import java.util.List;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuração centralizada dos metadados OpenAPI 3 / Swagger UI da Restaurante API.
 */
@Configuration(proxyBeanMethods = false)
public class OpenApiConfig {

    @Bean
    public OpenAPI restauranteOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Restaurante API — Tech Challenge Fase 1")
                        .version("v1")
                        .description(
                                "API REST versionada (/api/v1) para gestão e autenticação de usuários "
                                        + "(Donos de Restaurante e Clientes), desenvolvida pelo Grupo 3 — FIAP."))
                .servers(List.of(
                        new Server()
                                .url("http://localhost:8080")
                                .description("Ambiente local (Docker Compose / IDE)")))
                .tags(List.of(
                        new Tag()
                                .name("Usuários")
                                .description(
                                        "Operações de cadastro, consulta, atualização, troca de senha e exclusão de usuários"),
                        new Tag()
                                .name("Autenticação")
                                .description(
                                        "Operações de validação de credenciais e autenticação de usuários")));
    }
}
