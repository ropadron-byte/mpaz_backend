package com.mpaz.backend.dto;

import java.util.List;

public record PreguntaEstudianteResponse(
        Long id,
        int orden,
        String texto,
        List<String> opciones,
        Integer respuestaIndex) {
}
