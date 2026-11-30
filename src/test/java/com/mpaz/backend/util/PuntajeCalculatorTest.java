package com.mpaz.backend.util;

import com.mpaz.backend.entity.Instrumento;
import com.mpaz.backend.entity.OpcionInstrumento;
import com.mpaz.backend.entity.Pregunta;
import com.mpaz.backend.entity.Respuesta;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PuntajeCalculatorTest {

    private final PuntajeCalculator calculadora = new PuntajeCalculator();

    @Test
    void sumaPuntosDeLasRespuestasEIndicaElMaximo() {
        Instrumento instrumento = instrumentoConPuntaje();
        Pregunta primera = instrumento.getPreguntas().get(0);
        Pregunta segunda = instrumento.getPreguntas().get(1);

        List<Respuesta> respuestas = List.of(respuesta(primera, 3), respuesta(segunda, 0));

        Optional<Puntaje> puntaje = calculadora.calcular(instrumento, respuestas);

        assertTrue(puntaje.isPresent());
        assertEquals(5, puntaje.get().obtenido());
        assertEquals(8, puntaje.get().maximo());
    }

    @Test
    void preguntaSinResponderSumaCero() {
        Instrumento instrumento = instrumentoConPuntaje();
        Pregunta primera = instrumento.getPreguntas().get(0);

        Optional<Puntaje> puntaje = calculadora.calcular(instrumento,
                List.of(respuesta(primera, 1)));

        assertTrue(puntaje.isPresent());
        assertEquals(2, puntaje.get().obtenido());
        assertEquals(8, puntaje.get().maximo());
    }

    @Test
    void instrumentoSinPermisoDePuntajeDevuelveVacio() {
        Instrumento instrumento = instrumentoConPuntaje();
        instrumento.setPermitePuntaje(false);

        assertTrue(calculadora.calcular(instrumento, List.of()).isEmpty());
    }

    @Test
    void indiceDeOpcionFueraDeRangoSeIgnora() {
        Instrumento instrumento = instrumentoConPuntaje();
        Pregunta primera = instrumento.getPreguntas().get(0);

        Optional<Puntaje> puntaje = calculadora.calcular(instrumento,
                List.of(respuesta(primera, 99)));

        assertTrue(puntaje.isPresent());
        assertEquals(0, puntaje.get().obtenido());
        assertEquals(8, puntaje.get().maximo());
    }

    private Instrumento instrumentoConPuntaje() {
        Instrumento instrumento = new Instrumento();
        instrumento.setPermitePuntaje(true);
        instrumento.setOpciones(new java.util.ArrayList<>());
        instrumento.setPreguntas(new java.util.ArrayList<>());

        for (int puntos = 1; puntos <= 4; puntos++) {
            OpcionInstrumento opcion = new OpcionInstrumento();
            opcion.setOrden(puntos);
            opcion.setTexto("Opción " + puntos);
            opcion.setPuntos(puntos);
            instrumento.agregarOpcion(opcion);
        }

        for (int orden = 1; orden <= 2; orden++) {
            Pregunta pregunta = new Pregunta();
            pregunta.setId((long) orden);
            pregunta.setOrden(orden);
            pregunta.setTexto("Pregunta " + orden);
            instrumento.agregarPregunta(pregunta);
        }

        return instrumento;
    }

    private Respuesta respuesta(Pregunta pregunta, int opcionIndex) {
        Respuesta respuesta = new Respuesta();
        respuesta.setPregunta(pregunta);
        respuesta.setOpcionIndex(opcionIndex);
        return respuesta;
    }
}
