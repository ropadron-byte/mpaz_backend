package com.mpaz.backend.service;

import com.mpaz.backend.dto.LoginRequest;
import com.mpaz.backend.dto.LoginResponse;
import com.mpaz.backend.dto.PerfilRequest;
import com.mpaz.backend.dto.UsuarioResponse;
import com.mpaz.backend.entity.Usuario;
import com.mpaz.backend.exception.ReglaNegocioException;
import com.mpaz.backend.repository.UsuarioRepository;
import com.mpaz.backend.security.JwtService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private JwtService jwtService;
    @Mock
    private AuditoriaService auditoriaService;
    @Mock
    private UsuarioActualService usuarioActualService;

    @InjectMocks
    private AuthService authService;

    @Test
    void loginCorrectoDevuelveTokenYRegistraAuditoria() {
        Usuario usuario = usuario("hash-bcrypt");
        when(usuarioRepository.findByNombreUsuario("psic.demo")).thenReturn(Optional.of(usuario));
        when(passwordEncoder.matches("demo1234", "hash-bcrypt")).thenReturn(true);
        when(jwtService.generarTokenPsicologo(usuario)).thenReturn("token-jwt");
        when(jwtService.getExpiracionPsicologoMs()).thenReturn(28_800_000L);

        LoginResponse respuesta = authService.login(new LoginRequest("psic.demo", "demo1234"));

        assertEquals("token-jwt", respuesta.token());
        assertEquals("Bearer", respuesta.tipo());
        assertEquals(28_800_000L, respuesta.expiraEn());
        assertEquals("psic.demo", respuesta.usuario().nombreUsuario());
        verify(auditoriaService).registrar(eq(usuario), isNull(), eq("INICIO_SESION"), anyString());
    }

    @Test
    void loginConClaveIncorrectaFalla() {
        when(usuarioRepository.findByNombreUsuario("psic.demo"))
                .thenReturn(Optional.of(usuario("hash-bcrypt")));
        when(passwordEncoder.matches("mala", "hash-bcrypt")).thenReturn(false);

        assertThrows(BadCredentialsException.class,
                () -> authService.login(new LoginRequest("psic.demo", "mala")));
    }

    @Test
    void usuarioInactivoNoPuedeEntrar() {
        Usuario usuario = usuario("hash-bcrypt");
        usuario.setActivo(false);
        when(usuarioRepository.findByNombreUsuario("psic.demo")).thenReturn(Optional.of(usuario));

        assertThrows(BadCredentialsException.class,
                () -> authService.login(new LoginRequest("psic.demo", "demo1234")));
    }

    @Test
    void actualizarPerfilExigeLaClaveActualParaCambiarla() {
        Usuario usuario = usuario("hash-bcrypt");
        when(usuarioActualService.obtener()).thenReturn(usuario);
        when(passwordEncoder.matches("mala", "hash-bcrypt")).thenReturn(false);

        assertThrows(ReglaNegocioException.class, () -> authService.actualizarPerfil(
                new PerfilRequest(null, "mala", "NuevaClave123")));
    }

    @Test
    void actualizarPerfilCambiaNombreYClave() {
        Usuario usuario = usuario("hash-bcrypt");
        when(usuarioActualService.obtener()).thenReturn(usuario);
        when(passwordEncoder.matches("demo1234", "hash-bcrypt")).thenReturn(true);
        when(passwordEncoder.encode("NuevaClave123")).thenReturn("nuevo-hash");

        UsuarioResponse respuesta = authService.actualizarPerfil(
                new PerfilRequest("Psic. Nuevo", "demo1234", "NuevaClave123"));

        assertEquals("Psic. Nuevo", respuesta.nombreVisible());
        assertEquals("nuevo-hash", usuario.getHashContrasena());
        verify(usuarioRepository).save(usuario);
    }

    private Usuario usuario(String hash) {
        Usuario usuario = new Usuario();
        usuario.setId(1L);
        usuario.setNombreUsuario("psic.demo");
        usuario.setNombreVisible("Psic. Demo");
        usuario.setHashContrasena(hash);
        usuario.setActivo(true);
        return usuario;
    }
}
