package com.mpaz.backend.dto;

import com.mpaz.backend.entity.EstadoInstrumento;

public record InstrumentoResumenResponse(
        Long id,
        String nombre,
        String tipo,
        String nivelEdad,
        int minutos,
        EstadoInstrumento estado,
        boolean permitePuntaje,
        int totalPreguntas) {
}
