package com.uah.usuarios_backend.usuarios;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;
import org.springframework.security.web.util.matcher.OrRequestMatcher;
import org.springframework.security.web.util.matcher.RequestMatcher;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;

class SesionBearerFiltro extends OncePerRequestFilter {
    private static final PathPatternRequestMatcher.Builder RUTAS = PathPatternRequestMatcher.withDefaults();
    private static final RequestMatcher OPERACIONES = new OrRequestMatcher(
            RUTAS.matcher(HttpMethod.GET, "/api/usuarios/csrf"),
            RUTAS.matcher(HttpMethod.GET, "/api/usuarios"),
            RUTAS.matcher(HttpMethod.GET, "/api/usuarios/{id:[0-9]+}"),
            RUTAS.matcher(HttpMethod.POST, "/api/usuarios"),
            RUTAS.matcher(HttpMethod.PUT, "/api/usuarios/{id:[0-9]+}"),
            RUTAS.matcher(HttpMethod.DELETE, "/api/usuarios/{id:[0-9]+}"),
            RUTAS.matcher(HttpMethod.GET, "/api/criticas"),
            RUTAS.matcher(HttpMethod.DELETE, "/api/criticas/{id:[0-9]+}"),
            RUTAS.matcher(HttpMethod.POST, "/api/criticas"),
            RUTAS.matcher(HttpMethod.GET, "/api/criticas/pelicula/{id}"),
            RUTAS.matcher(HttpMethod.GET, "/api/criticas/nota-media/{id}"));

    private final AccesoCatalogo accesos;

    SesionBearerFiltro(AccesoCatalogo accesos) {
        this.accesos = accesos;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String autorizacion = request.getHeader(HttpHeaders.AUTHORIZATION);
        return autorizacion == null || !autorizacion.startsWith("Bearer ") || !OPERACIONES.matches(request);
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain cadena)
            throws ServletException, IOException {
        UsuarioFicha ficha;
        try {
            ficha = accesos.consultarCuenta(request.getHeader(HttpHeaders.AUTHORIZATION));
        } catch (ResponseStatusException ex) {
            response.sendError(ex.getStatusCode().value());
            return;
        }
        var contexto = SecurityContextHolder.createEmptyContext();
        contexto.setAuthentication(UsernamePasswordAuthenticationToken.authenticated(
                ficha.username(), null, AuthorityUtils.createAuthorityList(ficha.roles())));
        SecurityContextHolder.setContext(contexto);
        cadena.doFilter(request, response);
    }
}
