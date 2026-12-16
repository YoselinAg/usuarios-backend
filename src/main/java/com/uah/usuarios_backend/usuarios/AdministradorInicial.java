package com.uah.usuarios_backend.usuarios;

import jakarta.validation.Validator;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Component
class AdministradorInicial implements ApplicationRunner {
    private final UsuarioServicio usuarios;
    private final Validator validator;
    private final RegistroDatos datos;

    AdministradorInicial(UsuarioServicio usuarios, Validator validator,
                         @Value("${usuarios.admin.username:}") String username,
                         @Value("${usuarios.admin.email:}") String email,
                         @Value("${usuarios.admin.password:}") String password) {
        this.usuarios = usuarios;
        this.validator = validator;
        this.datos = new RegistroDatos(username, "Administrador", email, password);
    }

    @Override
    public void run(ApplicationArguments args) {
        if (datos.username().isEmpty() && datos.email().isEmpty() && datos.password().isEmpty()) {
            return;
        }
        if (!validator.validate(datos).isEmpty()) {
            throw new IllegalStateException("Configura un usuario, correo y contraseña válidos para el administrador inicial");
        }
        usuarios.crearAdministradorInicial(datos);
    }
}
