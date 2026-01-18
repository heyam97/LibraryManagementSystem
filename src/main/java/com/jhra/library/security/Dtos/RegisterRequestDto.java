package com.jhra.library.security.Dtos;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterRequestDto(
    @Email String email,
    @Size(min = 6, max = 20, message = "Password must be between 6 and 20 characters") 
    String password,
    @NotBlank
    @Size(max=15, message = "Phone number must not exceed 15 characters") 
    String phone,
    @NotBlank
    String username) {
}
