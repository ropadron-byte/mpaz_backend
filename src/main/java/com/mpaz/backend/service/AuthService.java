package com.mpaz.backend.service;

import com.mpaz.backend.dto.LoginRequest;
import com.mpaz.backend.dto.LoginResponse;
import com.mpaz.backend.dto.PerfilRequest;
import com.mpaz.backend.dto.UsuarioResponse;
import com.mpaz.backend.entity.Usuario;
import com.mpaz.backend.exception.ReglaNegocioException;
import com.mpaz.backend.repository.UsuarioRepository;
import com.mpaz.backend.security.JwtService;
import com.mpaz.backend.util.DtoMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuditoriaService auditoriaService;
    private final UsuarioActualService usuarioActualService;

    @Transactional
    public LoginResponse login(LoginRequest request) {
        Usuario usuario = usuarioRepository.findByNombreUsuario(request.usuario().trim())
                .orElseThrow(() -> new BadCredentialsException("Usuario o contraseña incorrectos"));

        if (!Boolean.TRUE.equals(usuario.getActivo())
                || !passwordEncoder.matches(request.contrasena(), usuario.getHashContrasena())) {
            throw new BadCredentialsException("Usuario o contraseña incorrectos");
        }

        String token = jwtService.generarTokenPsicologo(usuario);
        auditoriaService.registrar(usuario, null, "INICIO_SESION",
                "Inicio de sesión del psicólogo " + usuario.getNombreUsuario());

        return new LoginResponse(token, "Bearer", jwtService.getExpiracionPsicologoMs(),
                DtoMapper.usuario(usuario));
    }

    @Transactional(readOnly = true)
    public UsuarioResponse perfil() {
        return DtoMapper.usuario(usuarioActualService.obtener());
    }

    @Transactional
    public UsuarioResponse actualizarPerfil(PerfilRequest request) {
        Usuario usuario = usuarioActualService.obtener();

        if (request.nombreVisible() != null) {
            String nombre = request.nombreVisible().trim();
            if (nombre.isEmpty()) {
                throw new ReglaNegocioException("El nombre visible no puede estar vacío");
            }
            usuario.setNombreVisible(nombre);
        }

        if (request.contrasenaNueva() != null && !request.contrasenaNueva().isBlank()) {
            if (request.contrasenaActual() == null
                    || !passwordEncoder.matches(request.contrasenaActual(), usuario.getHashContrasena())) {
                throw new ReglaNegocioException("La contraseña actual no es correcta");
            }
            usuario.setHashContrasena(passwordEncoder.encode(request.contrasenaNueva()));
        }

        usuarioRepository.save(usuario);
        auditoriaService.registrar(usuario, null, "ACTUALIZAR_PERFIL", "Perfil del psicólogo actualizado");
        return DtoMapper.usuario(usuario);
    }

    /**
     * El token es stateless: el servidor no puede invalidarlo. El cierre de sesión
     * consiste en que el cliente borra el token y en dejar el evento en auditoría.
     */
    @Transactional
    public void cerrarSesion() {
        Usuario usuario = usuarioActualService.obtener();
        auditoriaService.registrar(usuario, null, "CIERRE_SESION",
                "Cierre de sesión del psicólogo " + usuario.getNombreUsuario());
    }
}
