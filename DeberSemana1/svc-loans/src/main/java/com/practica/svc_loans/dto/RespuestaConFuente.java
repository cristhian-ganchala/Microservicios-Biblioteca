package com.practica.svc_loans.dto;

public record RespuestaConFuente<T>(String fuente, long tiempoMs, T data) {
}
