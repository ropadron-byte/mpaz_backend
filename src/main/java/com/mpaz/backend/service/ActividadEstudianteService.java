package com.mpaz.backend.service;

import com.mpaz.backend.dto.ActividadResponse;
import com.mpaz.backend.dto.FinalizacionResponse;
import com.mpaz.backend.dto.PreguntaEstudianteResponse;
import com.mpaz.backend.dto.RespuestaRequest;
import com.mpaz.backend.dto.RespuestaResponse;
import com.mpaz.backend.entity.Aplicacion;
import com.mpaz.backend.entity.EstadoAplicacion;
import com.mpaz.backend.entity.Instrumento;
import com.mpaz.backend.entity.Pregunta;
import com.mpaz.backend.entity.Respuesta;
import com.mpaz.backend.exception.RecursoNoEncontradoException;
import com.mpaz.backend.exception.ReglaNegocioException;
import com.mpaz.backend.repository.AplicacionRepository;
import com.mpaz.backend.repository.InstrumentoRepository;
import com.mpaz.backend.repository.RespuestaRepository;
import com.mpaz.backend.util.DtoMapper;
import com.mpaz.backend.util.Fechas;
import com.mpaz.backend.util.Puntaje;
import com.mpaz.backend.util.PuntajeCalculator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ActividadEstudianteService {

    private static final String MENSAJE_ENVIO =
            "Tus respuestas fueron enviadas. Tu psicólogo las revisará. Aquí no se muestran resultados.";

    private final AplicacionRepository aplicacionRepository;
    private final InstrumentoRepository instrumentoRepository;
    private final RespuestaRepository respuestaRepository;
    private final PuntajeCalculator puntajeCalculator;
    private final AuditoriaService auditoriaService;

    @Transactional
    public ActividadResponse iniciar(Long aplicacionId) {
        Aplicacion aplicacion = buscar(aplicacionId);

        if (aplicacion.getEstado() == EstadoAplicacion.EN_DESARROLLO) {
            return actividad(aplicacionId);
        }
        if (aplicacion.getEstado() != EstadoAplicacion.PENDIENTE) {
            throw new ReglaNegocioException("Esta evaluación ya fue finalizada o revisada");
        }
        if (Boolean.TRUE.equals(aplicacion.getUsado())) {
            throw new ReglaNegocioException("Este código ya fue utilizado");
        }

        aplicacion.setEstado(EstadoAplicacion.EN_DESARROLLO);
        aplicacion.setInicio(Fechas.ahora());
        aplicacion.setUsado(true);
        aplicacionRepository.save(aplicacion);
        auditoriaService.registrar(null, aplicacion, "INICIO_ACTIVIDAD",
                "El estudiante comenzó la actividad");

        return actividad(aplicacionId);
    }

    @Transactional(readOnly = true)
    public ActividadResponse actividad(Long aplicacionId) {
        Aplicacion aplicacion = buscar(aplicacionId);
        Instrumento instrumento = instrumentoDetalle(aplicacion);

        Map<Long, Integer> respuestaPorPregunta = new HashMap<>();
        for (Respuesta respuesta : respuestaRepository
                .findByAplicacion_IdOrderByPregunta_OrdenAsc(aplicacionId)) {
            respuestaPorPregunta.put(respuesta.getPregunta().getId(), respuesta.getOpcionIndex());
        }

        List<String> opciones = DtoMapper.textosOpciones(instrumento);
        List<PreguntaEstudianteResponse> preguntas = instrumento.getPreguntas().stream()
                .map(pregunta -> new PreguntaEstudianteResponse(
                        pregunta.getId(),
                        pregunta.getOrden(),
                        pregunta.getTexto(),
                        opciones,
                        respuestaPorPregunta.get(pregunta.getId())))
                .toList();

        return new ActividadResponse(
                aplicacion.getId(),
                aplicacion.getEstado(),
                Fechas.aMillisONull(aplicacion.getInicio()),
                Fechas.aMillisONull(aplicacion.getFin()),
                DtoMapper.estudiante(aplicacion.getEstudiante()),
                DtoMapper.instrumentoEstudiante(instrumento),
                preguntas,
                respuestaPorPregunta.size());
    }

    @Transactional
    public RespuestaResponse responder(Long aplicacionId, RespuestaRequest request) {
        Aplicacion aplicacion = buscar(aplicacionId);
        if (aplicacion.getEstado() != EstadoAplicacion.EN_DESARROLLO) {
            throw new ReglaNegocioException("La actividad no está en desarrollo");
        }

        Instrumento instrumento = instrumentoDetalle(aplicacion);
        Pregunta pregunta = instrumento.getPreguntas().stream()
                .filter(item -> item.getId().equals(request.preguntaId()))
                .findFirst()
                .orElseThrow(() -> new RecursoNoEncontradoException("pregunta", request.preguntaId()));

        if (request.opcionIndex() >= instrumento.getOpciones().size()) {
            throw new ReglaNegocioException("La opción seleccionada no existe en este instrumento");
        }

        Respuesta respuesta = respuestaRepository
                .findByAplicacion_IdAndPregunta_Id(aplicacionId, pregunta.getId())
                .orElseGet(() -> {
                    Respuesta nueva = new Respuesta();
                    nueva.setAplicacion(aplicacion);
                    nueva.setPregunta(pregunta);
                    return nueva;
                });
        respuesta.setOpcionIndex(request.opcionIndex());
        respuesta.setRespondidaEn(Fechas.ahora());
        respuestaRepository.save(respuesta);

        return new RespuestaResponse(pregunta.getId(), request.opcionIndex());
    }

    @Transactional
    public FinalizacionResponse finalizar(Long aplicacionId) {
        Aplicacion aplicacion = buscar(aplicacionId);

        if (aplicacion.getEstado() == EstadoAplicacion.FINALIZADA
                || aplicacion.getEstado() == EstadoAplicacion.REVISADA) {
            return new FinalizacionResponse(aplicacion.getId(), aplicacion.getEstado(), MENSAJE_ENVIO);
        }
        if (aplicacion.getEstado() != EstadoAplicacion.EN_DESARROLLO) {
            throw new ReglaNegocioException("Primero debes comenzar la actividad");
        }

        Instrumento instrumento = instrumentoDetalle(aplicacion);
        List<Respuesta> respuestas = respuestaRepository
                .findByAplicacion_IdOrderByPregunta_OrdenAsc(aplicacionId);

        if (respuestas.size() < instrumento.getPreguntas().size()) {
            throw new ReglaNegocioException("Debes responder todas las preguntas antes de finalizar");
        }

        Optional<Puntaje> puntaje = puntajeCalculator.calcular(instrumento, respuestas);
        aplicacion.setPuntajeObtenido(puntaje.map(Puntaje::obtenido).orElse(null));
        aplicacion.setPuntajeMaximo(puntaje.map(Puntaje::maximo).orElse(null));
        aplicacion.setEstado(EstadoAplicacion.FINALIZADA);
        aplicacion.setFin(Fechas.ahora());
        aplicacionRepository.save(aplicacion);

        auditoriaService.registrar(null, aplicacion, "FIN_ACTIVIDAD",
                "El estudiante finalizó la actividad");

        return new FinalizacionResponse(aplicacion.getId(), aplicacion.getEstado(), MENSAJE_ENVIO);
    }

    private Aplicacion buscar(Long aplicacionId) {
        return aplicacionRepository.findDetalleById(aplicacionId)
                .orElseThrow(() -> new RecursoNoEncontradoException("aplicación", aplicacionId));
    }

    private Instrumento instrumentoDetalle(Aplicacion aplicacion) {
        return instrumentoRepository.findDetalleById(aplicacion.getInstrumento().getId())
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "instrumento", aplicacion.getInstrumento().getId()));
    }
}
