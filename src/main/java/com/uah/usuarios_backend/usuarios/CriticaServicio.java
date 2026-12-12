package com.uah.usuarios_backend.usuarios;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
class CriticaServicio {
    private final CriticaRepositorio criticas;
    private final UsuarioRepositorio usuarios;

    CriticaServicio(CriticaRepositorio criticas, UsuarioRepositorio usuarios) {
        this.criticas = criticas;
        this.usuarios = usuarios;
    }

    @Transactional
    CriticaFicha crear(CriticaDatos datos, String username) {
        Usuario usuario = usuarioPorUsername(username);
        if (criticas.existsByUsuarioIdAndPeliculaId(usuario.id, datos.peliculaId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Ya has publicado una crítica para esta película");
        }

        Critica critica = new Critica(usuario, datos.peliculaId(),
                datos.valoracion(), datos.nota());
        try {
            return CriticaFicha.desde(criticas.saveAndFlush(critica));
        } catch (DataIntegrityViolationException ex) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Ya has publicado una crítica para esta película");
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
        return new NotaMedia(criticas.notaMedia(peliculaId),
                criticas.contarPorPelicula(peliculaId));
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
