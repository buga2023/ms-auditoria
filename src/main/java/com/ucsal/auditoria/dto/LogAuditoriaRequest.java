package com.ucsal.auditoria.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record LogAuditoriaRequest(
        @NotBlank(message = "Serviço é obrigatório")
        String servico,

        @NotBlank(message = "Método HTTP é obrigatório")
        String metodo,

        @NotBlank(message = "Rota é obrigatória")
        String rota,

        String usuario,

        @NotNull(message = "Status code é obrigatório")
        Integer statusCode,

        String payloadResumido
) {
}
