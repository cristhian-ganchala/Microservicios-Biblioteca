package com.practica.svc_catalogs.controller;

import com.practica.svc_catalogs.dto.BookRequest;
import com.practica.svc_catalogs.dto.SourcedResponse;
import com.practica.svc_catalogs.model.Book;
import com.practica.svc_catalogs.service.BookService;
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
public class BookController {

    private final BookService bookService;

    public BookController(BookService bookService) {
        this.bookService = bookService;
    }

    @GetMapping("/books/{isbn}")
    public SourcedResponse<Book> findByIsbn(@PathVariable String isbn) {
        return bookService.findByIsbn(isbn);
    }

    @PostMapping("/books")
    @ResponseStatus(HttpStatus.CREATED)
    public Book create(@Valid @RequestBody BookRequest dto) {
        return bookService.create(dto);
    }

    @GetMapping("/catalog/health")
    public Map<String, String> health() {
        return Map.of("service", "svc-catalogs", "status", "UP");
    }
}
