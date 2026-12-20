package com.practica.svc_members.repository;

import com.practica.svc_members.model.Miembro;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MiembroRepository extends JpaRepository<Miembro, String> {

    boolean existsByEmail(String email);
}
