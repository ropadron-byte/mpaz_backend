package com.mpaz.backend.dto;

public record ResumenAplicacionesResponse(
        long pendientes,
        long enDesarrollo,
        long finalizadas,
        long revisadas) {
}
