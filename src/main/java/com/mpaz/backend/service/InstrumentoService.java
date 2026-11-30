package com.mpaz.backend.service;

import com.mpaz.backend.dto.InstrumentoDetalleResponse;
import com.mpaz.backend.dto.InstrumentoRequest;
import com.mpaz.backend.dto.InstrumentoResumenResponse;
import com.mpaz.backend.dto.OpcionRequest;
import com.mpaz.backend.dto.PreguntaRequest;
import com.mpaz.backend.entity.EstadoAplicacion;
import com.mpaz.backend.entity.EstadoInstrumento;
import com.mpaz.backend.entity.Instrumento;
import com.mpaz.backend.entity.OpcionInstrumento;
import com.mpaz.backend.entity.Pregunta;
import com.mpaz.backend.entity.Usuario;
import com.mpaz.backend.exception.RecursoNoEncontradoException;
import com.mpaz.backend.exception.ReglaNegocioException;
import com.mpaz.backend.repository.AplicacionRepository;
import com.mpaz.backend.repository.InstrumentoRepository;
import com.mpaz.backend.util.DtoMapper;
import com.mpaz.backend.util.Fechas;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class InstrumentoService {

    private final InstrumentoRepository instrumentoRepository;
    private final AplicacionRepository aplicacionRepository;
    private final AuditoriaService auditoriaService;
    private final UsuarioActualService usuarioActualService;

    @Transactional(readOnly = true)
    public List<InstrumentoResumenResponse> listar(EstadoInstrumento estado) {
        List<Instrumento> instrumentos = estado == null
                ? instrumentoRepository.findAllByOrderByNombreAsc()
                : instrumentoRepository.findByEstadoOrderByNombreAsc(estado);

        return instrumentos.stream()
                .map(instrumento -> DtoMapper.instrumentoResumen(instrumento, instrumento.getPreguntas().size()))
                .toList();
    }

    @Transactional
    public InstrumentoDetalleResponse detalle(Long id) {
        Instrumento instrumento = buscarDetalle(id);
        auditoriaService.registrar("CONSULTA_INSTRUMENTO",
                "Consultó el instrumento " + instrumento.getId() + " · " + instrumento.getNombre());
        return DtoMapper.instrumentoDetalle(instrumento);
    }

    @Transactional
    public InstrumentoDetalleResponse crear(InstrumentoRequest request) {
        validar(request);

        Usuario psicologo = usuarioActualService.obtener();
        Instrumento instrumento = new Instrumento();
        copiarCampos(instrumento, request);
        instrumento.setCreadoPor(psicologo);
        instrumento.setCreadoEn(Fechas.ahora());
        instrumento.setActualizadoEn(Fechas.ahora());

        instrumentoRepository.save(instrumento);
        auditoriaService.registrar(psicologo, null, "CREAR_INSTRUMENTO",
                "Creó el instrumento " + instrumento.getId() + " · " + instrumento.getNombre());
        return DtoMapper.instrumentoDetalle(instrumento);
    }

    @Transactional
    public InstrumentoDetalleResponse actualizar(Long id, InstrumentoRequest request) {
        Instrumento instrumento = buscarDetalle(id);

        if (aplicacionRepository.existsByInstrumento_IdAndEstadoNot(id, EstadoAplicacion.PENDIENTE)) {
            throw new ReglaNegocioException(
                    "No se puede modificar este instrumento: ya tiene aplicaciones en desarrollo, finalizadas o revisadas. "
                            + "Crea un instrumento nuevo para no alterar resultados históricos.");
        }

        validar(request);

        // Se eliminan las alternativas e ítems anteriores antes de insertar los nuevos para
        // respetar las restricciones únicas (instrumento_id, orden).
        instrumento.getOpciones().clear();
        instrumento.getPreguntas().clear();
        instrumentoRepository.flush();

        copiarCampos(instrumento, request);
        instrumento.setActualizadoEn(Fechas.ahora());
        instrumentoRepository.save(instrumento);

        auditoriaService.registrar("ACTUALIZAR_INSTRUMENTO",
                "Actualizó el instrumento " + instrumento.getId() + " · " + instrumento.getNombre());
        return DtoMapper.instrumentoDetalle(instrumento);
    }

    private Instrumento buscarDetalle(Long id) {
        return instrumentoRepository.findDetalleById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("instrumento", id));
    }

    private void validar(InstrumentoRequest request) {
        if (Boolean.TRUE.equals(request.permitePuntaje())) {
            if (request.reglaDescripcion() == null || request.reglaDescripcion().isBlank()) {
                throw new ReglaNegocioException(
                        "Si el instrumento permite puntaje, debes describir la regla de puntuación");
            }
            boolean hayPuntos = request.opciones().stream()
                    .anyMatch(opcion -> opcion.puntos() != null && opcion.puntos() > 0);
            if (!hayPuntos) {
                throw new ReglaNegocioException(
                        "Si el instrumento permite puntaje, al menos una opción debe sumar puntos");
            }
        }
    }

    private void copiarCampos(Instrumento instrumento, InstrumentoRequest request) {
        instrumento.setNombre(request.nombre().trim());
        instrumento.setTipo(request.tipo().trim());
        instrumento.setNivelEdad(request.nivelEdad().trim());
        instrumento.setMinutos(request.minutos());
        instrumento.setEscalaTexto(request.escalaTexto().trim());
        instrumento.setEstado(request.estado());
        instrumento.setInstrucciones(request.instrucciones().trim());
        instrumento.setPermitePuntaje(request.permitePuntaje());
        instrumento.setReglaDescripcion(Boolean.TRUE.equals(request.permitePuntaje())
                ? request.reglaDescripcion().trim()
                : null);

        int ordenOpcion = 1;
        for (OpcionRequest opcionRequest : request.opciones()) {
            OpcionInstrumento opcion = new OpcionInstrumento();
            opcion.setOrden(ordenOpcion++);
            opcion.setTexto(opcionRequest.texto().trim());
            opcion.setPuntos(opcionRequest.puntos());
            instrumento.agregarOpcion(opcion);
        }

        int ordenPregunta = 1;
        for (PreguntaRequest preguntaRequest : request.preguntas()) {
            Pregunta pregunta = new Pregunta();
            pregunta.setOrden(ordenPregunta++);
            pregunta.setTexto(preguntaRequest.texto().trim());
            instrumento.agregarPregunta(pregunta);
        }
    }
}
