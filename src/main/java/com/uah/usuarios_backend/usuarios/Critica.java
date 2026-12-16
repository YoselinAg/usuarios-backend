package com.uah.usuarios_backend.usuarios;

import jakarta.persistence.*;

import java.time.LocalDate;

@Entity
@Table(name = "criticas", uniqueConstraints = {
        @UniqueConstraint(name = "uq_criticas_usuario_pelicula",
                columnNames = {"usuario_id", "pelicula_id"})
})
class Critica {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id", nullable = false)
    Usuario usuario;

    @Column(name = "pelicula_id", nullable = false)
    Long peliculaId;

    @Column(nullable = false, columnDefinition = "TEXT")
    String valoracion;

    @Column(nullable = false)
    int nota;

    @Column(nullable = false)
    LocalDate fecha;

    protected Critica() {}

    Critica(Usuario usuario, Long peliculaId, String valoracion, int nota) {
        this.usuario = usuario;
        this.peliculaId = peliculaId;
        this.valoracion = valoracion.strip();
        this.nota = nota;
        this.fecha = LocalDate.now();
    }
}
