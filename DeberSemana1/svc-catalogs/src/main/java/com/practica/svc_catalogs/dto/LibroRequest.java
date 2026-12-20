package com.practica.svc_catalogs.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class LibroRequest {

    @NotBlank(message = "El ISBN es obligatorio")
    private String isbn;

    @NotBlank(message = "El titulo es obligatorio")
    private String titulo;

    @NotBlank(message = "El autor es obligatorio")
    private String autor;

    @NotBlank(message = "El genero es obligatorio")
    private String genero;

    @NotNull(message = "El anio de publicacion es obligatorio")
    private Integer anioPublicacion;

    @NotNull(message = "Las copias totales son obligatorias")
    @Min(value = 0, message = "Las copias totales no pueden ser negativas")
    private Integer copiasTotales;

    @NotNull(message = "Las copias disponibles son obligatorias")
    @Min(value = 0, message = "Las copias disponibles no pueden ser negativas")
    private Integer copiasDisponibles;
}
