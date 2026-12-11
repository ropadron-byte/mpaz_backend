package com.mpaz.backend.service;

import com.mpaz.backend.dto.AplicacionCreadaResponse;
import com.mpaz.backend.dto.AplicacionResumenResponse;
import com.mpaz.backend.dto.CrearAplicacionRequest;
import com.mpaz.backend.dto.ObservacionRequest;
import com.mpaz.backend.dto.ObservacionResponse;
import com.mpaz.backend.dto.PageResponse;
import com.mpaz.backend.dto.PreguntaRevisionResponse;
import com.mpaz.backend.dto.PuntajeResponse;
import com.mpaz.backend.dto.ResumenAplicacionesResponse;
import com.mpaz.backend.dto.RevisionResponse;
import com.mpaz.backend.entity.Aplicacion;
import com.mpaz.backend.entity.EstadoAplicacion;
import com.mpaz.backend.entity.EstadoInstrumento;
import com.mpaz.backend.entity.Estudiante;
import com.mpaz.backend.entity.Instrumento;
import com.mpaz.backend.entity.Observacion;
import com.mpaz.backend.entity.OpcionInstrumento;
import com.mpaz.backend.entity.Pregunta;
import com.mpaz.backend.entity.Respuesta;
import com.mpaz.backend.entity.Usuario;
import com.mpaz.backend.exception.RecursoNoEncontradoException;
import com.mpaz.backend.exception.ReglaNegocioException;
import com.mpaz.backend.repository.AplicacionRepository;
import com.mpaz.backend.repository.EstudianteRepository;
import com.mpaz.backend.repository.InstrumentoRepository;
import com.mpaz.backend.repository.ObservacionRepository;
import com.mpaz.backend.repository.PreguntaRepository;
import com.mpaz.backend.repository.RespuestaRepository;
import com.mpaz.backend.security.CodigoService;
import com.mpaz.backend.util.DtoMapper;
import com.mpaz.backend.util.Fechas;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AplicacionService {

    /** Vigencia por defecto para ingresar por primera vez: 30 minutos. */
    public static final int MINUTOS_VIGENCIA_POR_DEFECTO = 30;

    /** Vigencia máxima configurable: 30 días. */
    public static final int MINUTOS_VIGENCIA_MAXIMA = 43200;

    private final AplicacionRepository aplicacionRepository;
    private final InstrumentoRepository instrumentoRepository;
    private final EstudianteRepository estudianteRepository;
    private final PreguntaRepository preguntaRepository;
    private final RespuestaRepository respuestaRepository;
    private final ObservacionRepository observacionRepository;
    private final CodigoService codigoService;
    private final AuditoriaService auditoriaService;
    private final UsuarioActualService usuarioActualService;

    @Transactional(readOnly = true)
    public ResumenAplicacionesResponse resumen() {
        return new ResumenAplicacionesResponse(
                aplicacionRepository.countByEstado(EstadoAplicacion.PENDIENTE),
                aplicacionRepository.countByEstado(EstadoAplicacion.EN_DESARROLLO),
                aplicacionRepository.countByEstado(EstadoAplicacion.FINALIZADA),
                aplicacionRepository.countByEstado(EstadoAplicacion.REVISADA));
    }

    @Transactional(readOnly = true)
    public PageResponse<AplicacionResumenResponse> listar(EstadoAplicacion estado, String texto,
                                                          int pagina, int tamanio) {
        String filtro = (texto == null || texto.isBlank()) ? null : texto.trim();
        PageRequest pageable = PageRequest.of(Math.max(pagina, 0), Math.min(Math.max(tamanio, 1), 100));
        Page<Aplicacion> aplicaciones = aplicacionRepository.buscar(estado, filtro, pageable);
        return PageResponse.de(aplicaciones.map(this::resumen));
    }

    @Transactional
    public AplicacionCreadaResponse crear(CrearAplicacionRequest request) {
        Instrumento instrumento = instrumentoRepository.findDetalleById(request.instrumentoId())
                .orElseThrow(() -> new RecursoNoEncontradoException("instrumento", request.instrumentoId()));

        if (instrumento.getEstado() != EstadoInstrumento.DISPONIBLE) {
            throw new ReglaNegocioException(
                    "Solo se pueden aplicar instrumentos disponibles. Este instrumento está "
                            + instrumento.getEstado().name().toLowerCase().replace('_', ' ') + ".");
        }
        if (instrumento.getPreguntas().isEmpty() || instrumento.getOpciones().isEmpty()) {
            throw new ReglaNegocioException("El instrumento no tiene preguntas u opciones configuradas");
        }

        Estudiante estudiante = estudianteRepository.findById(request.estudianteId())
                .orElseThrow(() -> new RecursoNoEncontradoException("estudiante", request.estudianteId()));

        Usuario psicologo = usuarioActualService.obtener();
        CodigoGenerado codigo = generarCodigoUnico();
        LocalDateTime ahora = Fechas.ahora();
        int vigenciaMinutos = request.vigenciaMinutos() == null
                ? MINUTOS_VIGENCIA_POR_DEFECTO
                : request.vigenciaMinutos();

        Aplicacion aplicacion = new Aplicacion();
        aplicacion.setInstrumento(instrumento);
        aplicacion.setEstudiante(estudiante);
        aplicacion.setCodigoHash(codigo.hash());
        aplicacion.setCodigoPrefijo(codigo.prefijo());
        aplicacion.setCreadaEn(ahora);
        aplicacion.setVenceEn(ahora.plusMinutes(vigenciaMinutos));
        aplicacion.setVigenciaMinutos(vigenciaMinutos);
        aplicacion.setUsado(false);
        aplicacion.setEstado(EstadoAplicacion.PENDIENTE);
        aplicacionRepository.save(aplicacion);

        auditoriaService.registrar(psicologo, aplicacion, "CREAR_APLICACION",
                "Creó una aplicación de " + instrumento.getNombre() + " para " + estudiante.getId()
                        + " disponible por " + vigenciaMinutos + " minutos para ingresar");
        auditoriaService.registrar(psicologo, aplicacion, "GENERAR_CODIGO",
                "Generó el código " + codigo.prefijo() + " · vence en "
                        + vigenciaMinutos + " minutos");

        return creada(aplicacion, codigo.codigo());
    }

    @Transactional
    public AplicacionCreadaResponse renovarCodigo(Long aplicacionId) {
        Aplicacion aplicacion = buscar(aplicacionId);
        if (aplicacion.getEstado() != EstadoAplicacion.PENDIENTE || Boolean.TRUE.equals(aplicacion.getUsado())) {
            throw new ReglaNegocioException(
                    "Solo se puede generar un código nuevo mientras la aplicación está pendiente y sin usar");
        }

        CodigoGenerado codigo = generarCodigoUnico();
        int vigenciaMinutos = vigencia(aplicacion);
        aplicacion.setCodigoHash(codigo.hash());
        aplicacion.setCodigoPrefijo(codigo.prefijo());
        aplicacion.setVenceEn(Fechas.ahora().plusMinutes(vigenciaMinutos));
        aplicacion.setUsado(false);
        aplicacionRepository.save(aplicacion);

        auditoriaService.registrar("RENOVAR_CODIGO",
                "Renovó el código " + codigo.prefijo() + " de la aplicación " + aplicacion.getId()
                        + " · vence en " + vigenciaMinutos + " minutos");
        return creada(aplicacion, codigo.codigo());
    }

    @Transactional
    public RevisionResponse revision(Long aplicacionId) {
        Aplicacion aplicacion = buscar(aplicacionId);
        auditoriaService.registrar("CONSULTA_RESPUESTAS",
                "Consultó las respuestas de la aplicación " + aplicacion.getId()
                        + " (" + aplicacion.getEstado() + ")");
        return construirRevision(aplicacion);
    }

    @Transactional
    public RevisionResponse marcarRevisada(Long aplicacionId) {
        Aplicacion aplicacion = buscar(aplicacionId);
        if (aplicacion.getEstado() != EstadoAplicacion.FINALIZADA) {
            throw new ReglaNegocioException(
                    "Solo se puede marcar como revisada una aplicación que está finalizada");
        }

        aplicacion.setEstado(EstadoAplicacion.REVISADA);
        aplicacionRepository.save(aplicacion);
        auditoriaService.registrar("MARCAR_REVISADA",
                "Marcó como revisada la aplicación " + aplicacion.getId());
        return construirRevision(aplicacion);
    }

    @Transactional
    public ObservacionResponse agregarObservacion(Long aplicacionId, ObservacionRequest request) {
        Aplicacion aplicacion = buscar(aplicacionId);
        if (aplicacion.getEstado() != EstadoAplicacion.FINALIZADA
                && aplicacion.getEstado() != EstadoAplicacion.REVISADA) {
            throw new ReglaNegocioException(
                    "Solo se pueden registrar observaciones en aplicaciones finalizadas o revisadas");
        }

        Usuario psicologo = usuarioActualService.obtener();
        Observacion observacion = new Observacion();
        observacion.setAplicacion(aplicacion);
        observacion.setUsuario(psicologo);
        observacion.setTexto(request.texto().trim());
        observacion.setCreadaEn(Fechas.ahora());
        observacionRepository.save(observacion);

        auditoriaService.registrar(psicologo, aplicacion, "GUARDAR_OBSERVACION",
                "Registró una observación en la aplicación " + aplicacion.getId());
        return DtoMapper.observacion(observacion);
    }

    private RevisionResponse construirRevision(Aplicacion aplicacion) {
        Instrumento instrumento = instrumentoRepository.findDetalleById(aplicacion.getInstrumento().getId())
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "instrumento", aplicacion.getInstrumento().getId()));

        List<Respuesta> respuestas = respuestaRepository
                .findByAplicacion_IdOrderByPregunta_OrdenAsc(aplicacion.getId());
        Map<Long, Integer> respuestaPorPregunta = new HashMap<>();
        for (Respuesta respuesta : respuestas) {
            respuestaPorPregunta.put(respuesta.getPregunta().getId(), respuesta.getOpcionIndex());
        }

        List<String> opciones = DtoMapper.textosOpciones(instrumento);
        List<PreguntaRevisionResponse> preguntas = instrumento.getPreguntas().stream()
                .map(pregunta -> {
                    Integer indice = respuestaPorPregunta.get(pregunta.getId());
                    String texto = indice != null && indice >= 0 && indice < opciones.size()
                            ? opciones.get(indice)
                            : null;
                    return new PreguntaRevisionResponse(pregunta.getId(), pregunta.getOrden(),
                            pregunta.getTexto(), opciones, indice, texto);
                })
                .toList();

        List<ObservacionResponse> observaciones = observacionRepository
                .findByAplicacion_IdOrderByCreadaEnAsc(aplicacion.getId()).stream()
                .map(DtoMapper::observacion)
                .toList();

        PuntajeResponse puntaje = aplicacion.getPuntajeObtenido() == null
                ? null
                : new PuntajeResponse(aplicacion.getPuntajeObtenido(),
                        aplicacion.getPuntajeMaximo() == null ? 0 : aplicacion.getPuntajeMaximo());

        return new RevisionResponse(
                aplicacion.getId(),
                DtoMapper.estudiante(aplicacion.getEstudiante()),
                DtoMapper.instrumentoRevision(instrumento),
                aplicacion.getEstado(),
                Fechas.aMillis(aplicacion.getCreadaEn()),
                Fechas.aMillisONull(aplicacion.getInicio()),
                Fechas.aMillisONull(aplicacion.getFin()),
                vigencia(aplicacion),
                puntaje,
                preguntas,
                observaciones);
    }

    private AplicacionResumenResponse resumen(Aplicacion aplicacion) {
        long totalPreguntas = preguntaRepository.countByInstrumento_Id(aplicacion.getInstrumento().getId());
        long respondidas = respuestaRepository.countByAplicacion_Id(aplicacion.getId());

        return new AplicacionResumenResponse(
                aplicacion.getId(),
                aplicacion.getEstudiante().getId(),
                aplicacion.getEstudiante().getCurso().getNombre(),
                aplicacion.getInstrumento().getId(),
                aplicacion.getInstrumento().getNombre(),
                aplicacion.getEstado(),
                Fechas.aMillis(aplicacion.getCreadaEn()),
                Fechas.aMillis(aplicacion.getVenceEn()),
                vigencia(aplicacion),
                Boolean.TRUE.equals(aplicacion.getUsado()),
                (int) respondidas,
                (int) totalPreguntas);
    }

    private AplicacionCreadaResponse creada(Aplicacion aplicacion, String codigo) {
        return new AplicacionCreadaResponse(
                aplicacion.getId(),
                aplicacion.getEstudiante().getId(),
                aplicacion.getEstudiante().getCurso().getNombre(),
                aplicacion.getInstrumento().getId(),
                aplicacion.getInstrumento().getNombre(),
                aplicacion.getEstado(),
                Fechas.aMillis(aplicacion.getCreadaEn()),
                Fechas.aMillis(aplicacion.getVenceEn()),
                vigencia(aplicacion),
                codigo);
    }

    private int vigencia(Aplicacion aplicacion) {
        return aplicacion.getVigenciaMinutos() == null
                ? MINUTOS_VIGENCIA_POR_DEFECTO
                : aplicacion.getVigenciaMinutos();
    }

    private Aplicacion buscar(Long id) {
        return aplicacionRepository.findDetalleById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("aplicación", id));
    }

    private CodigoGenerado generarCodigoUnico() {
        for (int intento = 0; intento < 10; intento++) {
            String codigo = codigoService.generar();
            String normalizado = codigoService.normalizar(codigo);
            String hash = codigoService.hash(normalizado);
            if (!aplicacionRepository.existsByCodigoHash(hash)) {
                return new CodigoGenerado(codigo, hash, codigoService.prefijo(normalizado));
            }
        }
        throw new IllegalStateException("No se pudo generar un código único");
    }

    private record CodigoGenerado(String codigo, String hash, String prefijo) {
    }
}
