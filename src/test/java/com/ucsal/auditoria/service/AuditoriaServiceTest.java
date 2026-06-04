package com.ucsal.auditoria.service;

import com.ucsal.auditoria.dto.LogAuditoriaRequest;
import com.ucsal.auditoria.dto.LogAuditoriaResponse;
import com.ucsal.auditoria.entity.LogAuditoria;
import com.ucsal.auditoria.repository.LogAuditoriaRepository;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuditoriaServiceTest {

    @Mock
    private LogAuditoriaRepository repository;

    @InjectMocks
    private AuditoriaService service;

    private LogAuditoria logSample;

    @BeforeEach
    void setUp() {
        logSample = LogAuditoria.builder()
                .id(1L)
                .servico("ms-reservas")
                .metodo("POST")
                .rota("/api/reservas")
                .usuario("joao")
                .statusCode(201)
                .timestamp(LocalDateTime.of(2026, 6, 1, 10, 0))
                .payloadResumido("{\"sala\":\"A1\"}")
                .build();
    }

    // --- registrar ---

    @Test
    void registrar_validRequest_savesLogAndReturnsResponse() {
        LogAuditoriaRequest request = new LogAuditoriaRequest(
                "ms-reservas", "POST", "/api/reservas", "joao", 201, "{\"sala\":\"A1\"}");

        when(repository.save(any(LogAuditoria.class))).thenReturn(logSample);

        LogAuditoriaResponse response = service.registrar(request);

        ArgumentCaptor<LogAuditoria> captor = ArgumentCaptor.forClass(LogAuditoria.class);
        verify(repository).save(captor.capture());
        LogAuditoria saved = captor.getValue();
        assertThat(saved.getServico()).isEqualTo("ms-reservas");
        assertThat(saved.getMetodo()).isEqualTo("POST");
        assertThat(saved.getRota()).isEqualTo("/api/reservas");
        assertThat(saved.getUsuario()).isEqualTo("joao");
        assertThat(saved.getStatusCode()).isEqualTo(201);
        assertThat(saved.getPayloadResumido()).isEqualTo("{\"sala\":\"A1\"}");

        assertThat(response.id()).isEqualTo(1L);
        assertThat(response.servico()).isEqualTo("ms-reservas");
        assertThat(response.statusCode()).isEqualTo(201);
    }

    @Test
    void registrar_payloadExceeds1000Chars_truncatesToMaxLength() {
        String longPayload = "x".repeat(1500);
        LogAuditoriaRequest request = new LogAuditoriaRequest(
                "ms-reservas", "POST", "/api/reservas", "joao", 201, longPayload);

        LogAuditoria savedEntity = LogAuditoria.builder()
                .id(2L)
                .servico("ms-reservas")
                .metodo("POST")
                .rota("/api/reservas")
                .usuario("joao")
                .statusCode(201)
                .timestamp(LocalDateTime.now())
                .payloadResumido("x".repeat(1000))
                .build();
        when(repository.save(any(LogAuditoria.class))).thenReturn(savedEntity);

        service.registrar(request);

        ArgumentCaptor<LogAuditoria> captor = ArgumentCaptor.forClass(LogAuditoria.class);
        verify(repository).save(captor.capture());
        assertThat(captor.getValue().getPayloadResumido()).hasSize(1000);
    }

    @Test
    void registrar_nullPayload_savesWithNullPayload() {
        LogAuditoriaRequest request = new LogAuditoriaRequest(
                "ms-reservas", "GET", "/api/reservas", null, 200, null);

        LogAuditoria savedEntity = LogAuditoria.builder()
                .id(3L)
                .servico("ms-reservas")
                .metodo("GET")
                .rota("/api/reservas")
                .statusCode(200)
                .timestamp(LocalDateTime.now())
                .build();
        when(repository.save(any(LogAuditoria.class))).thenReturn(savedEntity);

        LogAuditoriaResponse response = service.registrar(request);

        ArgumentCaptor<LogAuditoria> captor = ArgumentCaptor.forClass(LogAuditoria.class);
        verify(repository).save(captor.capture());
        assertThat(captor.getValue().getPayloadResumido()).isNull();
        assertThat(response).isNotNull();
    }

    // --- findAll ---

    @Test
    void findAll_noFilters_returnsAllLogs() {
        when(repository.findAll()).thenReturn(List.of(logSample));

        List<LogAuditoriaResponse> result = service.findAll(null, null);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).servico()).isEqualTo("ms-reservas");
    }

    @Test
    void findAll_emptyRepository_returnsEmptyList() {
        when(repository.findAll()).thenReturn(List.of());

        List<LogAuditoriaResponse> result = service.findAll(null, null);

        assertThat(result).isEmpty();
    }

    @Test
    void findAll_filterByServico_callsFindByServico() {
        when(repository.findByServico("ms-reservas")).thenReturn(List.of(logSample));

        List<LogAuditoriaResponse> result = service.findAll("ms-reservas", null);

        verify(repository).findByServico("ms-reservas");
        assertThat(result).hasSize(1);
        assertThat(result.get(0).servico()).isEqualTo("ms-reservas");
    }

    @Test
    void findAll_filterByUsuario_callsFindByUsuario() {
        when(repository.findByUsuario("joao")).thenReturn(List.of(logSample));

        List<LogAuditoriaResponse> result = service.findAll(null, "joao");

        verify(repository).findByUsuario("joao");
        assertThat(result).hasSize(1);
        assertThat(result.get(0).usuario()).isEqualTo("joao");
    }

    @Test
    void findAll_filterByServicoAndUsuario_callsFindByServicoAndUsuario() {
        when(repository.findByServicoAndUsuario("ms-reservas", "joao")).thenReturn(List.of(logSample));

        List<LogAuditoriaResponse> result = service.findAll("ms-reservas", "joao");

        verify(repository).findByServicoAndUsuario("ms-reservas", "joao");
        assertThat(result).hasSize(1);
        assertThat(result.get(0).usuario()).isEqualTo("joao");
    }

    // --- findById ---

    @Test
    void findById_existingId_returnsResponse() {
        when(repository.findById(1L)).thenReturn(Optional.of(logSample));

        LogAuditoriaResponse response = service.findById(1L);

        assertThat(response.id()).isEqualTo(1L);
        assertThat(response.servico()).isEqualTo("ms-reservas");
    }

    @Test
    void findById_nonExistingId_throwsEntityNotFoundException() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findById(99L))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("99");
    }
}
