package com.mpaz.backend.controller;

import com.mpaz.backend.dto.InstrumentoDetalleResponse;
import com.mpaz.backend.dto.InstrumentoRequest;
import com.mpaz.backend.dto.InstrumentoResumenResponse;
import com.mpaz.backend.entity.EstadoInstrumento;
import com.mpaz.backend.service.InstrumentoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

@Tag(name = "Instrumentos", description = "Materiales que crea y aplica el psicólogo")
@SecurityRequirement(name = "bearerAuth")
@RestController
@RequestMapping("/api/v1/psicologo/instrumentos")
@RequiredArgsConstructor
public class InstrumentoController {

    private final InstrumentoService instrumentoService;

    @Operation(summary = "Listar instrumentos, opcionalmente por estado")
    @GetMapping
    public List<InstrumentoResumenResponse> listar(
            @RequestParam(required = false) EstadoInstrumento estado) {
        return instrumentoService.listar(estado);
    }

    @Operation(summary = "Ver el detalle de un instrumento")
    @GetMapping("/{id}")
    public InstrumentoDetalleResponse detalle(@PathVariable Long id) {
        return instrumentoService.detalle(id);
    }

    @Operation(summary = "Crear un instrumento")
    @PostMapping
    public ResponseEntity<InstrumentoDetalleResponse> crear(
            @Valid @RequestBody InstrumentoRequest request) {
        InstrumentoDetalleResponse creado = instrumentoService.crear(request);
        return ResponseEntity.created(URI.create("/api/v1/psicologo/instrumentos/" + creado.id()))
                .body(creado);
    }

    @Operation(summary = "Modificar un instrumento sin aplicaciones en curso")
    @PutMapping("/{id}")
    public InstrumentoDetalleResponse actualizar(@PathVariable Long id,
                                                 @Valid @RequestBody InstrumentoRequest request) {
        return instrumentoService.actualizar(id, request);
    }
}
