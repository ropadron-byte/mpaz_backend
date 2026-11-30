package com.mpaz.backend.controller;

import com.mpaz.backend.dto.AccesoRequest;
import com.mpaz.backend.dto.AccesoResponse;
import com.mpaz.backend.service.AccesoEstudianteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Acceso estudiante", description = "Ingreso con el código temporal entregado por el psicólogo")
@RestController
@RequestMapping("/api/v1/estudiante")
@RequiredArgsConstructor
public class AccesoEstudianteController {

    private final AccesoEstudianteService accesoEstudianteService;

    @Operation(summary = "Canjear un código XXXX-XXXX por un token de una sola aplicación")
    @PostMapping("/acceso")
    public AccesoResponse acceder(@Valid @RequestBody AccesoRequest request) {
        return accesoEstudianteService.acceder(request);
    }
}
