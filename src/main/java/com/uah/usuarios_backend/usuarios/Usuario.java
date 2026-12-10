package com.uah.usuarios_backend.usuarios;

import jakarta.persistence.*;
import java.util.Set;

@Entity
@Table(name = "users")
class Usuario {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;

    @Column(nullable = false, length = 100)
    String username;

    @Column(nullable = false, length = 150)
    String nombre;

    @Column(nullable = false, length = 254)
    String email;

    @Column(nullable = false, length = 255)
    String password;

    @Column(nullable = false)
    boolean enabled;

    @ManyToMany
    @JoinTable(name = "users_authorities",
            joinColumns = @JoinColumn(name = "user_id"),
            inverseJoinColumns = @JoinColumn(name = "authority_id"))
    Set<Rol> roles;

    protected Usuario() {}

    Usuario(String username, String nombre, String email, String password, Rol rol) {
        this.username = username;
        this.nombre = nombre;
        this.email = email;
        this.password = password;
        this.enabled = true;
        this.roles = Set.of(rol);
    }
}
