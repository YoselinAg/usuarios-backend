package com.uah.usuarios_backend.usuarios;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.server.ResponseStatusException;

import java.net.http.HttpClient;
import java.time.Duration;

@Component
class PeliculasCliente {
    private final RestClient cliente;

    PeliculasCliente(@Value("${peliculas.base-url}") String baseUrl) {
        HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(2)).build();
        JdkClientHttpRequestFactory peticiones = new JdkClientHttpRequestFactory(http);
        peticiones.setReadTimeout(Duration.ofSeconds(3));
        this.cliente = RestClient.builder().requestFactory(peticiones).baseUrl(baseUrl).build();
    }

    void comprobarExistencia(long peliculaId) {
        try {
            cliente.get().uri("/api/peliculas/{id}", peliculaId).retrieve().toBodilessEntity();
        } catch (RestClientResponseException ex) {
            if (ex.getStatusCode().value() == 404) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe la película " + peliculaId);
            }
            throw servicioNoDisponible(ex);
        } catch (RestClientException ex) {
            throw servicioNoDisponible(ex);
        }
    }

    private ResponseStatusException servicioNoDisponible(RestClientException causa) {
        return new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                "No se pudo comprobar la película en el catálogo", causa);
    }
}
