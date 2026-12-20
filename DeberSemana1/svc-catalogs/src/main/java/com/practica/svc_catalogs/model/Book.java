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
@Table(name = "books")
public class Book {

    @Id
    private String isbn;

    private String title;
    private String author;
    private String genre;
    private Integer publicationYear;
    private Boolean available;
    private Integer totalCopies;
    private Integer availableCopies;
}
