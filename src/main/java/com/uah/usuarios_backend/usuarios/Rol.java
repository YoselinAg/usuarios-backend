package com.uah.usuarios_backend.usuarios;

import jakarta.persistence.*;

@Entity
@Table(name = "authorities")
class Rol {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;

    @Column(nullable = false, length = 50)
    String authority;

    protected Rol() {}
}
