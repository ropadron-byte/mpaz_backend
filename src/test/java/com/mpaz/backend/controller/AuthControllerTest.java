package com.mpaz.backend.controller;

import com.mpaz.backend.dto.LoginResponse;
import com.mpaz.backend.dto.UsuarioResponse;
import com.mpaz.backend.security.JwtService;
import com.mpaz.backend.security.SecurityConfig;
import com.mpaz.backend.service.AuthService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AuthController.class)
@Import(SecurityConfig.class)
@ActiveProfiles("test")
class AuthControllerTest {

    private static final String LOGIN_OK = """
            { "usuario": "psic.demo", "contrasena": "demo1234" }
            """;

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AuthService authService;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private UserDetailsService userDetailsService;

    @Test
    void loginCorrectoDevuelveTokenYPerfil() throws Exception {
        when(authService.login(any())).thenReturn(new LoginResponse(
                "jwt-de-prueba", "Bearer", 28_800_000L,
                new UsuarioResponse(1L, "psic.demo", "Psic. Demo")));

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON).content(LOGIN_OK))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value("jwt-de-prueba"))
                .andExpect(jsonPath("$.tipo").value("Bearer"))
                .andExpect(jsonPath("$.usuario.nombreUsuario").value("psic.demo"));
    }

    @Test
    void credencialesIncorrectasDevuelven401ConCodigo() throws Exception {
        when(authService.login(any())).thenThrow(new BadCredentialsException("mal"));

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON).content(LOGIN_OK))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.codigo").value("CREDENCIALES_INVALIDAS"));
    }

    @Test
    void loginConCamposVaciosDevuelve400ConDetalle() throws Exception {
        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{ \"usuario\": \"\", \"contrasena\": \"\" }"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("DATOS_INVALIDOS"))
                .andExpect(jsonPath("$.detalles.usuario").exists())
                .andExpect(jsonPath("$.detalles.contrasena").exists());
    }

    @Test
    void perfilSinSesionDevuelve401() throws Exception {
        mockMvc.perform(get("/api/v1/auth/perfil"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void psicologoPuedeVerSuPerfil() throws Exception {
        when(authService.perfil())
                .thenReturn(new UsuarioResponse(1L, "psic.demo", "Psic. Demo"));

        mockMvc.perform(get("/api/v1/auth/perfil").with(user("psic.demo").roles("PSICOLOGO")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombreVisible").value("Psic. Demo"));
    }

    @Test
    void estudianteNoPuedeVerElPerfilDelPsicologo() throws Exception {
        mockMvc.perform(get("/api/v1/auth/perfil").with(user("est-001").roles("ESTUDIANTE")))
                .andExpect(status().isForbidden());
    }
}
