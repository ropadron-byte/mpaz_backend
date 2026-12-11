package com.mpaz.backend.exception;

public class CodigoAccesoException extends RuntimeException {

    public enum Motivo {
        INVALIDO("CODIGO_INVALIDO", "Este código no es válido. Pide uno nuevo a tu psicólogo."),
        VENCIDO("CODIGO_VENCIDO", "Este código ya venció. Pide uno nuevo a tu psicólogo."),
        USADO("CODIGO_USADO", "Este código ya se usó. Pide uno nuevo a tu psicólogo."),
        FINALIZADA("ACTIVIDAD_FINALIZADA", "Esta actividad ya fue finalizada.");

        private final String codigo;
        private final String mensaje;

        Motivo(String codigo, String mensaje) {
            this.codigo = codigo;
            this.mensaje = mensaje;
        }

        public String getCodigo() {
            return codigo;
        }

        public String getMensaje() {
            return mensaje;
        }
    }

    private final Motivo motivo;

    public CodigoAccesoException(Motivo motivo) {
        super(motivo.getMensaje());
        this.motivo = motivo;
    }

    public Motivo getMotivo() {
        return motivo;
    }
}
