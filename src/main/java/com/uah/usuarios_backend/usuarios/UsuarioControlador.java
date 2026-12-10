package com.uah.usuarios_backend.usuarios;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

@RestController
@RequestMapping("/api/usuarios")
class UsuarioControlador {
    private final UsuarioServicio usuarios;

    UsuarioControlador(UsuarioServicio usuarios) {
        this.usuarios = usuarios;
    }

    @PostMapping("/registro")
    @ResponseStatus(HttpStatus.CREATED)
    UsuarioFicha registrar(@Valid @RequestBody RegistroDatos datos) {
        return usuarios.registrar(datos);
    }

    @GetMapping("/sesion")
    UsuarioFicha consultarSesion(Principal principal) {
        return usuarios.consultarSesion(principal.getName());
    }
}
