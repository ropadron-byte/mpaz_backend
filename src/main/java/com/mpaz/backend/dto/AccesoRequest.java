package com.mpaz.backend.dto;

import jakarta.validation.constraints.NotBlank;

public record AccesoRequest(
        @NotBlank(message = "Escribe el código que te entregó tu psicólogo")
        String codigo) {
}
