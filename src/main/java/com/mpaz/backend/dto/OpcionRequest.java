package com.mpaz.backend.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record OpcionRequest(
        @NotBlank(message = "El texto de la opción es obligatorio")
        @Size(max = 100, message = "La opción no puede superar 100 caracteres")
        String texto,

        @NotNull(message = "Los puntos son obligatorios")
        @Min(value = 0, message = "Los puntos no pueden ser negativos")
        Integer puntos) {
}
