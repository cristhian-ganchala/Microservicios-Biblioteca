package com.practica.svc_loans.controller;

import com.practica.svc_loans.dto.LoanRequest;
import com.practica.svc_loans.dto.SourcedResponse;
import com.practica.svc_loans.model.Loan;
import com.practica.svc_loans.service.LoanService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/loans")
public class LoanController {

    private final LoanService loanService;

    public LoanController(LoanService loanService) {
        this.loanService = loanService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Loan create(@Valid @RequestBody LoanRequest dto) {
        return loanService.create(dto);
    }

    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of("service", "svc-loans", "status", "UP");
    }

    @GetMapping("/{id}")
    public SourcedResponse<Loan> findById(@PathVariable String id) {
        return loanService.findById(id);
    }

    @PutMapping("/{id}/return")
    public Loan returnLoan(@PathVariable String id) {
        return loanService.returnLoan(id);
    }
}
