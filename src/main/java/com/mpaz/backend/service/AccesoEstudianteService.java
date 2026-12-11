package com.mpaz.backend.service;

import com.mpaz.backend.dto.AccesoRequest;
import com.mpaz.backend.dto.AccesoResponse;
import com.mpaz.backend.entity.Aplicacion;
import com.mpaz.backend.entity.EstadoAplicacion;
import com.mpaz.backend.entity.Instrumento;
import com.mpaz.backend.exception.CodigoAccesoException;
import com.mpaz.backend.exception.RecursoNoEncontradoException;
import com.mpaz.backend.repository.AplicacionRepository;
import com.mpaz.backend.repository.InstrumentoRepository;
import com.mpaz.backend.security.CodigoService;
import com.mpaz.backend.security.JwtService;
import com.mpaz.backend.util.DtoMapper;
import com.mpaz.backend.util.Fechas;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AccesoEstudianteService {

    private final AplicacionRepository aplicacionRepository;
    private final InstrumentoRepository instrumentoRepository;
    private final CodigoService codigoService;
    private final JwtService jwtService;
    private final AuditoriaService auditoriaService;

    /**
     * Canjea el código por un token de una sola aplicación. El token no identifica
     * a la persona ni permite leer resultados: solo responder esa actividad.
     *
     * <p>La vigencia del código solo limita el primer ingreso. Si la actividad ya
     * está en desarrollo, el estudiante puede volver a entrar con el mismo código
     * sin importar cuándo lo hizo por primera vez.</p>
     */
    @Transactional
    public AccesoResponse acceder(AccesoRequest request) {
        String normalizado = codigoService.normalizar(request.codigo());
        if (normalizado.length() != 9) {
            throw new CodigoAccesoException(CodigoAccesoException.Motivo.INVALIDO);
        }

        Aplicacion aplicacion = aplicacionRepository
                .findByCodigoHash(codigoService.hash(normalizado))
                .orElseThrow(() -> new CodigoAccesoException(CodigoAccesoException.Motivo.INVALIDO));

        if (aplicacion.getEstado() == EstadoAplicacion.FINALIZADA
                || aplicacion.getEstado() == EstadoAplicacion.REVISADA) {
            throw new CodigoAccesoException(CodigoAccesoException.Motivo.FINALIZADA);
        }

        // Si ya está en desarrollo, se permite reingresar con el mismo código para continuar.
        if (aplicacion.getEstado() == EstadoAplicacion.EN_DESARROLLO) {
            return responder(aplicacion, "REINGRESO_ESTUDIANTE",
                    "El estudiante reingresó con el código " + aplicacion.getCodigoPrefijo());
        }

        if (Boolean.TRUE.equals(aplicacion.getUsado())) {
            throw new CodigoAccesoException(CodigoAccesoException.Motivo.USADO);
        }

        if (!Fechas.ahora().isBefore(aplicacion.getVenceEn())) {
            throw new CodigoAccesoException(CodigoAccesoException.Motivo.VENCIDO);
        }

        return responder(aplicacion, "ACCESO_ESTUDIANTE",
                "Código " + aplicacion.getCodigoPrefijo() + " validado por el estudiante");
    }

    private AccesoResponse responder(Aplicacion aplicacion, String accion, String detalle) {
        Instrumento instrumento = instrumentoRepository.findDetalleById(aplicacion.getInstrumento().getId())
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "instrumento", aplicacion.getInstrumento().getId()));

        String token = jwtService.generarTokenEstudiante(aplicacion.getId());
        long expiraEn = System.currentTimeMillis() + jwtService.getExpiracionEstudianteMs();

        // En la auditoría solo se guarda el prefijo del código, nunca el código completo.
        auditoriaService.registrar(null, aplicacion, accion, detalle);

        return new AccesoResponse(
                token,
                "Bearer",
                expiraEn,
                aplicacion.getId(),
                aplicacion.getEstado(),
                DtoMapper.estudiante(aplicacion.getEstudiante()),
                DtoMapper.instrumentoEstudiante(instrumento));
    }
}
