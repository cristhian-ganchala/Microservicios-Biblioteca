package com.practica.svc_members.model;

import jakarta.persistence.Column;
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
@Table(name = "miembros")
public class Miembro {

    @Id
    private String id;

    private String nombre;

    @Column(unique = true, nullable = false)
    private String email;

    private String tipoMiembro;
    private String fechaRegistro;
    private Integer prestamosActivos;
}
