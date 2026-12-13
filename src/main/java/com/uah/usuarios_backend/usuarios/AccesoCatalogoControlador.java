package com.uah.usuarios_backend.usuarios;

import org.springframework.http.CacheControl;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

@RestController
@RequestMapping("/api/usuarios/sesion/catalogo")
class AccesoCatalogoControlador {
    private final AccesoCatalogo accesos;

    AccesoCatalogoControlador(AccesoCatalogo accesos) {
        this.accesos = accesos;
    }

    @PostMapping
    ResponseEntity<Credencial> emitir(Principal principal) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore())
                .body(new Credencial(accesos.emitir(principal.getName())));
    }

    @GetMapping
    ResponseEntity<UsuarioFicha> consultar(@RequestHeader(name = HttpHeaders.AUTHORIZATION, required = false)
                                           String autorizacion) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(accesos.consultar(autorizacion));
    }

    @DeleteMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void revocar(@RequestHeader(name = HttpHeaders.AUTHORIZATION, required = false) String autorizacion) {
        accesos.revocar(autorizacion);
    }

    record Credencial(String token) {}
}
