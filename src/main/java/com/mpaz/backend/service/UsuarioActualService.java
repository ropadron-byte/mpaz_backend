package com.mpaz.backend.service;

import com.mpaz.backend.entity.Usuario;
import com.mpaz.backend.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/** Resuelve la cuenta del psicólogo autenticado en la petición actual. */
@Service
@RequiredArgsConstructor
public class UsuarioActualService {

    private final UsuarioRepository usuarioRepository;

    @Transactional(readOnly = true)
    public Usuario obtener() {
        return optional().orElseThrow(() ->
                new AuthenticationCredentialsNotFoundException("No hay un psicólogo autenticado"));
    }

    @Transactional(readOnly = true)
    public Optional<Usuario> optional() {
        Authentication autenticacion = SecurityContextHolder.getContext().getAuthentication();
        if (autenticacion == null || !autenticacion.isAuthenticated()) {
            return Optional.empty();
        }
        return usuarioRepository.findByNombreUsuario(autenticacion.getName());
    }
}
