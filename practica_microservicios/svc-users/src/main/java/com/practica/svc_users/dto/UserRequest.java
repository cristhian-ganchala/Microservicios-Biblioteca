package com.practica.svc_users.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data

public class UserRequest {

    @NotBlank(message = "El usuario es obligatorio")
    private String name;

    @NotBlank(message = "El usuario es obligatorio")
    private String username;

    @Email(message = "Formato invalido")
    @NotBlank(message = "El email es obligatorio")
    private String email;



}
