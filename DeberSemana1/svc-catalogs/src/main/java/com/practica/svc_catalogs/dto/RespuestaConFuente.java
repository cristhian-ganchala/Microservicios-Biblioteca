package com.practica.svc_catalogs.dto;

public record RespuestaConFuente<T>(String fuente, long tiempoMs, T data) {
}
