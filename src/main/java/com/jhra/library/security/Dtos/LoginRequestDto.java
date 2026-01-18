package com.jhra.library.security.Dtos;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;

public record LoginRequestDto(
    @Email
    String email,
    @Size(min = 6, max = 20, message = "Password must be between 6 and 20 characters")
    String password) {
}