package com.mpaz.backend.dto;

import com.mpaz.backend.entity.EstadoAplicacion;

public record AplicacionCreadaResponse(
        Long id,
        String estudianteId,
        String curso,
        Long instrumentoId,
        String instrumentoNombre,
        EstadoAplicacion estado,
        long creadaEn,
        long venceEn,
        int vigenciaMinutos,
        String codigo) {
}
