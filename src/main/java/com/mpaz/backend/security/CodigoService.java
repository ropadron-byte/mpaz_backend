package com.mpaz.backend.security;

import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.HexFormat;

/**
 * Código temporal XXXX-XXXX. No usa caracteres ambiguos (0/O, 1/I) y se guarda
 * en la base como hash SHA-256: el código completo solo se muestra al generarlo.
 */
@Service
public class CodigoService {

    private static final String ALFABETO = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private static final int LONGITUD = 8;

    private final SecureRandom random = new SecureRandom();

    public String generar() {
        StringBuilder limpio = new StringBuilder(LONGITUD);
        for (int i = 0; i < LONGITUD; i++) {
            limpio.append(ALFABETO.charAt(random.nextInt(ALFABETO.length())));
        }
        return formatear(limpio.toString());
    }

    /** "k7m29qx4" y "K7M2-9QX4" producen el mismo código normalizado. */
    public String normalizar(String entrada) {
        if (entrada == null) {
            return "";
        }
        String limpio = entrada.replaceAll("[^A-Za-z0-9]", "").toUpperCase();
        return limpio.length() == LONGITUD ? formatear(limpio) : limpio;
    }

    public String hash(String codigoNormalizado) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(
                    digest.digest(codigoNormalizado.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 no está disponible", e);
        }
    }

    public String prefijo(String codigoNormalizado) {
        return codigoNormalizado.length() >= 4 ? codigoNormalizado.substring(0, 4) : codigoNormalizado;
    }

    private String formatear(String limpio) {
        return limpio.substring(0, 4) + "-" + limpio.substring(4);
    }
}
