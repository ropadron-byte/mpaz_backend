package com.mpaz.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ObservacionRequest(
        @NotBlank(message = "La observación no puede estar vacía")
        @Size(max = 500, message = "La observación no puede superar 500 caracteres")
        String texto) {
}
