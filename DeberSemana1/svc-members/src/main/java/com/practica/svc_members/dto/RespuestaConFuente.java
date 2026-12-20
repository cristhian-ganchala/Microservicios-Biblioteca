package com.practica.svc_members.dto;

public record RespuestaConFuente<T>(String fuente, long tiempoMs, T data) {
}
