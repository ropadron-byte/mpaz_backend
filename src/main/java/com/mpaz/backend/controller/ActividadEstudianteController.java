package com.mpaz.backend.controller;

import com.mpaz.backend.dto.ActividadResponse;
import com.mpaz.backend.dto.FinalizacionResponse;
import com.mpaz.backend.dto.RespuestaRequest;
import com.mpaz.backend.dto.RespuestaResponse;
import com.mpaz.backend.security.StudentPrincipal;
import com.mpaz.backend.service.ActividadEstudianteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * El token del estudiante ya está atado a una aplicación. Por eso ninguna ruta
 * recibe el id de la aplicación: no se puede cambiar por el de otra persona.
 */
@Tag(name = "Actividad estudiante", description = "Instrucciones, respuestas y finalización")
@SecurityRequirement(name = "bearerAuth")
@RestController
@RequestMapping("/api/v1/estudiante/actividad")
@RequiredArgsConstructor
public class ActividadEstudianteController {

    private final ActividadEstudianteService actividadEstudianteService;

    @Operation(summary = "Ver la actividad asignada y las respuestas ya guardadas")
    @GetMapping
    public ActividadResponse actividad(@AuthenticationPrincipal StudentPrincipal principal) {
        return actividadEstudianteService.actividad(aplicacionId(principal));
    }

    @Operation(summary = "Comenzar la actividad (consume el código)")
    @PostMapping("/iniciar")
    public ActividadResponse iniciar(@AuthenticationPrincipal StudentPrincipal principal) {
        return actividadEstudianteService.iniciar(aplicacionId(principal));
    }

    @Operation(summary = "Guardar o cambiar la respuesta de una pregunta")
    @PostMapping("/respuestas")
    public RespuestaResponse responder(@AuthenticationPrincipal StudentPrincipal principal,
                                       @Valid @RequestBody RespuestaRequest request) {
        return actividadEstudianteService.responder(aplicacionId(principal), request);
    }

    @Operation(summary = "Finalizar la actividad y enviar las respuestas")
    @PostMapping("/finalizar")
    public FinalizacionResponse finalizar(@AuthenticationPrincipal StudentPrincipal principal) {
        return actividadEstudianteService.finalizar(aplicacionId(principal));
    }

    private Long aplicacionId(StudentPrincipal principal) {
        if (principal == null || principal.aplicacionId() == null) {
            throw new AccessDeniedException("El token no habilita ninguna actividad");
        }
        return principal.aplicacionId();
    }
}
