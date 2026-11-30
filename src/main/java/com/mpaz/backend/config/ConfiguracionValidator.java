package com.mpaz.backend.config;

import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;

/** Falla al arrancar si la configuración sensible no cumple los mínimos de seguridad. */
@Slf4j
@Component
public class ConfiguracionValidator {

    @Value("${jwt.secret}")
    private String jwtSecret;

    @Value("${mpaz.demo.habilitado:true}")
    private boolean demoHabilitado;

    @Value("${mpaz.demo.psicologo-password:}")
    private String demoPassword;

    @PostConstruct
    public void validar() {
        if (jwtSecret == null || jwtSecret.getBytes(StandardCharsets.UTF_8).length < 32) {
            throw new IllegalStateException(
                    "JWT_SECRET debe tener al menos 32 caracteres (256 bits) para firmar los tokens");
        }
        if (demoHabilitado && (demoPassword == null || demoPassword.length() < 8)) {
            throw new IllegalStateException(
                    "La contraseña de demostración debe tener al menos 8 caracteres");
        }
        log.info("Configuración validada. Datos de demostración: {}", demoHabilitado ? "activos" : "desactivados");
    }
}
