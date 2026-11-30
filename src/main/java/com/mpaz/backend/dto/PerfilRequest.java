package com.mpaz.backend.dto;

import jakarta.validation.constraints.Size;

public record PerfilRequest(
        @Size(max = 120, message = "El nombre visible no puede superar 120 caracteres")
        String nombreVisible,

        String contrasenaActual,

        @Size(min = 8, max = 72, message = "La contraseña nueva debe tener entre 8 y 72 caracteres")
        String contrasenaNueva) {
}
