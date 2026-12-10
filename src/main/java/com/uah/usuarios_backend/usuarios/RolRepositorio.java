package com.uah.usuarios_backend.usuarios;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

interface RolRepositorio extends JpaRepository<Rol, Long> {
    Optional<Rol> findByAuthority(String authority);
}
