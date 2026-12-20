package com.practica.svc_loans.model;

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
@Table(name = "loans")
public class Loan {

    @Id
    private String id;

    private String isbn;
    private String memberId;
    private String loanDate;
    private String expectedReturnDate;
    private String actualReturnDate;
    private String status;
}
