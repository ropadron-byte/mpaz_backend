package com.mpaz.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record PreguntaRequest(
        @NotBlank(message = "El texto de la pregunta es obligatorio")
        @Size(max = 500, message = "La pregunta no puede superar 500 caracteres")
        String texto) {
}
