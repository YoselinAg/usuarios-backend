package com.uah.usuarios_backend.usuarios;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.web.csrf.CsrfToken;

import java.util.List;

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

    @GetMapping
    List<UsuarioFicha> listar() {
        return usuarios.listar();
    }

    @GetMapping("/{id}")
    UsuarioFicha consultar(@PathVariable long id) {
        return usuarios.consultar(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    UsuarioFicha crear(@Valid @RequestBody RegistroDatos datos) {
        return usuarios.registrar(datos);
    }

    @PutMapping("/{id}")
    UsuarioFicha editar(@PathVariable long id, @Valid @RequestBody EdicionUsuarioDatos datos) {
        return usuarios.editar(id, datos);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void desactivar(@PathVariable long id, Principal principal) {
        usuarios.desactivar(id, principal.getName());
    }

    @GetMapping("/csrf")
    CsrfToken consultarCsrf(CsrfToken token) {
        return token;
    }

    @GetMapping("/sesion")
    UsuarioFicha consultarSesion(Principal principal) {
        return usuarios.consultarSesion(principal.getName());
    }
}
