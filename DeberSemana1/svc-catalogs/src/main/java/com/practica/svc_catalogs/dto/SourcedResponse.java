package com.practica.svc_catalogs.dto;

public record SourcedResponse<T>(String source, long timeMs, T data) {
}
