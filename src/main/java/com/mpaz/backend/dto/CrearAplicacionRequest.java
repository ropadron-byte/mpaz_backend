package com.mpaz.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CrearAplicacionRequest(
        @NotNull(message = "El instrumento es obligatorio")
        Long instrumentoId,

        @NotBlank(message = "El estudiante es obligatorio")
        @Size(max = 10, message = "El identificador del estudiante no es válido")
        String estudianteId) {
}
