package com.uah.usuarios_backend.usuarios;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;
import java.util.Map;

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

    @GetMapping("/notas-medias")
    Map<Long, NotaMedia> consultarMedias(
            @RequestParam("peliculaIds") @Size(min = 1, max = 50) List<@Positive Long> peliculaIds) {
        return criticas.medias(peliculaIds);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void eliminar(@PathVariable long id) {
        criticas.eliminar(id);
    }
}
