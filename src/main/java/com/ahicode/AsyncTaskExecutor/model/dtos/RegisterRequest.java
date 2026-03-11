package com.ahicode.AsyncTaskExecutor.model.dtos;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank(message = "Email is required")
        @Email(message = "Invalid email format")
        String email,

        @NotBlank(message = "Nickname is required")
        @Size(min = 3, max = 40, message = "Nickname must be between 3 and 40 characters")
        String nickname,

        @NotBlank(message = "Password is required")
        @Size(min = 3, max = 40, message = "Password must be between 3 and 40 characters")
        String password
) {
    
}
