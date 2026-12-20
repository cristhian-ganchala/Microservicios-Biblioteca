package com.practica.svc_loans.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class LoanRequest {

    @NotBlank(message = "Book ISBN is required")
    private String isbn;

    @NotBlank(message = "Member ID is required")
    private String memberId;
}
