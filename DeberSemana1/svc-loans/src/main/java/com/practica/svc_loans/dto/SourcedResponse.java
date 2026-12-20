package com.practica.svc_loans.dto;

public record SourcedResponse<T>(String source, long timeMs, T data) {
}
