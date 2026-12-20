package com.practica.svc_catalogs.repository;

import com.practica.svc_catalogs.model.Book;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BookRepository extends JpaRepository<Book, String> {
}
