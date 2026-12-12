package com.uah.usuarios_backend.usuarios;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

record CriticaDatos(
        @NotNull Long peliculaId,
        @NotBlank String valoracion,
        @Min(1) @Max(10) int nota) {}
