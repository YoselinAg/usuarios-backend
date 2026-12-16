package com.uah.usuarios_backend.usuarios;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

record CriticaDatos(
        @NotNull @Positive Long peliculaId,
        @NotBlank @Size(max = 10000) String valoracion,
        @Min(1) @Max(10) int nota) {}
