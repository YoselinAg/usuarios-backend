package com.uah.usuarios_backend.usuarios;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:usuarios-test;MODE=MySQL",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "eureka.client.enabled=false"
})
@Transactional
class UsuariosBackendApplicationTests {
    @Autowired JdbcTemplate jdbc;
    @Autowired UsuarioServicio usuarios;
    @Autowired CriticaServicio criticas;
    @Autowired UserDetailsService autenticacion;
    @Autowired CriticaRepositorio repositorioCriticas;
    @Autowired UsuarioRepositorio repositorioUsuarios;

    private CriticaServicio criticasConCatalogoSimulado() {
        PeliculasCliente catalogo = new PeliculasCliente("http://localhost:8080") {
            @Override
            void comprobarExistencia(long peliculaId) {
                if (peliculaId != 5L) {
                    throw new ResponseStatusException(HttpStatus.NOT_FOUND);
                }
            }
        };
        return new CriticaServicio(repositorioCriticas, repositorioUsuarios, catalogo);
    }

    @Test
    void provisionaAdministradorSinDuplicarNiCambiarLaCuenta() {
        insertarRoles();
        RegistroDatos datos = new RegistroDatos("admin.demo", "Administrador", "admin@example.test", "clave-demo");
        usuarios.crearAdministradorInicial(datos);
        usuarios.crearAdministradorInicial(datos);

        assertThat(usuarios.listar()).hasSize(1);
        assertThat(autenticacion.loadUserByUsername("admin.demo").getAuthorities())
                .extracting(autoridad -> autoridad.getAuthority())
                .containsExactly("ROLE_ADMIN");
    }

    @Test
    void rechazaPeliculaInexistenteYCalculaLaMediaDeLasCriticasValidas() {
        insertarRoles();
        usuarios.registrar(new RegistroDatos("persona", "Persona", "persona@example.test", "clave-demo"));

        CriticaServicio publicaciones = criticasConCatalogoSimulado();
        assertThatThrownBy(() -> publicaciones.crear(new CriticaDatos(99L, "Comentario", 8), "persona"))
                .isInstanceOf(ResponseStatusException.class);
        assertThat(criticas.notaMedia(99L)).isEqualTo(new NotaMedia(0.0, 0));
        publicaciones.crear(new CriticaDatos(5L, "Comentario", 8), "persona");
        assertThat(criticas.notaMedia(5L)).isEqualTo(new NotaMedia(8.0, 1));
    }

    private void insertarRoles() {
        jdbc.update("insert into authorities (authority) values ('ROLE_USER'), ('ROLE_ADMIN')");
    }
}
