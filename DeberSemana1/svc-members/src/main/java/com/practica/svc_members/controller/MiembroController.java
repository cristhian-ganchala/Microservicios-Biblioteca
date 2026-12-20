package com.practica.svc_members.controller;

import com.practica.svc_members.dto.MiembroRequest;
import com.practica.svc_members.dto.RespuestaConFuente;
import com.practica.svc_members.model.Miembro;
import com.practica.svc_members.service.MiembroService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/miembros")
public class MiembroController {

    private final MiembroService miembroService;

    public MiembroController(MiembroService miembroService) {
        this.miembroService = miembroService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Miembro crear(@Valid @RequestBody MiembroRequest dto) {
        return miembroService.crear(dto);
    }

    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of("servicio", "svc-miembros", "estado", "UP");
    }

    @GetMapping("/{id}")
    public RespuestaConFuente<Miembro> buscarPorId(@PathVariable String id) {
        return miembroService.buscarPorId(id);
    }
}
