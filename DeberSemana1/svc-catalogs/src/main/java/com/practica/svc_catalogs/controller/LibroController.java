package com.practica.svc_catalogs.controller;

import com.practica.svc_catalogs.dto.LibroRequest;
import com.practica.svc_catalogs.dto.RespuestaConFuente;
import com.practica.svc_catalogs.model.Libro;
import com.practica.svc_catalogs.service.LibroService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class LibroController {

    private final LibroService libroService;

    public LibroController(LibroService libroService) {
        this.libroService = libroService;
    }

    @GetMapping("/libros/{isbn}")
    public RespuestaConFuente<Libro> buscarPorIsbn(@PathVariable String isbn) {
        return libroService.buscarPorIsbn(isbn);
    }

    @PostMapping("/libros")
    @ResponseStatus(HttpStatus.CREATED)
    public Libro crear(@Valid @RequestBody LibroRequest dto) {
        return libroService.crear(dto);
    }

    @GetMapping("/catalogo/health")
    public Map<String, String> health() {
        return Map.of("servicio", "svc-catalogo", "estado", "UP");
    }
}
