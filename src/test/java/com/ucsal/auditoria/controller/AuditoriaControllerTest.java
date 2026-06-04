package com.ucsal.auditoria.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ucsal.auditoria.config.GlobalExceptionHandler;
import com.ucsal.auditoria.dto.LogAuditoriaResponse;
import com.ucsal.auditoria.service.AuditoriaService;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AuditoriaController.class)
@Import(GlobalExceptionHandler.class)
@ActiveProfiles("test")
class AuditoriaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private AuditoriaService auditoriaService;

    private static final LocalDateTime FIXED_TIME = LocalDateTime.of(2026, 6, 1, 10, 0);

    private LogAuditoriaResponse buildResponse(Long id, String servico, String usuario) {
        return new LogAuditoriaResponse(id, servico, "POST", "/api/reservas",
                usuario, 201, FIXED_TIME, null);
    }

    // --- POST /api/auditoria ---

    @Test
    void post_validRequest_returns201WithBody() throws Exception {
        LogAuditoriaResponse response = buildResponse(1L, "ms-reservas", "joao");
        when(auditoriaService.registrar(any())).thenReturn(response);

        String body = """
                {
                  "servico": "ms-reservas",
                  "metodo": "POST",
                  "rota": "/api/reservas",
                  "usuario": "joao",
                  "statusCode": 201,
                  "payloadResumido": null
                }
                """;

        mockMvc.perform(post("/api/auditoria")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.servico").value("ms-reservas"))
                .andExpect(jsonPath("$.statusCode").value(201));
    }

    @Test
    void post_missingServico_returns400() throws Exception {
        String body = """
                {
                  "metodo": "POST",
                  "rota": "/api/reservas",
                  "statusCode": 200
                }
                """;

        mockMvc.perform(post("/api/auditoria")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest());
    }

    @Test
    void post_missingMetodo_returns400() throws Exception {
        String body = """
                {
                  "servico": "ms-reservas",
                  "rota": "/api/reservas",
                  "statusCode": 200
                }
                """;

        mockMvc.perform(post("/api/auditoria")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest());
    }

    @Test
    void post_missingRota_returns400() throws Exception {
        String body = """
                {
                  "servico": "ms-reservas",
                  "metodo": "POST",
                  "statusCode": 200
                }
                """;

        mockMvc.perform(post("/api/auditoria")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest());
    }

    @Test
    void post_missingStatusCode_returns400() throws Exception {
        String body = """
                {
                  "servico": "ms-reservas",
                  "metodo": "POST",
                  "rota": "/api/reservas"
                }
                """;

        mockMvc.perform(post("/api/auditoria")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest());
    }

    @Test
    void post_blankServico_returns400() throws Exception {
        String body = """
                {
                  "servico": "   ",
                  "metodo": "POST",
                  "rota": "/api/reservas",
                  "statusCode": 200
                }
                """;

        mockMvc.perform(post("/api/auditoria")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest());
    }

    // --- GET /api/auditoria ---

    @Test
    void getAll_noParams_returns200WithJsonArray() throws Exception {
        LogAuditoriaResponse r1 = buildResponse(1L, "ms-reservas", "joao");
        LogAuditoriaResponse r2 = buildResponse(2L, "ms-salas", "maria");
        when(auditoriaService.findAll(isNull(), isNull())).thenReturn(List.of(r1, r2));

        mockMvc.perform(get("/api/auditoria"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].servico").value("ms-reservas"))
                .andExpect(jsonPath("$[1].servico").value("ms-salas"));
    }

    @Test
    void getAll_emptyResult_returns200WithEmptyArray() throws Exception {
        when(auditoriaService.findAll(isNull(), isNull())).thenReturn(List.of());

        mockMvc.perform(get("/api/auditoria"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void getAll_filterByServico_returns200() throws Exception {
        LogAuditoriaResponse r = buildResponse(1L, "ms-reservas", "joao");
        when(auditoriaService.findAll(eq("ms-reservas"), isNull())).thenReturn(List.of(r));

        mockMvc.perform(get("/api/auditoria").param("servico", "ms-reservas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].servico").value("ms-reservas"));
    }

    @Test
    void getAll_filterByUsuario_returns200() throws Exception {
        LogAuditoriaResponse r = buildResponse(1L, "ms-reservas", "joao");
        when(auditoriaService.findAll(isNull(), eq("joao"))).thenReturn(List.of(r));

        mockMvc.perform(get("/api/auditoria").param("usuario", "joao"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].usuario").value("joao"));
    }

    @Test
    void getAll_filterByServicoAndUsuario_returns200() throws Exception {
        LogAuditoriaResponse r = buildResponse(1L, "ms-reservas", "joao");
        when(auditoriaService.findAll(eq("ms-reservas"), eq("joao"))).thenReturn(List.of(r));

        mockMvc.perform(get("/api/auditoria")
                        .param("servico", "ms-reservas")
                        .param("usuario", "joao"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }

    // --- GET /api/auditoria/{id} ---

    @Test
    void getById_existingId_returns200WithBody() throws Exception {
        LogAuditoriaResponse r = buildResponse(1L, "ms-reservas", "joao");
        when(auditoriaService.findById(1L)).thenReturn(r);

        mockMvc.perform(get("/api/auditoria/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.servico").value("ms-reservas"));
    }

    @Test
    void getById_nonExistingId_returns404() throws Exception {
        when(auditoriaService.findById(99L))
                .thenThrow(new EntityNotFoundException("Log de auditoria não encontrado para o id: 99"));

        mockMvc.perform(get("/api/auditoria/99"))
                .andExpect(status().isNotFound());
    }
}
