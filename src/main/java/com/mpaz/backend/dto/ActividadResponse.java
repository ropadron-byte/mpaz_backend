package com.mpaz.backend.dto;

import com.mpaz.backend.entity.EstadoAplicacion;

import java.util.List;

public record ActividadResponse(
        Long aplicacionId,
        EstadoAplicacion estado,
        Long inicio,
        Long fin,
        EstudianteResponse estudiante,
        InstrumentoEstudianteResponse instrumento,
        List<PreguntaEstudianteResponse> preguntas,
        int respondidas) {
}
