package com.mpaz.backend.controller;

import com.mpaz.backend.dto.AplicacionCreadaResponse;
import com.mpaz.backend.dto.AplicacionResumenResponse;
import com.mpaz.backend.dto.CrearAplicacionRequest;
import com.mpaz.backend.dto.ObservacionRequest;
import com.mpaz.backend.dto.ObservacionResponse;
import com.mpaz.backend.dto.PageResponse;
import com.mpaz.backend.dto.ResumenAplicacionesResponse;
import com.mpaz.backend.dto.RevisionResponse;
import com.mpaz.backend.entity.EstadoAplicacion;
import com.mpaz.backend.service.AplicacionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;

@Tag(name = "Aplicaciones", description = "Asignaciones, códigos, revisión y observaciones")
@SecurityRequirement(name = "bearerAuth")
@RestController
@RequestMapping("/api/v1/psicologo/aplicaciones")
@RequiredArgsConstructor
public class AplicacionController {

    private final AplicacionService aplicacionService;

    @Operation(summary = "Contadores por estado para el inicio")
    @GetMapping("/resumen")
    public ResumenAplicacionesResponse resumen() {
        return aplicacionService.resumen();
    }

    @Operation(summary = "Listar y buscar aplicaciones")
    @GetMapping
    public PageResponse<AplicacionResumenResponse> listar(
            @RequestParam(required = false) EstadoAplicacion estado,
            @RequestParam(required = false) String texto,
            @RequestParam(defaultValue = "0") int pagina,
            @RequestParam(defaultValue = "20") int tamanio) {
        return aplicacionService.listar(estado, texto, pagina, tamanio);
    }

    @Operation(summary = "Crear una aplicación y generar un código de acceso")
    @PostMapping
    public ResponseEntity<AplicacionCreadaResponse> crear(
            @Valid @RequestBody CrearAplicacionRequest request) {
        AplicacionCreadaResponse creada = aplicacionService.crear(request);
        return ResponseEntity.created(URI.create("/api/v1/psicologo/aplicaciones/" + creada.id()))
                .body(creada);
    }

    @Operation(summary = "Generar un código nuevo para una aplicación pendiente")
    @PostMapping("/{id}/codigo")
    public AplicacionCreadaResponse renovarCodigo(@PathVariable Long id) {
        return aplicacionService.renovarCodigo(id);
    }

    @Operation(summary = "Revisar respuestas, puntaje y observaciones")
    @GetMapping("/{id}")
    public RevisionResponse revision(@PathVariable Long id) {
        return aplicacionService.revision(id);
    }

    @Operation(summary = "Marcar una aplicación finalizada como revisada")
    @PostMapping("/{id}/revisar")
    public RevisionResponse marcarRevisada(@PathVariable Long id) {
        return aplicacionService.marcarRevisada(id);
    }

    @Operation(summary = "Registrar una observación profesional ficticia")
    @PostMapping("/{id}/observaciones")
    public ResponseEntity<ObservacionResponse> agregarObservacion(
            @PathVariable Long id, @Valid @RequestBody ObservacionRequest request) {
        return ResponseEntity.created(URI.create("/api/v1/psicologo/aplicaciones/" + id))
                .body(aplicacionService.agregarObservacion(id, request));
    }
}
