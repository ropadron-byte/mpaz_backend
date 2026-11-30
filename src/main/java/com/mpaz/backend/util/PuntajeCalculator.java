package com.mpaz.backend.util;

import com.mpaz.backend.entity.Instrumento;
import com.mpaz.backend.entity.OpcionInstrumento;
import com.mpaz.backend.entity.Pregunta;
import com.mpaz.backend.entity.Respuesta;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Cálculo de puntaje de prueba. Nunca representa un diagnóstico ni una interpretación clínica.
 * Devuelve vacío si el instrumento no permite puntaje.
 */
@Component
public class PuntajeCalculator {

    public Optional<Puntaje> calcular(Instrumento instrumento, List<Respuesta> respuestas) {
        if (!Boolean.TRUE.equals(instrumento.getPermitePuntaje())
                || instrumento.getOpciones().isEmpty()
                || instrumento.getPreguntas().isEmpty()) {
            return Optional.empty();
        }

        Map<Long, Integer> porPregunta = new HashMap<>();
        for (Respuesta respuesta : respuestas) {
            porPregunta.put(respuesta.getPregunta().getId(), respuesta.getOpcionIndex());
        }

        int obtenido = 0;
        for (Pregunta pregunta : instrumento.getPreguntas()) {
            Integer indice = porPregunta.get(pregunta.getId());
            if (indice == null || indice < 0 || indice >= instrumento.getOpciones().size()) {
                continue;
            }
            OpcionInstrumento opcion = instrumento.getOpciones().get(indice);
            obtenido += opcion.getPuntos() == null ? 0 : opcion.getPuntos();
        }

        int maximoPorItem = instrumento.getOpciones().stream()
                .mapToInt(o -> o.getPuntos() == null ? 0 : o.getPuntos())
                .max()
                .orElse(0);

        return Optional.of(new Puntaje(obtenido, maximoPorItem * instrumento.getPreguntas().size()));
    }
}
