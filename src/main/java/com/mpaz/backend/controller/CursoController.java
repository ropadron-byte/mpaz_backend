package com.mpaz.backend.controller;

import com.mpaz.backend.dto.CursoResponse;
import com.mpaz.backend.service.CursoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "Cursos", description = "Cursos ficticios disponibles para filtrar estudiantes")
@SecurityRequirement(name = "bearerAuth")
@RestController
@RequestMapping("/api/v1/psicologo/cursos")
@RequiredArgsConstructor
public class CursoController {

    private final CursoService cursoService;

    @Operation(summary = "Listar cursos ficticios")
    @GetMapping
    public List<CursoResponse> listar() {
        return cursoService.listar();
    }
}
