package com.uah.usuarios_backend.usuarios;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.www.BasicAuthenticationFilter;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;

@Configuration
class SeguridadConfiguracion {
    @Bean
    SecurityFilterChain filtros(HttpSecurity http, AccesoCatalogo accesos) throws Exception {
        return http.addFilterBefore(new SesionBearerFiltro(accesos), BasicAuthenticationFilter.class)
                .sessionManagement(sesion -> sesion.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .csrf(csrf -> csrf.csrfTokenRepository(new CookieCsrfTokenRepository())
                        .ignoringRequestMatchers("/api/usuarios/registro", "/api/criticas/**")
                        .ignoringRequestMatchers(PathPatternRequestMatcher.withDefaults()
                                .matcher(HttpMethod.DELETE, "/api/usuarios/sesion/catalogo")))
                .authorizeHttpRequests(reglas -> reglas
                        .dispatcherTypeMatchers(jakarta.servlet.DispatcherType.ERROR).permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/usuarios/registro").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/usuarios/sesion", "/api/usuarios/csrf").authenticated()
                        .requestMatchers(HttpMethod.POST, "/api/usuarios/sesion/catalogo").authenticated()
                        .requestMatchers(HttpMethod.GET, "/api/usuarios/sesion/catalogo").permitAll()
                        .requestMatchers(HttpMethod.DELETE, "/api/usuarios/sesion/catalogo").permitAll()
                        .requestMatchers("/api/usuarios", "/api/usuarios/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.POST, "/api/criticas").authenticated()
                        .requestMatchers(HttpMethod.GET, "/api/criticas/pelicula/{id}",
                                "/api/criticas/nota-media/{id}", "/api/criticas/notas-medias").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/criticas/mis-criticas").authenticated()
                        .requestMatchers(HttpMethod.GET, "/api/criticas").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/criticas/**").hasRole("ADMIN")
                        .anyRequest().denyAll())
                .httpBasic(Customizer.withDefaults())
                .build();
    }

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    UserDetailsService usuariosAutenticados(UsuarioRepositorio usuarios) {
        return username -> usuarios.findByUsername(username)
                .map(usuario -> User.withUsername(usuario.username)
                        .password(usuario.password)
                        .disabled(!usuario.enabled)
                        .authorities(usuario.roles.stream().map(rol -> rol.authority).toArray(String[]::new))
                        .build())
                .orElseThrow(() -> new UsernameNotFoundException("Usuario desconocido"));
    }
}
