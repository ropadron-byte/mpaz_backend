package com.mpaz.backend.service;

import com.mpaz.backend.entity.Aplicacion;
import com.mpaz.backend.entity.EstadoAplicacion;
import com.mpaz.backend.entity.Estudiante;
import com.mpaz.backend.entity.Instrumento;
import com.mpaz.backend.entity.Observacion;
import com.mpaz.backend.entity.Pregunta;
import com.mpaz.backend.entity.Respuesta;
import com.mpaz.backend.entity.Usuario;
import com.mpaz.backend.repository.AplicacionRepository;
import com.mpaz.backend.repository.EstudianteRepository;
import com.mpaz.backend.repository.InstrumentoRepository;
import com.mpaz.backend.repository.ObservacionRepository;
import com.mpaz.backend.repository.RespuestaRepository;
import com.mpaz.backend.repository.UsuarioRepository;
import com.mpaz.backend.security.CodigoService;
import com.mpaz.backend.util.Fechas;
import com.mpaz.backend.util.Puntaje;
import com.mpaz.backend.util.PuntajeCalculator;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Datos de demostración con fechas relativas. Se ejecuta al arrancar la aplicación.
 * El psicólogo y las aplicaciones se crean con BCrypt y códigos hasheados, algo que
 * no se puede hacer desde una migración SQL.
 */
@Service
@RequiredArgsConstructor
public class DatosInicialesService {

    private static final String ESTUDIANTE_DEMO_PENDIENTE = "EST-004";

    private final UsuarioRepository usuarioRepository;
    private final EstudianteRepository estudianteRepository;
    private final InstrumentoRepository instrumentoRepository;
    private final AplicacionRepository aplicacionRepository;
    private final RespuestaRepository respuestaRepository;
    private final ObservacionRepository observacionRepository;
    private final CodigoService codigoService;
    private final PuntajeCalculator puntajeCalculator;
    private final PasswordEncoder passwordEncoder;

    @Value("${mpaz.demo.habilitado:true}")
    private boolean habilitado;

    @Value("${mpaz.demo.psicologo-usuario}")
    private String psicologoUsuario;

    @Value("${mpaz.demo.psicologo-password}")
    private String psicologoPassword;

    @Value("${mpaz.demo.psicologo-nombre}")
    private String psicologoNombre;

    /**
     * @return el código del estudiante pendiente cuando se generó en este arranque,
     * para mostrarlo una sola vez en el log.
     */
    @Transactional
    public Optional<String> inicializar() {
        if (!habilitado) {
            return Optional.empty();
        }

        Usuario psicologo = asegurarPsicologo();

        if (aplicacionRepository.count() > 0) {
            return renovarCodigoDemoVencido(psicologo);
        }

        Instrumento habitos = instrumento("Hábitos de estudio (ficticio)");
        Instrumento escalaA = instrumento("Escala simulada A");
        LocalDateTime ahora = Fechas.ahora();

        // EST-001: en desarrollo, con 8 de 12 respuestas.
        Aplicacion enDesarrollo = crearAplicacion(habitos, "EST-001", ahora.minusMinutes(25),
                true, EstadoAplicacion.EN_DESARROLLO, ahora.minusMinutes(20), null).aplicacion();
        guardarRespuestas(enDesarrollo, habitos, 8, ahora.minusMinutes(18));

        // EST-002: finalizada, con todas las respuestas y puntaje de prueba.
        Aplicacion finalizada = crearAplicacion(habitos, "EST-002", ahora.minusHours(3),
                true, EstadoAplicacion.FINALIZADA, ahora.minusHours(2).minusMinutes(55),
                ahora.minusHours(2).minusMinutes(30)).aplicacion();
        List<Respuesta> respuestasFinalizada = guardarRespuestas(
                finalizada, habitos, habitos.getPreguntas().size(), ahora.minusHours(2).minusMinutes(40));
        guardarPuntaje(finalizada, habitos, respuestasFinalizada);

        // EST-003: revisada, con una observación ficticia del psicólogo.
        Aplicacion revisada = crearAplicacion(escalaA, "EST-003", ahora.minusDays(1),
                true, EstadoAplicacion.REVISADA, ahora.minusDays(1).plusMinutes(10),
                ahora.minusDays(1).plusMinutes(35)).aplicacion();
        List<Respuesta> respuestasRevisada = guardarRespuestas(
                revisada, escalaA, escalaA.getPreguntas().size(), ahora.minusDays(1).plusMinutes(20));
        guardarPuntaje(revisada, escalaA, respuestasRevisada);
        guardarObservacion(revisada, psicologo, ahora.minusDays(1).plusMinutes(50));

        // EST-004: pendiente, con un código vigente que se muestra una sola vez.
        AplicacionDemo pendiente = crearAplicacion(habitos, ESTUDIANTE_DEMO_PENDIENTE, ahora,
                false, EstadoAplicacion.PENDIENTE, null, null);

        return Optional.of(pendiente.codigo());
    }

    private Usuario asegurarPsicologo() {
        return usuarioRepository.findByNombreUsuario(psicologoUsuario).orElseGet(() -> {
            if (psicologoPassword == null || psicologoPassword.length() < 8) {
                throw new IllegalStateException(
                        "La contraseña de demostración debe tener al menos 8 caracteres");
            }
            Usuario usuario = new Usuario();
            usuario.setNombreUsuario(psicologoUsuario);
            usuario.setNombreVisible(psicologoNombre);
            usuario.setHashContrasena(passwordEncoder.encode(psicologoPassword));
            usuario.setActivo(true);
            usuario.setCreadoEn(Fechas.ahora());
            return usuarioRepository.save(usuario);
        });
    }

