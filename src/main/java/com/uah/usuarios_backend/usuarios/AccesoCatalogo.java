package com.uah.usuarios_backend.usuarios;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;

@Service
class AccesoCatalogo {
    private static final Duration VIGENCIA = Duration.ofMinutes(30);
    private final SecureRandom aleatorio = new SecureRandom();
    private final Map<String, Permiso> permisos = new LinkedHashMap<>();
    private final UsuarioServicio usuarios;

    AccesoCatalogo(UsuarioServicio usuarios) {
        this.usuarios = usuarios;
    }

    synchronized String emitir(String usuario) {
        Instant ahora = Instant.now();
        permisos.values().removeIf(permiso -> !permiso.vence().isAfter(ahora));
        if (permisos.size() >= 1000) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE);
        }
        byte[] bytes = new byte[32];
        aleatorio.nextBytes(bytes);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        permisos.put(token, new Permiso(usuario, ahora.plus(VIGENCIA)));
        return token;
    }

    UsuarioFicha consultar(String autorizacion) {
        UsuarioFicha ficha = consultarCuenta(autorizacion);
        if (!ficha.roles().contains("ROLE_ADMIN")) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }
        return ficha;
    }

    UsuarioFicha consultarCuenta(String autorizacion) {
        Permiso permiso = permisoVigente(token(autorizacion));
        UsuarioFicha ficha = usuarios.consultarSesion(permiso.usuario());
        if (!ficha.enabled()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }
        return ficha;
    }

    synchronized void revocar(String autorizacion) {
        permisos.remove(token(autorizacion));
    }

    private synchronized Permiso permisoVigente(String token) {
        Permiso permiso = permisos.get(token);
        if (permiso == null || !permiso.vence().isAfter(Instant.now())) {
            permisos.remove(token);
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }
        return permiso;
    }

    private String token(String autorizacion) {
        if (autorizacion == null || !autorizacion.startsWith("Bearer ") || autorizacion.length() != 50) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }
        return autorizacion.substring(7);
    }

    private record Permiso(String usuario, Instant vence) {}
}
