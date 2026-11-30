package com.mpaz.backend.security;

import com.mpaz.backend.entity.Usuario;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@Service
public class JwtService {

    public static final String TIPO_PSICOLOGO = "PSICOLOGO";
    public static final String TIPO_ESTUDIANTE = "ESTUDIANTE";

    private static final String CLAIM_TIPO = "tipo";
    private static final String CLAIM_ROL = "rol";
    private static final String CLAIM_NOMBRE = "nombre";
    private static final String CLAIM_APLICACION = "aplicacionId";

    private final SecretKey clave;
    private final long expiracionPsicologoMs;
    private final long expiracionEstudianteMs;

    public JwtService(@Value("${jwt.secret}") String secreto,
                      @Value("${jwt.expiracion-psicologo-ms}") long expiracionPsicologoMs,
                      @Value("${jwt.expiracion-estudiante-ms}") long expiracionEstudianteMs) {
        this.clave = Keys.hmacShaKeyFor(secreto.getBytes(StandardCharsets.UTF_8));
        this.expiracionPsicologoMs = expiracionPsicologoMs;
        this.expiracionEstudianteMs = expiracionEstudianteMs;
    }

    public String generarTokenPsicologo(Usuario usuario) {
        Date ahora = new Date();
        return Jwts.builder()
                .subject(usuario.getNombreUsuario())
                .claim(CLAIM_TIPO, TIPO_PSICOLOGO)
                .claim(CLAIM_ROL, "PSICOLOGO")
                .claim(CLAIM_NOMBRE, usuario.getNombreVisible())
                .issuedAt(ahora)
                .expiration(new Date(ahora.getTime() + expiracionPsicologoMs))
                .signWith(clave)
                .compact();
    }

    /** Token de una sola aplicación. No identifica a una persona: solo habilita esa actividad. */
    public String generarTokenEstudiante(Long aplicacionId) {
        Date ahora = new Date();
        return Jwts.builder()
                .subject("ESTUDIANTE:" + aplicacionId)
                .claim(CLAIM_TIPO, TIPO_ESTUDIANTE)
                .claim(CLAIM_ROL, "ESTUDIANTE")
                .claim(CLAIM_APLICACION, aplicacionId)
                .issuedAt(ahora)
                .expiration(new Date(ahora.getTime() + expiracionEstudianteMs))
                .signWith(clave)
                .compact();
    }

    public boolean esValido(String token) {
        try {
            leerClaims(token);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }

    public String obtenerSubject(String token) {
        return leerClaims(token).getSubject();
    }

    public String obtenerTipo(String token) {
        return leerClaims(token).get(CLAIM_TIPO, String.class);
    }

    public String obtenerRol(String token) {
        return leerClaims(token).get(CLAIM_ROL, String.class);
    }

    public Long obtenerAplicacionId(String token) {
        Number numero = leerClaims(token).get(CLAIM_APLICACION, Number.class);
        return numero == null ? null : numero.longValue();
    }

    public long getExpiracionPsicologoMs() {
        return expiracionPsicologoMs;
    }

    public long getExpiracionEstudianteMs() {
        return expiracionEstudianteMs;
    }

    private Claims leerClaims(String token) {
        return Jwts.parser()
                .verifyWith(clave)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}
