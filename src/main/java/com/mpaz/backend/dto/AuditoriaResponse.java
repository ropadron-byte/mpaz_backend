package com.mpaz.backend.dto;

public record AuditoriaResponse(
        Long id,
        long fechaHora,
        String usuario,
        Long aplicacionId,
        String accion,
        String detalle) {
}
