package com.mpaz.backend.dto;

public record UsuarioResponse(
        Long id,
        String nombreUsuario,
        String nombreVisible) {
}
