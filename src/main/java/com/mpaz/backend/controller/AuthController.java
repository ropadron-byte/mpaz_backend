package com.mpaz.backend.controller;

import com.mpaz.backend.dto.LoginRequest;
import com.mpaz.backend.dto.LoginResponse;
import com.mpaz.backend.dto.PerfilRequest;
import com.mpaz.backend.dto.UsuarioResponse;
import com.mpaz.backend.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Autenticación", description = "Login, perfil y cierre de sesión del psicólogo")
@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @Operation(summary = "Iniciar sesión como psicólogo")
    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @Operation(summary = "Obtener el perfil del psicólogo autenticado")
    @GetMapping("/perfil")
    public UsuarioResponse perfil() {
        return authService.perfil();
    }

    @Operation(summary = "Actualizar nombre visible o contraseña")
    @PutMapping("/perfil")
    public UsuarioResponse actualizarPerfil(@Valid @RequestBody PerfilRequest request) {
        return authService.actualizarPerfil(request);
    }

    @Operation(summary = "Cerrar sesión (el cliente debe descartar el token)")
    @PostMapping("/logout")
    public ResponseEntity<Void> cerrarSesion() {
        authService.cerrarSesion();
        return ResponseEntity.noContent().build();
    }
}
