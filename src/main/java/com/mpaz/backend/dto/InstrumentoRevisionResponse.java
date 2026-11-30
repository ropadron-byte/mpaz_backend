package com.mpaz.backend.dto;

public record InstrumentoRevisionResponse(
        Long id,
        String nombre,
        String tipo,
        String nivelEdad,
        int minutos,
        String escalaTexto,
        String instrucciones,
        boolean permitePuntaje,
        String reglaDescripcion) {
}
