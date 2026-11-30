package com.mpaz.backend.dto;

public record ObservacionResponse(
        String texto,
        long fechaHora,
        String usuario) {
}
