package com.uah.usuarios_backend.usuarios;

import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.List;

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
        return crear(datos, "ROLE_USER");
    }

    void crearAdministradorInicial(RegistroDatos datos) {
        String username = datos.username().toLowerCase(Locale.ROOT);
        if (usuarios.findByUsername(username)
                .filter(usuario -> usuario.enabled)
                .filter(usuario -> usuario.roles.stream().anyMatch(rol -> "ROLE_ADMIN".equals(rol.authority)))
                .isPresent()) {
            return;
        }
        crear(datos, "ROLE_ADMIN");
    }

    private UsuarioFicha crear(RegistroDatos datos, String autoridad) {
        String username = datos.username().toLowerCase(Locale.ROOT);
        String email = datos.email().toLowerCase(Locale.ROOT);
        if (usuarios.existsByUsernameOrEmail(username, email)) {
            throw usuarioDuplicado();
        }

        Rol rol = roles.findByAuthority(autoridad)
                .orElseThrow(() -> new IllegalStateException("Falta " + autoridad + ". Ejecuta database/schema.sql"));
        Usuario usuario = new Usuario(username, datos.nombre().strip(), email,
                codificarPassword(datos.password()), rol);
        return guardar(usuario);
    }

    private UsuarioFicha guardar(Usuario usuario) {
        try {
            return UsuarioFicha.desde(usuarios.saveAndFlush(usuario));
        } catch (DataIntegrityViolationException ex) {
            if (ex.getCause() instanceof ConstraintViolationException violacion
                    && ("uq_users_username".equals(violacion.getConstraintName())
                        || "uq_users_email".equals(violacion.getConstraintName()))) {
                throw usuarioDuplicado();
            }
            throw ex;
        }
    }

    UsuarioFicha consultarSesion(String username) {
        return usuarios.findByUsername(username).map(UsuarioFicha::desde)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
    }

    List<UsuarioFicha> listar() {
        return usuarios.findAllByOrderByIdAsc().stream().map(UsuarioFicha::desde).toList();
    }

    @Transactional(readOnly = true)
    UsuarioFicha consultar(long id) {
        return UsuarioFicha.desde(usuarios.findById(id).orElseThrow(() -> usuarioNoEncontrado(id)));
    }

    @Transactional
    UsuarioFicha editar(long id, EdicionUsuarioDatos datos) {
        Usuario usuario = usuarioParaEditar(id);
        String username = datos.username().toLowerCase(Locale.ROOT);
        String email = datos.email().toLowerCase(Locale.ROOT);
        if ((!usuario.username.equals(username) && usuarios.existsByUsernameIgnoreCase(username))
                || (!usuario.email.equals(email) && usuarios.existsByEmailIgnoreCase(email))) {
            throw usuarioDuplicado();
        }
        usuario.username = username;
        usuario.nombre = datos.nombre().strip();
        usuario.email = email;
        if (datos.password() != null) {
            usuario.password = codificarPassword(datos.password());
        }
        return guardar(usuario);
    }

    @Transactional
    void desactivar(long id, String administrador) {
        Usuario usuario = usuarioParaEditar(id);
        if (usuario.username.equals(administrador)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "No puedes desactivar tu propia cuenta");
        }
        usuario.enabled = false;
    }

    private Usuario usuarioParaEditar(long id) {
        return usuarios.findUsuarioById(id).orElseThrow(() -> usuarioNoEncontrado(id));
    }

    private String codificarPassword(String password) {
        if (password.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La contraseña supera los 72 bytes");
        }
        return passwordEncoder.encode(password);
    }

    private ResponseStatusException usuarioNoEncontrado(long id) {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe el usuario " + id);
    }

    private ResponseStatusException usuarioDuplicado() {
        return new ResponseStatusException(HttpStatus.CONFLICT, "El usuario o correo ya está registrado");
    }
}
