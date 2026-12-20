package com.practica.svc_loans.service;

import com.practica.svc_loans.dto.LoanRequest;
import com.practica.svc_loans.dto.SourcedResponse;
import com.practica.svc_loans.model.Loan;
import com.practica.svc_loans.repository.LoanRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.ObjectMapper;

import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

@Service
public class LoanService {

    private static final String CACHE_PREFIX = "loan:";
    private static final int LOAN_DAYS = 14;
    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("EEE MMM dd yyyy", Locale.ENGLISH);

    private final LoanRepository loanRepository;
    private final StringRedisTemplate redis;
    private final ObjectMapper objectMapper;
    private final Duration ttl;
    private final long simulatedLatencyMs;

    public LoanService(LoanRepository loanRepository,
                       StringRedisTemplate redis,
                       ObjectMapper objectMapper,
                       @Value("${app.cache.ttl-seconds}") long ttlSeconds,
                       @Value("${app.db.simulated-latency-ms}") long simulatedLatencyMs) {
        this.loanRepository = loanRepository;
        this.redis = redis;
        this.objectMapper = objectMapper;
        this.ttl = Duration.ofSeconds(ttlSeconds);
        this.simulatedLatencyMs = simulatedLatencyMs;
    }

    public Loan create(LoanRequest dto) {
        LocalDate today = LocalDate.now();
        Loan loan = new Loan(
                "LOAN-" + System.currentTimeMillis(),
                dto.getIsbn(),
                dto.getMemberId(),
                today.format(DATE_FORMAT),
                today.plusDays(LOAN_DAYS).format(DATE_FORMAT),
                null,
                "ACTIVE");
        return loanRepository.save(loan);
    }

    public SourcedResponse<Loan> findById(String id) {
        long start = System.nanoTime();
        String key = CACHE_PREFIX + id;

        String cached = redis.opsForValue().get(key);
        if (cached != null) {
            Loan loan = objectMapper.readValue(cached, Loan.class);
            return new SourcedResponse<>("REDIS CACHE", elapsedMs(start), loan);
        }

        simulateDatabaseLatency();
        Loan loan = getFromDatabase(id);

        redis.opsForValue().set(key, objectMapper.writeValueAsString(loan), ttl);
        return new SourcedResponse<>("DATABASE", elapsedMs(start), loan);
    }

    public Loan returnLoan(String id) {
        Loan loan = getFromDatabase(id);
        if ("RETURNED".equals(loan.getStatus())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Loan " + id + " has already been returned");
        }

        loan.setActualReturnDate(LocalDate.now().format(DATE_FORMAT));
        loan.setStatus("RETURNED");
        Loan saved = loanRepository.save(loan);

        redis.delete(CACHE_PREFIX + id);
        return saved;
    }

    private Loan getFromDatabase(String id) {
        return loanRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Loan not found with ID " + id));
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
