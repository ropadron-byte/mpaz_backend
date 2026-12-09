package com.mpaz.backend.dto;

public record EstudianteDetalleResponse(
        String id,
        String nombre,
        String rut,
        Integer edad,
        String diagnostico,
        String antecedentePie,
        Long cursoId,
        String curso) {
}
