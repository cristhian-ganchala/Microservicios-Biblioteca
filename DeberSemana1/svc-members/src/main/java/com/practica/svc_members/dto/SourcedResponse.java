package com.practica.svc_members.dto;

public record SourcedResponse<T>(String source, long timeMs, T data) {
}
