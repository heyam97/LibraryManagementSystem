package com.jhra.library.security.Dtos;

import com.jhra.library.security.Enums.UserRole;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record RegisterByAdminDto(
    @Email
    String email,
    @Size(min = 6, max = 20, message = "Password must be between 6 and 20 characters") 
    String password,
    @Size(max=15, message = "Phone number must not exceed 15 characters") 
    String phone,
    @NotBlank(message = "Username must not be empty")
    String username,
    @NotNull(message = "User role must be specified")
    UserRole role
) {
}