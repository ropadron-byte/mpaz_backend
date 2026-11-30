package com.mpaz.backend.dto;

import com.mpaz.backend.entity.EstadoAplicacion;

public record FinalizacionResponse(
        Long aplicacionId,
        EstadoAplicacion estado,
        String mensaje) {
}
