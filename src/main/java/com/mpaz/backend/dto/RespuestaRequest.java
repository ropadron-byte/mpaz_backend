package com.mpaz.backend.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record RespuestaRequest(
        @NotNull(message = "La pregunta es obligatoria")
        Long preguntaId,

        @NotNull(message = "La opción es obligatoria")
        @Min(value = 0, message = "La opción seleccionada no es válida")
        Integer opcionIndex) {
}
