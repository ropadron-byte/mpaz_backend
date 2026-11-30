package com.mpaz.backend.service;

import com.mpaz.backend.dto.AuditoriaResponse;
import com.mpaz.backend.dto.PageResponse;
import com.mpaz.backend.entity.Aplicacion;
import com.mpaz.backend.entity.Auditoria;
import com.mpaz.backend.entity.Usuario;
import com.mpaz.backend.repository.AuditoriaRepository;
import com.mpaz.backend.util.DtoMapper;
import com.mpaz.backend.util.Fechas;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuditoriaService {

    private final AuditoriaRepository auditoriaRepository;
    private final UsuarioActualService usuarioActualService;

    /** Registra una acción del psicólogo autenticado. */
    @Transactional
    public void registrar(String accion, String detalle) {
        registrar(usuarioActualService.optional().orElse(null), null, accion, detalle);
    }

    /** Registra una acción con el usuario y la aplicación explícitos (incluye acciones del estudiante). */
    @Transactional
    public void registrar(Usuario usuario, Aplicacion aplicacion, String accion, String detalle) {
        Auditoria auditoria = new Auditoria();
        auditoria.setUsuario(usuario);
        auditoria.setAplicacion(aplicacion);
        auditoria.setAccion(accion);
        auditoria.setDetalle(detalle);
        auditoria.setCreadaEn(Fechas.ahora());
        auditoriaRepository.save(auditoria);
    }

    @Transactional(readOnly = true)
    public PageResponse<AuditoriaResponse> listar(int pagina, int tamanio) {
        Pageable pageable = PageRequest.of(Math.max(pagina, 0), Math.min(Math.max(tamanio, 1), 100));
        return PageResponse.de(auditoriaRepository.findAllByOrderByCreadaEnDesc(pageable)
                .map(DtoMapper::auditoria));
    }
}
