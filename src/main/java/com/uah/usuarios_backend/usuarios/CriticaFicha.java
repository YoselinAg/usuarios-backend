package com.uah.usuarios_backend.usuarios;

import java.time.LocalDate;

record CriticaFicha(Long id, Long usuarioId, String username, Long peliculaId,
                    String valoracion, int nota, LocalDate fecha) {
    static CriticaFicha desde(Critica critica) {
        return new CriticaFicha(
                critica.id,
                critica.usuario.id,
                critica.usuario.username,
                critica.peliculaId,
                critica.valoracion,
                critica.nota,
                critica.fecha);
    }
}
