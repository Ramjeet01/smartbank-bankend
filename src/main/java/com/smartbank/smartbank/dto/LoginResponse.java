package com.smartbank.smartbank.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

@Getter
@AllArgsConstructor
public class LoginResponse {

    private String token;
    private String tokenType;
    private long expiresIn;
    private String email;
    private String message;

    // Custom constructor
    public LoginResponse(
            String token,
            String email,
            long expiration,
            String message
    ) {
        this.token = token;
        this.tokenType = "Bearer";
        this.expiresIn = expiration;
        this.email = email;
        this.message = message;
    }

}
