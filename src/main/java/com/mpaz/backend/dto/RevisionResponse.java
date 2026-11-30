package com.mpaz.backend.dto;

import com.mpaz.backend.entity.EstadoAplicacion;

import java.util.List;

public record RevisionResponse(
        Long id,
        EstudianteResponse estudiante,
        InstrumentoRevisionResponse instrumento,
        EstadoAplicacion estado,
        long creadaEn,
        Long inicio,
        Long fin,
        PuntajeResponse puntaje,
        List<PreguntaRevisionResponse> preguntas,
        List<ObservacionResponse> observaciones) {
}
