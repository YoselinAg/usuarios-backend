package com.uah.usuarios_backend.usuarios;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

@Service
class UsuarioServicio {
    private final UsuarioRepositorio usuarios;
    private final RolRepositorio roles;
    private final PasswordEncoder passwordEncoder;

    UsuarioServicio(UsuarioRepositorio usuarios, RolRepositorio roles, PasswordEncoder passwordEncoder) {
        this.usuarios = usuarios;
        this.roles = roles;
        this.passwordEncoder = passwordEncoder;
    }

    UsuarioFicha registrar(RegistroDatos datos) {
        if (datos.password().getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La contraseña supera los 72 bytes");
        }

        String username = datos.username().toLowerCase(Locale.ROOT);
        String email = datos.email().toLowerCase(Locale.ROOT);
        if (usuarios.existsByUsernameOrEmail(username, email)) {
            throw usuarioDuplicado();
        }

        Rol rol = roles.findByAuthority("ROLE_USER")
                .orElseThrow(() -> new IllegalStateException("Falta ROLE_USER. Ejecuta database/schema.sql"));
        Usuario usuario = new Usuario(username, datos.nombre().strip(), email,
                passwordEncoder.encode(datos.password()), rol);
        try {
            return UsuarioFicha.desde(usuarios.saveAndFlush(usuario));
        } catch (DataIntegrityViolationException ex) {
            if (usuarios.existsByUsernameOrEmail(username, email)) {
                throw usuarioDuplicado();
            }
            throw ex;
        }
    }

    UsuarioFicha consultarSesion(String username) {
        return usuarios.findByUsername(username).map(UsuarioFicha::desde)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
    }

    private ResponseStatusException usuarioDuplicado() {
        return new ResponseStatusException(HttpStatus.CONFLICT, "El usuario o correo ya está registrado");
    }
}
