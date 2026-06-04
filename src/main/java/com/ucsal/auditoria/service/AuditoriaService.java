package com.ucsal.auditoria.service;

import com.ucsal.auditoria.dto.LogAuditoriaRequest;
import com.ucsal.auditoria.dto.LogAuditoriaResponse;
import com.ucsal.auditoria.entity.LogAuditoria;
import com.ucsal.auditoria.repository.LogAuditoriaRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AuditoriaService {

    private static final int MAX_PAYLOAD_LENGTH = 1000;

    private final LogAuditoriaRepository repository;

    @Transactional
    public LogAuditoriaResponse registrar(LogAuditoriaRequest request) {
        String payload = request.payloadResumido();
        if (payload != null && payload.length() > MAX_PAYLOAD_LENGTH) {
            payload = payload.substring(0, MAX_PAYLOAD_LENGTH);
        }

        LogAuditoria log = LogAuditoria.builder()
                .servico(request.servico())
                .metodo(request.metodo())
                .rota(request.rota())
                .usuario(request.usuario())
                .statusCode(request.statusCode())
                .payloadResumido(payload)
                .build();

        LogAuditoria saved = repository.save(log);
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<LogAuditoriaResponse> findAll(String servico, String usuario) {
        List<LogAuditoria> logs;

        if (servico != null && usuario != null) {
            logs = repository.findByServicoAndUsuario(servico, usuario);
        } else if (servico != null) {
            logs = repository.findByServico(servico);
        } else if (usuario != null) {
            logs = repository.findByUsuario(usuario);
        } else {
            logs = repository.findAll();
        }

        return logs.stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public LogAuditoriaResponse findById(Long id) {
        LogAuditoria log = repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Log de auditoria não encontrado para o id: " + id));
        return toResponse(log);
    }

    private LogAuditoriaResponse toResponse(LogAuditoria log) {
        return new LogAuditoriaResponse(
                log.getId(),
                log.getServico(),
                log.getMetodo(),
                log.getRota(),
                log.getUsuario(),
                log.getStatusCode(),
                log.getTimestamp(),
                log.getPayloadResumido()
        );
    }
}