    private Optional<String> renovarCodigoDemoVencido(Usuario psicologo) {
        Optional<Aplicacion> demo = aplicacionRepository
                .findFirstByEstudiante_IdAndEstadoOrderByCreadaEnDesc(
                        ESTUDIANTE_DEMO_PENDIENTE, EstadoAplicacion.PENDIENTE);
        if (demo.isEmpty() || Boolean.TRUE.equals(demo.get().getUsado())) {
            return Optional.empty();
        }

        Aplicacion aplicacion = demo.get();
        if (Fechas.ahora().isBefore(aplicacion.getVenceEn())) {
            return Optional.empty();
        }

        String codigo = generarCodigo(aplicacion);
        aplicacion.setVenceEn(Fechas.ahora().plusMinutes(
                AplicacionService.MINUTOS_VIGENCIA_POR_DEFECTO));
        aplicacionRepository.save(aplicacion);

        return Optional.of(codigo);
    }

    private AplicacionDemo crearAplicacion(Instrumento instrumento, String estudianteId,
                                           LocalDateTime creadaEn, boolean usado,
                                           EstadoAplicacion estado, LocalDateTime inicio,
                                           LocalDateTime fin) {
        Estudiante estudiante = estudianteRepository.findById(estudianteId)
                .orElseThrow(() -> new IllegalStateException(
                        "Falta el estudiante de demostración " + estudianteId));

        Aplicacion aplicacion = new Aplicacion();
        aplicacion.setInstrumento(instrumento);
        aplicacion.setEstudiante(estudiante);
        aplicacion.setCreadaEn(creadaEn);
        aplicacion.setVenceEn(creadaEn.plusMinutes(AplicacionService.MINUTOS_VIGENCIA_POR_DEFECTO));
        aplicacion.setVigenciaMinutos(AplicacionService.MINUTOS_VIGENCIA_POR_DEFECTO);
        aplicacion.setUsado(usado);
        aplicacion.setEstado(estado);
        aplicacion.setInicio(inicio);
        aplicacion.setFin(fin);
        String codigo = generarCodigo(aplicacion);
        return new AplicacionDemo(aplicacionRepository.save(aplicacion), codigo);
    }

    /** Genera y asigna un código nuevo. Devuelve el código completo, que no se guarda. */
    private String generarCodigo(Aplicacion aplicacion) {
        for (int intento = 0; intento < 10; intento++) {
            String codigo = codigoService.generar();
            String normalizado = codigoService.normalizar(codigo);
            String hash = codigoService.hash(normalizado);
            if (!aplicacionRepository.existsByCodigoHash(hash)) {
                aplicacion.setCodigoHash(hash);
                aplicacion.setCodigoPrefijo(codigoService.prefijo(normalizado));
                return codigo;
            }
        }
        throw new IllegalStateException("No se pudo generar un código único para los datos demo");
    }

    private List<Respuesta> guardarRespuestas(Aplicacion aplicacion, Instrumento instrumento,
                                              int cantidad, LocalDateTime desde) {
        List<Respuesta> respuestas = new ArrayList<>();
        int totalOpciones = instrumento.getOpciones().size();

        for (int indice = 0; indice < cantidad && indice < instrumento.getPreguntas().size(); indice++) {
            Pregunta pregunta = instrumento.getPreguntas().get(indice);
            Respuesta respuesta = new Respuesta();
            respuesta.setAplicacion(aplicacion);
            respuesta.setPregunta(pregunta);
            respuesta.setOpcionIndex(indice % totalOpciones);
            respuesta.setRespondidaEn(desde.plusMinutes(indice));
            respuestas.add(respuesta);
        }
        return respuestaRepository.saveAll(respuestas);
    }

    private void guardarPuntaje(Aplicacion aplicacion, Instrumento instrumento,
                                List<Respuesta> respuestas) {
        Optional<Puntaje> puntaje = puntajeCalculator.calcular(instrumento, respuestas);
        puntaje.ifPresent(valor -> {
            aplicacion.setPuntajeObtenido(valor.obtenido());
            aplicacion.setPuntajeMaximo(valor.maximo());
            aplicacionRepository.save(aplicacion);
        });
    }

    private void guardarObservacion(Aplicacion aplicacion, Usuario psicologo, LocalDateTime creadaEn) {
        Observacion observacion = new Observacion();
        observacion.setAplicacion(aplicacion);
        observacion.setUsuario(psicologo);
        observacion.setTexto(
                "Observación de demostración: aplicación revisada con datos ficticios. "
                        + "Este puntaje es de prueba y no constituye una interpretación profesional.");
        observacion.setCreadaEn(creadaEn);
        observacionRepository.save(observacion);
    }

    private Instrumento instrumento(String nombre) {
        return instrumentoRepository.findFirstByNombre(nombre)
                .orElseThrow(() -> new IllegalStateException(
                        "Falta el instrumento de demostración '" + nombre + "'"));
    }

    private record AplicacionDemo(Aplicacion aplicacion, String codigo) {
    }
}
