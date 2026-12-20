package com.practica.svc_catalogs.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "libros")
public class Libro {

    @Id
    private String isbn;

    private String titulo;
    private String autor;
    private String genero;
    private Integer anioPublicacion;
    private Boolean disponible;
    private Integer copiasTotales;
    private Integer copiasDisponibles;
}
