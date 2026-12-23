package com.smartbank.smartbank.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class RegisterRequest {

    @NotBlank(message = "Full Name is required")
    @Size(max=100)
    private String fullName;

    @NotBlank(message = "Email is required")
    @Email(message = "Enter a valid email")
    private String email;

    @NotBlank(message = "Password is required")
    @Size(min = 8, message = "Password must obtain at least 8 characters")
    private String password;

    @Pattern(
            regexp = "^\\+?[0-9]{10,15}$",
            message = "Enter a valid phone number"
    )
    private String phoneNumber;
}
