package com.mpaz.backend.dto;

import java.util.List;

public record PreguntaRevisionResponse(
        Long id,
        int orden,
        String texto,
        List<String> opciones,
        Integer respuestaIndex,
        String respuestaTexto) {
}
