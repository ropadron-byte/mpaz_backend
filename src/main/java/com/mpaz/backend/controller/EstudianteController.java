package com.mpaz.backend.controller;

import com.mpaz.backend.dto.EstudianteDetalleResponse;
import com.mpaz.backend.service.EstudianteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "Estudiantes", description = "Estudiantes ficticios disponibles para asignar")
@SecurityRequirement(name = "bearerAuth")
@RestController
@RequestMapping("/api/v1/psicologo/estudiantes")
@RequiredArgsConstructor
public class EstudianteController {

    private final EstudianteService estudianteService;

    @Operation(summary = "Listar estudiantes ficticios, opcionalmente por curso")
    @GetMapping
    public List<EstudianteDetalleResponse> listar(
            @RequestParam(required = false) Long cursoId) {
        return estudianteService.listar(cursoId);
    }
}
