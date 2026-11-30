package com.mpaz.backend.dto;

import com.mpaz.backend.entity.EstadoAplicacion;

public record AccesoResponse(
        String token,
        String tipo,
        long expiraEn,
        Long aplicacionId,
        EstadoAplicacion estado,
        EstudianteResponse estudiante,
        InstrumentoEstudianteResponse instrumento) {
}
