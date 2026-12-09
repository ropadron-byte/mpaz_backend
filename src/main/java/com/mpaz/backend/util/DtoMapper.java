package com.mpaz.backend.util;

import com.mpaz.backend.dto.AuditoriaResponse;
import com.mpaz.backend.dto.CursoResponse;
import com.mpaz.backend.dto.EstudianteDetalleResponse;
import com.mpaz.backend.dto.EstudianteResponse;
import com.mpaz.backend.dto.InstrumentoDetalleResponse;
import com.mpaz.backend.dto.InstrumentoEstudianteResponse;
import com.mpaz.backend.dto.InstrumentoResumenResponse;
import com.mpaz.backend.dto.InstrumentoRevisionResponse;
import com.mpaz.backend.dto.ObservacionResponse;
import com.mpaz.backend.dto.OpcionResponse;
import com.mpaz.backend.dto.PreguntaResponse;
import com.mpaz.backend.dto.UsuarioResponse;
import com.mpaz.backend.entity.Auditoria;
import com.mpaz.backend.entity.Curso;
import com.mpaz.backend.entity.Estudiante;
import com.mpaz.backend.entity.Instrumento;
import com.mpaz.backend.entity.Observacion;
import com.mpaz.backend.entity.OpcionInstrumento;
import com.mpaz.backend.entity.Pregunta;
import com.mpaz.backend.entity.Usuario;

import java.util.List;

/** Conversión centralizada de entidades a DTOs. Evita repetir el mapa en cada servicio. */
public final class DtoMapper {

    private DtoMapper() {
    }

    public static UsuarioResponse usuario(Usuario usuario) {
        return new UsuarioResponse(usuario.getId(), usuario.getNombreUsuario(), usuario.getNombreVisible());
    }

    public static EstudianteResponse estudiante(Estudiante estudiante) {
        return new EstudianteResponse(
                estudiante.getId(),
                estudiante.getNombre(),
                estudiante.getCurso().getNombre());
    }

    public static EstudianteDetalleResponse estudianteDetalle(Estudiante estudiante) {
        return new EstudianteDetalleResponse(
                estudiante.getId(),
                estudiante.getNombre(),
                estudiante.getRut(),
                estudiante.getEdad(),
                estudiante.getDiagnostico(),
                estudiante.getAntecedentePie(),
                estudiante.getCurso().getId(),
                estudiante.getCurso().getNombre());
    }

    public static CursoResponse curso(Curso curso) {
        return new CursoResponse(curso.getId(), curso.getNombre());
    }

    public static List<OpcionResponse> opciones(Instrumento instrumento) {
        return instrumento.getOpciones().stream()
                .map(opcion -> new OpcionResponse(opcion.getOrden(), opcion.getTexto(), opcion.getPuntos()))
                .toList();
    }

    public static List<String> textosOpciones(Instrumento instrumento) {
        return instrumento.getOpciones().stream()
                .map(OpcionInstrumento::getTexto)
                .toList();
    }

    public static List<PreguntaResponse> preguntas(Instrumento instrumento) {
        return instrumento.getPreguntas().stream()
                .map(pregunta -> new PreguntaResponse(pregunta.getId(), pregunta.getOrden(), pregunta.getTexto()))
                .toList();
    }

    public static InstrumentoResumenResponse instrumentoResumen(Instrumento instrumento, int totalPreguntas) {
        return new InstrumentoResumenResponse(
                instrumento.getId(),
                instrumento.getNombre(),
                instrumento.getTipo(),
                instrumento.getNivelEdad(),
                instrumento.getMinutos(),
                instrumento.getEstado(),
                Boolean.TRUE.equals(instrumento.getPermitePuntaje()),
                totalPreguntas);
    }

    public static InstrumentoDetalleResponse instrumentoDetalle(Instrumento instrumento) {
        return new InstrumentoDetalleResponse(
                instrumento.getId(),
                instrumento.getNombre(),
                instrumento.getTipo(),
                instrumento.getNivelEdad(),
                instrumento.getMinutos(),
                instrumento.getEscalaTexto(),
                instrumento.getEstado(),
                instrumento.getInstrucciones(),
                Boolean.TRUE.equals(instrumento.getPermitePuntaje()),
                instrumento.getReglaDescripcion(),
                opciones(instrumento),
                preguntas(instrumento));
    }

    public static InstrumentoEstudianteResponse instrumentoEstudiante(Instrumento instrumento) {
        return new InstrumentoEstudianteResponse(
                instrumento.getId(),
                instrumento.getNombre(),
                instrumento.getTipo(),
                instrumento.getNivelEdad(),
                instrumento.getMinutos(),
                instrumento.getEscalaTexto(),
                instrumento.getInstrucciones(),
                instrumento.getPreguntas().size());
    }

    public static InstrumentoRevisionResponse instrumentoRevision(Instrumento instrumento) {
        return new InstrumentoRevisionResponse(
                instrumento.getId(),
                instrumento.getNombre(),
                instrumento.getTipo(),
                instrumento.getNivelEdad(),
                instrumento.getMinutos(),
                instrumento.getEscalaTexto(),
                instrumento.getInstrucciones(),
                Boolean.TRUE.equals(instrumento.getPermitePuntaje()),
                instrumento.getReglaDescripcion());
    }

    public static ObservacionResponse observacion(Observacion observacion) {
        return new ObservacionResponse(
                observacion.getTexto(),
                Fechas.aMillis(observacion.getCreadaEn()),
                observacion.getUsuario().getNombreVisible());
    }

    public static AuditoriaResponse auditoria(Auditoria auditoria) {
        return new AuditoriaResponse(
                auditoria.getId(),
                Fechas.aMillis(auditoria.getCreadaEn()),
                auditoria.getUsuario() == null ? "Sistema" : auditoria.getUsuario().getNombreVisible(),
                auditoria.getAplicacion() == null ? null : auditoria.getAplicacion().getId(),
                auditoria.getAccion(),
                auditoria.getDetalle());
    }

    public static PreguntaResponse pregunta(Pregunta pregunta) {
        return new PreguntaResponse(pregunta.getId(), pregunta.getOrden(), pregunta.getTexto());
    }
}
