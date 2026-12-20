package com.practica.svc_loans.controller;

import com.practica.svc_loans.dto.PrestamoRequest;
import com.practica.svc_loans.dto.RespuestaConFuente;
import com.practica.svc_loans.model.Prestamo;
import com.practica.svc_loans.service.PrestamoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/prestamos")
public class PrestamoController {

    private final PrestamoService prestamoService;

    public PrestamoController(PrestamoService prestamoService) {
        this.prestamoService = prestamoService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Prestamo crear(@Valid @RequestBody PrestamoRequest dto) {
        return prestamoService.crear(dto);
    }

    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of("servicio", "svc-prestamos", "estado", "UP");
    }

    @GetMapping("/{id}")
    public RespuestaConFuente<Prestamo> buscarPorId(@PathVariable String id) {
        return prestamoService.buscarPorId(id);
    }

    @PutMapping("/{id}/devolver")
    public Prestamo devolver(@PathVariable String id) {
        return prestamoService.devolver(id);
    }
}
