package com.uah.usuarios_backend.usuarios;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/criticas")
class CriticaControlador {
    private final CriticaServicio criticas;

    CriticaControlador(CriticaServicio criticas) {
        this.criticas = criticas;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    CriticaFicha crear(@Valid @RequestBody CriticaDatos datos, Principal principal) {
        return criticas.crear(datos, principal.getName());
    }

    @GetMapping
    List<CriticaFicha> listarTodas() {
        return criticas.listarTodas();
    }

    @GetMapping("/pelicula/{peliculaId}")
    List<CriticaFicha> listarPorPelicula(@PathVariable long peliculaId) {
        return criticas.listarPorPelicula(peliculaId);
    }

    @GetMapping("/mis-criticas")
    List<CriticaFicha> listarDelUsuario(Principal principal) {
        return criticas.listarDelUsuario(principal.getName());
    }

    @GetMapping("/nota-media/{peliculaId}")
    NotaMedia consultarNotaMedia(@PathVariable long peliculaId) {
        return criticas.notaMedia(peliculaId);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void eliminar(@PathVariable long id) {
        criticas.eliminar(id);
    }
}
