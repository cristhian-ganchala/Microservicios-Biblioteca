package com.practica.svc_catalogs.service;

import com.practica.svc_catalogs.dto.BookRequest;
import com.practica.svc_catalogs.dto.SourcedResponse;
import com.practica.svc_catalogs.model.Book;
import com.practica.svc_catalogs.repository.BookRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.ObjectMapper;

import java.time.Duration;

@Service
public class BookService {

    private static final String CACHE_PREFIX = "book:";

    private final BookRepository bookRepository;
    private final StringRedisTemplate redis;
    private final ObjectMapper objectMapper;
    private final Duration ttl;
    private final long simulatedLatencyMs;

    public BookService(BookRepository bookRepository,
                       StringRedisTemplate redis,
                       ObjectMapper objectMapper,
                       @Value("${app.cache.ttl-seconds}") long ttlSeconds,
                       @Value("${app.db.simulated-latency-ms}") long simulatedLatencyMs) {
        this.bookRepository = bookRepository;
        this.redis = redis;
        this.objectMapper = objectMapper;
        this.ttl = Duration.ofSeconds(ttlSeconds);
        this.simulatedLatencyMs = simulatedLatencyMs;
    }

    public SourcedResponse<Book> findByIsbn(String isbn) {
        long start = System.nanoTime();
        String key = CACHE_PREFIX + isbn;

        String cached = redis.opsForValue().get(key);
        if (cached != null) {
            Book book = objectMapper.readValue(cached, Book.class);
            return new SourcedResponse<>("REDIS CACHE", elapsedMs(start), book);
        }

        simulateDatabaseLatency();
        Book book = bookRepository.findById(isbn)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Book not found with ISBN " + isbn));

        redis.opsForValue().set(key, objectMapper.writeValueAsString(book), ttl);
        return new SourcedResponse<>("DATABASE", elapsedMs(start), book);
    }

    public Book create(BookRequest dto) {
        if (bookRepository.existsById(dto.getIsbn())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "A book with ISBN " + dto.getIsbn() + " already exists");
        }
        if (dto.getAvailableCopies() > dto.getTotalCopies()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Available copies cannot be greater than total copies");
        }

        Book book = new Book(
                dto.getIsbn(),
                dto.getTitle(),
                dto.getAuthor(),
                dto.getGenre(),
                dto.getPublicationYear(),
                dto.getAvailableCopies() > 0,
                dto.getTotalCopies(),
                dto.getAvailableCopies());

        Book saved = bookRepository.save(book);
        redis.delete(CACHE_PREFIX + saved.getIsbn());
        return saved;
    }

    private void simulateDatabaseLatency() {
        if (simulatedLatencyMs <= 0) return;
        try {
            Thread.sleep(simulatedLatencyMs);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private long elapsedMs(long startNanos) {
        return (System.nanoTime() - startNanos) / 1_000_000;
    }
}
