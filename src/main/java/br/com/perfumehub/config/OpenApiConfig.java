package br.com.perfumehub.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI perfumeHubOpenApi() {
        return new OpenAPI().info(new Info()
                .title("PerfumeHub API")
                .description("Produtos, categorias, compras e estoque de uma perfumaria.")
                .version("v1"));
    }
}
