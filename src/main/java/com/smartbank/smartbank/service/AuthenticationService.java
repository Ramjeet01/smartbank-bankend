package com.smartbank.smartbank.service;

import com.smartbank.smartbank.dto.LoginRequest;
import com.smartbank.smartbank.dto.LoginResponse;
import com.smartbank.smartbank.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthenticationService {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    @Value("${app.jwt.expiration}")
    private long expiration;

    public LoginResponse login(LoginRequest loginRequest) {

        //Authenticate Customer
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        loginRequest.getEmail(),
                        loginRequest.getPassword()
                )
        );

        //Generate JWT
        String token = jwtService.generateToken(loginRequest.getEmail());


        //Return Login Response
        return new LoginResponse(
                token,
                loginRequest.getEmail(),
                expiration,
                "Login Successful"
        );
    }
}
