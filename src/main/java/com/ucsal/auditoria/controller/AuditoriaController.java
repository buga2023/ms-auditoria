package com.ucsal.auditoria.controller;

import com.ucsal.auditoria.dto.LogAuditoriaRequest;
import com.ucsal.auditoria.dto.LogAuditoriaResponse;
import com.ucsal.auditoria.service.AuditoriaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/auditoria")
@RequiredArgsConstructor
@Tag(name = "Auditoria", description = "Registro e consulta de logs de auditoria dos eventos do sistema")
public class AuditoriaController {

    private final AuditoriaService service;

    @PostMapping
    @Operation(summary = "Registrar log de auditoria", description = "Registra um novo log de evento no sistema de auditoria")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Log registrado com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos na requisição")
    })
    public ResponseEntity<LogAuditoriaResponse> registrar(@Valid @RequestBody LogAuditoriaRequest request) {
        LogAuditoriaResponse response = service.registrar(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    @Operation(summary = "Listar logs de auditoria", description = "Lista todos os logs com filtros opcionais por serviço e/ou usuário")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista retornada com sucesso")
    })
    public ResponseEntity<List<LogAuditoriaResponse>> listar(
            @Parameter(description = "Nome do microserviço de destino")
            @RequestParam(required = false) String servico,
            @Parameter(description = "Nome do usuário extraído do JWT")
            @RequestParam(required = false) String usuario) {
        return ResponseEntity.ok(service.findAll(servico, usuario));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar log por ID", description = "Retorna um log de auditoria específico pelo seu identificador")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Log encontrado"),
            @ApiResponse(responseCode = "404", description = "Log não encontrado")
    })
    public ResponseEntity<LogAuditoriaResponse> buscarPorId(
            @Parameter(description = "Identificador único do log")
            @PathVariable Long id) {
        return ResponseEntity.ok(service.findById(id));
    }
}
