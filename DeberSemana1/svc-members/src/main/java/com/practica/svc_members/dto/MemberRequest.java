package com.practica.svc_members.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class MemberRequest {

    @NotBlank(message = "Name is required")
    private String name;

    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    private String email;

    @NotBlank(message = "Member type is required")
    @Pattern(regexp = "STUDENT|TEACHER|EXTERNAL",
            message = "Member type must be STUDENT, TEACHER or EXTERNAL")
    private String memberType;
}
