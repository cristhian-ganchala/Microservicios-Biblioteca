package com.practica.svc_loans.repository;

import com.practica.svc_loans.model.Prestamo;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PrestamoRepository extends JpaRepository<Prestamo, String> {
}
