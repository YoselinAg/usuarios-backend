package com.uah.usuarios_backend.usuarios;

import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
class CriticaServicio {
    private final CriticaRepositorio criticas;
    private final UsuarioRepositorio usuarios;

    private final PeliculasCliente peliculas;

    CriticaServicio(CriticaRepositorio criticas, UsuarioRepositorio usuarios, PeliculasCliente peliculas) {
        this.criticas = criticas;
        this.usuarios = usuarios;
        this.peliculas = peliculas;
    }

    @Transactional
    CriticaFicha crear(CriticaDatos datos, String username) {
        Usuario usuario = usuarioPorUsername(username);
        if (criticas.existsByUsuarioIdAndPeliculaId(usuario.id, datos.peliculaId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Ya has publicado una crítica para esta película");
        }

        peliculas.comprobarExistencia(datos.peliculaId());
        Critica critica = new Critica(usuario, datos.peliculaId(),
                datos.valoracion(), datos.nota());
        try {
            return CriticaFicha.desde(criticas.saveAndFlush(critica));
        } catch (DataIntegrityViolationException ex) {
            if (ex.getCause() instanceof ConstraintViolationException violacion
                    && "uq_criticas_usuario_pelicula".equals(violacion.getConstraintName())) {
                throw new ResponseStatusException(HttpStatus.CONFLICT,
                        "Ya has publicado una crítica para esta película");
            }
            throw ex;
        }
    }

    @Transactional(readOnly = true)
    List<CriticaFicha> listarTodas() {
        return criticas.findAllByOrderByIdAsc().stream()
                .map(CriticaFicha::desde)
                .toList();
    }

    @Transactional(readOnly = true)
    List<CriticaFicha> listarPorPelicula(long peliculaId) {
        return criticas.findByPeliculaIdOrderByFechaDescIdDesc(peliculaId).stream()
                .map(CriticaFicha::desde)
                .toList();
    }

    @Transactional(readOnly = true)
    List<CriticaFicha> listarDelUsuario(String username) {
        Usuario usuario = usuarioPorUsername(username);
        return criticas.findByUsuarioIdOrderByFechaDescIdDesc(usuario.id).stream()
                .map(CriticaFicha::desde)
                .toList();
    }

    @Transactional(readOnly = true)
    NotaMedia notaMedia(long peliculaId) {
        return criticas.notaMedia(peliculaId);
    }

    @Transactional(readOnly = true)
    Map<Long, NotaMedia> medias(List<Long> ids) {
        return criticas.medias(ids).stream().collect(Collectors.toMap(
                CriticaRepositorio.MediaPorPelicula::getPeliculaId,
                media -> new NotaMedia(media.getMedia(), media.getNumeroCriticas())));
    }

    @Transactional
    void eliminar(long id) {
        Critica critica = criticas.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "No existe la crítica " + id));
        criticas.delete(critica);
    }

    private Usuario usuarioPorUsername(String username) {
        return usuarios.findByUsername(username).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.UNAUTHORIZED));
    }
}
