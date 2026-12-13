package com.uah.usuarios_backend.usuarios;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

record RegistroDatos(
        @NotBlank @Pattern(regexp = "[a-zA-Z0-9_.-]{3,100}") String username,
        @NotBlank @Size(max = 150) @Pattern(regexp = "[^\\p{Cntrl}]+") String nombre,
        @NotBlank @Email(regexp = "[^@\\s]+@[^@\\s]+\\.[a-zA-Z0-9-]{2,}") @Size(max = 254) String email,
        @NotBlank @Size(min = 8, max = 72) String password) {
    @Override
    public String toString() {
        return "RegistroDatos";
    }
}
