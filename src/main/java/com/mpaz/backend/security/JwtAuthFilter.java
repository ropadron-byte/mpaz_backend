package com.mpaz.backend.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

/**
 * Lee "Authorization: Bearer <token>". Si el token es válido deja la petición autenticada;
 * si no, no rechaza nada y SecurityConfig decide si la ruta exige sesión.
 */
@RequiredArgsConstructor
public class JwtAuthFilter extends OncePerRequestFilter {

    private static final String PREFIJO = "Bearer ";

    private final JwtService jwtService;
    private final UserDetailsService userDetailsService;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain cadena) throws ServletException, IOException {
        String cabecera = request.getHeader(HttpHeaders.AUTHORIZATION);

        if (cabecera != null && cabecera.startsWith(PREFIJO)
                && SecurityContextHolder.getContext().getAuthentication() == null) {
            String token = cabecera.substring(PREFIJO.length()).trim();

            if (jwtService.esValido(token)) {
                String tipo = jwtService.obtenerTipo(token);
                if (JwtService.TIPO_ESTUDIANTE.equals(tipo)) {
                    autenticarEstudiante(token, request);
                } else {
                    autenticarPsicologo(token, request);
                }
            }
        }

        cadena.doFilter(request, response);
    }

    private void autenticarEstudiante(String token, HttpServletRequest request) {
        Long aplicacionId = jwtService.obtenerAplicacionId(token);
        if (aplicacionId == null) {
            return;
        }
        var autenticacion = UsernamePasswordAuthenticationToken.authenticated(
                new StudentPrincipal(aplicacionId), null,
                List.of(new SimpleGrantedAuthority("ROLE_ESTUDIANTE")));
        autenticacion.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
        SecurityContextHolder.getContext().setAuthentication(autenticacion);
    }

    private void autenticarPsicologo(String token, HttpServletRequest request) {
        if (!JwtService.TIPO_PSICOLOGO.equals(jwtService.obtenerTipo(token))) {
            return;
        }
        try {
            // Se consulta la BD en cada petición: un usuario desactivado pierde el acceso.
            UserDetails usuario = userDetailsService.loadUserByUsername(jwtService.obtenerSubject(token));
            if (!usuario.isEnabled()) {
                return;
            }
            var autenticacion = UsernamePasswordAuthenticationToken.authenticated(
                    usuario, null, usuario.getAuthorities());
            autenticacion.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
            SecurityContextHolder.getContext().setAuthentication(autenticacion);
        } catch (UsernameNotFoundException e) {
            // El usuario ya no existe: queda como petición sin autenticar.
        }
    }
}
