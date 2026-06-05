package com.ucsal.auditoria.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI()
                .servers(List.of(new Server().url("/")))
                .info(new Info()
                        .title("ms-auditoria - Monitoria UCSAL")
                        .description("Microserviço de auditoria e log de eventos do sistema de monitoria acadêmica da UCSAL")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("UCSAL - Universidade Católica do Salvador")
                                .email("gustavo.santos@gpce.com.br")));
    }
}
