package com.ucsal.auditoria.dto;

import java.time.LocalDateTime;

public record LogAuditoriaResponse(
        Long id,
        String servico,
        String metodo,
        String rota,
        String usuario,
        int statusCode,
        LocalDateTime timestamp,
        String payloadResumido
) {
}
