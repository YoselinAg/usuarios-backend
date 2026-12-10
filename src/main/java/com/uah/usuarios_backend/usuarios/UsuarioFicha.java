package com.uah.usuarios_backend.usuarios;

import java.util.List;

record UsuarioFicha(Long id, String username, String nombre, String email, List<String> roles) {
    static UsuarioFicha desde(Usuario usuario) {
        return new UsuarioFicha(usuario.id, usuario.username, usuario.nombre, usuario.email,
                usuario.roles.stream().map(rol -> rol.authority).sorted().toList());
    }
}
