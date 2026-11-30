package com.mpaz.backend.dto;

import com.mpaz.backend.entity.EstadoInstrumento;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public record InstrumentoRequest(
        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 150, message = "El nombre no puede superar 150 caracteres")
        String nombre,

        @NotBlank(message = "El tipo es obligatorio")
        @Size(max = 100, message = "El tipo no puede superar 100 caracteres")
        String tipo,

        @NotBlank(message = "El nivel de edad es obligatorio")
        @Size(max = 100, message = "El nivel de edad no puede superar 100 caracteres")
        String nivelEdad,

        @NotNull(message = "Los minutos son obligatorios")
        @Min(value = 1, message = "La duración mínima es 1 minuto")
        @Max(value = 120, message = "La duración máxima es 120 minutos")
        Integer minutos,

        @NotBlank(message = "La escala de respuesta es obligatoria")
        @Size(max = 150, message = "La escala no puede superar 150 caracteres")
        String escalaTexto,

        @NotNull(message = "El estado es obligatorio")
        EstadoInstrumento estado,

        @NotBlank(message = "Las instrucciones son obligatorias")
        String instrucciones,

        @NotNull(message = "Debe indicar si permite puntaje")
        Boolean permitePuntaje,

        @Size(max = 500, message = "La regla no puede superar 500 caracteres")
        String reglaDescripcion,

        @NotNull(message = "La lista de opciones es obligatoria")
        @Size(min = 1, max = 10, message = "El instrumento debe tener entre 1 y 10 opciones")
        List<@Valid OpcionRequest> opciones,

        @NotNull(message = "La lista de preguntas es obligatoria")
        @Size(min = 1, max = 100, message = "El instrumento debe tener entre 1 y 100 preguntas")
        List<@Valid PreguntaRequest> preguntas) {
}
