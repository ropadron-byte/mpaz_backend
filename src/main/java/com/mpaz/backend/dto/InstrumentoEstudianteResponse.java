package com.mpaz.backend.dto;

/** Vista mínima del instrumento para el estudiante: sin puntos, regla ni resultados. */
public record InstrumentoEstudianteResponse(
        Long id,
        String nombre,
        String tipo,
        String nivelEdad,
        int minutos,
        String escalaTexto,
        String instrucciones,
        int totalPreguntas) {
}
