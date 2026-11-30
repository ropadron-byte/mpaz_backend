package com.mpaz.backend.security;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CodigoServiceTest {

    private final CodigoService codigoService = new CodigoService();

    @Test
    void generaCodigoEnFormatoSinCaracteresAmbiguos() {
        for (int i = 0; i < 200; i++) {
            String codigo = codigoService.generar();
            assertTrue(codigo.matches("^[A-HJ-NP-Z2-9]{4}-[A-HJ-NP-Z2-9]{4}$"), codigo);
            assertTrue(codigo.indexOf('0') < 0 && codigo.indexOf('O') < 0);
            assertTrue(codigo.indexOf('1') < 0 && codigo.indexOf('I') < 0);
        }
    }

    @Test
    void normalizaMayusculasEspaciosYGuiones() {
        assertEquals("ABCD-EFGH", codigoService.normalizar(" abcd-efgh "));
        assertEquals("ABCD-EFGH", codigoService.normalizar("abcd efgh"));
        assertEquals("ABCD-EFGH", codigoService.normalizar("ABCDEFGH"));
    }

    @Test
    void hashEsEstableYDeSha256() {
        String hash = codigoService.hash("ABCD-EFGH");
        assertEquals(64, hash.length());
        assertEquals(hash, codigoService.hash("ABCD-EFGH"));
        assertNotEquals(hash, codigoService.hash("ABCD-EFGJ"));
    }

    @Test
    void prefijoUsaLosPrimerosCuatroCaracteres() {
        assertEquals("ABCD", codigoService.prefijo("ABCD-EFGH"));
    }
}
