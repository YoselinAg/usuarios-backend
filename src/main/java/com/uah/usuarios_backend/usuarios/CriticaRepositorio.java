package com.uah.usuarios_backend.usuarios;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

interface CriticaRepositorio extends JpaRepository<Critica, Long> {
    @EntityGraph(attributePaths = "usuario")
    List<Critica> findAllByOrderByIdAsc();

    @EntityGraph(attributePaths = "usuario")
    List<Critica> findByPeliculaIdOrderByFechaDescIdDesc(Long peliculaId);

    @EntityGraph(attributePaths = "usuario")
    List<Critica> findByUsuarioIdOrderByFechaDescIdDesc(Long usuarioId);

    boolean existsByUsuarioIdAndPeliculaId(Long usuarioId, Long peliculaId);

    @Query("select coalesce(avg(c.nota), 0) from Critica c where c.peliculaId = :peliculaId")
    Double notaMedia(@Param("peliculaId") Long peliculaId);

    @Query("select count(c) from Critica c where c.peliculaId = :peliculaId")
    long contarPorPelicula(@Param("peliculaId") Long peliculaId);
}
