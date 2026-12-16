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

    @Query("""
            select new com.uah.usuarios_backend.usuarios.NotaMedia(coalesce(avg(c.nota), 0.0), count(c))
            from Critica c where c.peliculaId = :peliculaId
            """)
    NotaMedia notaMedia(@Param("peliculaId") Long peliculaId);

    @Query("""
            select c.peliculaId as peliculaId, avg(c.nota) as media, count(c) as numeroCriticas
            from Critica c where c.peliculaId in :ids group by c.peliculaId
            """)
    List<MediaPorPelicula> medias(@Param("ids") List<Long> ids);

    interface MediaPorPelicula {
        Long getPeliculaId();
        Double getMedia();
        long getNumeroCriticas();
    }
}
