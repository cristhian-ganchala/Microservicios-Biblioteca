package com.practica.svc_orders.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data

public class OrderRequest {

    @NotBlank(message = "El detalle es obligatorio")
    private String description;

    @NotNull(message = "El usuario es obligatorio")
    private Long userId;
}
