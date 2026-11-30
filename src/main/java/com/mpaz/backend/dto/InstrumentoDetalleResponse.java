package com.mpaz.backend.dto;

import com.mpaz.backend.entity.EstadoInstrumento;

import java.util.List;

public record InstrumentoDetalleResponse(
        Long id,
        String nombre,
        String tipo,
        String nivelEdad,
        int minutos,
        String escalaTexto,
        EstadoInstrumento estado,
        String instrucciones,
        boolean permitePuntaje,
        String reglaDescripcion,
        List<OpcionResponse> opciones,
        List<PreguntaResponse> preguntas) {
}
