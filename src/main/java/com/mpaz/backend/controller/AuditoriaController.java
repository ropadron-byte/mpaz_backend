package com.mpaz.backend.controller;

import com.mpaz.backend.dto.AuditoriaResponse;
import com.mpaz.backend.dto.PageResponse;
import com.mpaz.backend.service.AuditoriaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Auditoría", description = "Trazabilidad de acciones del psicólogo")
@SecurityRequirement(name = "bearerAuth")
@RestController
@RequestMapping("/api/v1/psicologo/auditoria")
@RequiredArgsConstructor
public class AuditoriaController {

    private final AuditoriaService auditoriaService;

    @Operation(summary = "Listar el registro de auditoría, lo más reciente primero")
    @GetMapping
    public PageResponse<AuditoriaResponse> listar(
            @RequestParam(defaultValue = "0") int pagina,
            @RequestParam(defaultValue = "50") int tamanio) {
        return auditoriaService.listar(pagina, tamanio);
    }
}
