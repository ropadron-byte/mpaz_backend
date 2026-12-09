package com.mpaz.backend.controller;

import com.mpaz.backend.dto.AccesoResponse;
import com.mpaz.backend.dto.ActividadResponse;
import com.mpaz.backend.dto.EstudianteResponse;
import com.mpaz.backend.dto.InstrumentoEstudianteResponse;
import com.mpaz.backend.dto.ResumenAplicacionesResponse;
import com.mpaz.backend.dto.RespuestaResponse;
import com.mpaz.backend.entity.EstadoAplicacion;
import com.mpaz.backend.security.JwtService;
import com.mpaz.backend.security.SecurityConfig;
import com.mpaz.backend.security.StudentPrincipal;
import com.mpaz.backend.service.AccesoEstudianteService;
import com.mpaz.backend.service.ActividadEstudianteService;
import com.mpaz.backend.service.AplicacionService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest({AplicacionController.class, AccesoEstudianteController.class,
        ActividadEstudianteController.class})
@Import(SecurityConfig.class)
@ActiveProfiles("test")
class SeguridadApiTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AplicacionService aplicacionService;
    @MockitoBean
    private AccesoEstudianteService accesoEstudianteService;
    @MockitoBean
    private ActividadEstudianteService actividadEstudianteService;
    @MockitoBean
    private JwtService jwtService;
    @MockitoBean
    private UserDetailsService userDetailsService;

    @Test
    void anonimoNoPuedeVerElPanelDelPsicologo() throws Exception {
        mockMvc.perform(get("/api/v1/psicologo/aplicaciones"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void estudianteNoPuedeVerElPanelDelPsicologo() throws Exception {
        mockMvc.perform(get("/api/v1/psicologo/aplicaciones")
                        .with(user("est-001").roles("ESTUDIANTE")))
                .andExpect(status().isForbidden());
    }

    @Test
    void psicologoVeLosContadores() throws Exception {
        when(aplicacionService.resumen()).thenReturn(new ResumenAplicacionesResponse(1, 2, 3, 4));

        mockMvc.perform(get("/api/v1/psicologo/aplicaciones/resumen")
                        .with(user("psic.demo").roles("PSICOLOGO")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.pendientes").value(1))
                .andExpect(jsonPath("$.finalizadas").value(3));
    }

    @Test
    void accesoConCodigoEsPublico() throws Exception {
        when(accesoEstudianteService.acceder(any())).thenReturn(new AccesoResponse(
                "token-estudiante", "Bearer", 7_200_000L, 5L, EstadoAplicacion.PENDIENTE,
                new EstudianteResponse("EST-001", "Sofía Contreras", "5.º B"),
                new InstrumentoEstudianteResponse(1L, "Hábitos", "Cuestionario", "5.º a 8.º", 10,
                        "Nunca … Siempre", "Lee cada frase", 12)));

        mockMvc.perform(post("/api/v1/estudiante/acceso")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{ \"codigo\": \"ABCD-EFGH\" }"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value("token-estudiante"))
                .andExpect(jsonPath("$.aplicacionId").value(5))
                .andExpect(jsonPath("$.instrumento.nombre").value("Hábitos"));
    }

    @Test
    void accesoConCodigoVacioDevuelve400SinConsultarElServicio() throws Exception {
        mockMvc.perform(post("/api/v1/estudiante/acceso")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{ \"codigo\": \"\" }"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detalles.codigo").exists());
    }

    @Test
    void estudianteConTokenDeActividadPuedeVerSuActividad() throws Exception {
        when(actividadEstudianteService.actividad(5L)).thenReturn(new ActividadResponse(
                5L, EstadoAplicacion.EN_DESARROLLO, 1_700_000_000_000L, null,
                new EstudianteResponse("EST-001", "Sofía Contreras", "5.º B"),
                new InstrumentoEstudianteResponse(1L, "Hábitos", "Cuestionario", "5.º a 8.º", 10,
                        "Nunca … Siempre", "Lee cada frase", 12),
                List.of(), 0));

        mockMvc.perform(get("/api/v1/estudiante/actividad")
                        .with(authentication(estudianteAutenticado(5L))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.aplicacionId").value(5))
                .andExpect(jsonPath("$.estado").value("EN_DESARROLLO"));
    }

    @Test
    void estudiantePuedeGuardarUnaRespuesta() throws Exception {
        when(actividadEstudianteService.responder(eq(5L), any()))
                .thenReturn(new RespuestaResponse(1L, 2));

        mockMvc.perform(post("/api/v1/estudiante/actividad/respuestas")
                        .with(authentication(estudianteAutenticado(5L)))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{ \"preguntaId\": 1, \"opcionIndex\": 2 }"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.opcionIndex").value(2));
    }

    @Test
    void psicologoNoPuedeUsarRutasDeEstudiante() throws Exception {
        mockMvc.perform(get("/api/v1/estudiante/actividad")
                        .with(user("psic.demo").roles("PSICOLOGO")))
                .andExpect(status().isForbidden());
    }

    @Test
    void anonimoNoPuedeIniciarUnaActividad() throws Exception {
        mockMvc.perform(post("/api/v1/estudiante/actividad/iniciar"))
                .andExpect(status().isUnauthorized());
    }

    private UsernamePasswordAuthenticationToken estudianteAutenticado(Long aplicacionId) {
        return new UsernamePasswordAuthenticationToken(
                new StudentPrincipal(aplicacionId), null,
                List.of(new SimpleGrantedAuthority("ROLE_ESTUDIANTE")));
    }
}
