package com.practica.svc_catalogs.repository;

import com.practica.svc_catalogs.model.Libro;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LibroRepository extends JpaRepository<Libro, String> {
}
