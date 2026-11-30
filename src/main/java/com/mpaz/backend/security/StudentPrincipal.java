package com.mpaz.backend.security;

/** Identidad mínima del estudiante: su token solo sirve para una aplicación concreta. */
public record StudentPrincipal(Long aplicacionId) {
}
