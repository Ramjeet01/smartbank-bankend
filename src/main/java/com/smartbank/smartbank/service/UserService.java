package com.smartbank.smartbank.service;

import com.smartbank.smartbank.dto.*;
import com.smartbank.smartbank.entity.User;
import com.smartbank.smartbank.repository.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public RegisterResponse registerUser(RegisterRequest registerRequest) {
        // Check whether email already exists
        if(userRepository.existsByEmail(registerRequest.getEmail())) {
            throw new IllegalStateException("Email already exists");
        }

        //Create User Object
        User user = new User();
        user.setFullName(registerRequest.getFullName());
        user.setEmail(registerRequest.getEmail());
        user.setPhoneNumber(registerRequest.getPhoneNumber());

        //Encrypt Password
        user.setPassword(passwordEncoder.encode(registerRequest.getPassword()));

        //Save Customer
        User savedUser = userRepository.save(user);

        //Return Response without password
        return new RegisterResponse(
                savedUser.getId(),
                savedUser.getFullName(),
                savedUser.getEmail(),
                "Registration Successful"
        );

    }
    @Transactional
    public UserProfileResponse updateProfile(
            String email,
            UpdateProfileRequest request) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (request.getFullName() == null ||
                request.getFullName().isBlank()) {
            throw new RuntimeException("Full name is required");
        }

        if (request.getPhoneNumber() == null ||
                request.getPhoneNumber().isBlank()) {
            throw new RuntimeException("Phone number is required");
        }

        String fullName = request.getFullName().trim();

        if (userRepository.existsByFullNameAndIdNot(
                fullName, user.getId())) {
            throw new RuntimeException("Full name already exists");
        }

        user.setFullName(fullName);
        user.setPhoneNumber(request.getPhoneNumber().trim());

        User savedUser = userRepository.save(user);

        return new UserProfileResponse(
                savedUser.getId(),
                savedUser.getFullName(),
                savedUser.getEmail(),
                savedUser.getPhoneNumber(),
                savedUser.getRole(),
                savedUser.getCreatedAt()
        );
    }
    @Transactional
    public void changePassword(
            String email,
            ChangePasswordRequest request) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        if (request.getCurrentPassword() == null ||
                request.getCurrentPassword().isBlank()) {
            throw new RuntimeException("Current password is required");
        }

        if (request.getNewPassword() == null ||
                request.getNewPassword().length() < 8) {
            throw new RuntimeException(
                    "New password must contain at least 8 characters");
        }

        if (!request.getNewPassword().equals(
                request.getConfirmPassword())) {
            throw new RuntimeException("Passwords do not match");
        }

        if (!passwordEncoder.matches(
                request.getCurrentPassword(),
                user.getPassword())) {
            throw new RuntimeException("Current password is incorrect");
        }

        if (passwordEncoder.matches(
                request.getNewPassword(),
                user.getPassword())) {
            throw new RuntimeException(
                    "New password must be different from current password");
        }

        user.setPassword(
                passwordEncoder.encode(request.getNewPassword())
        );

        userRepository.save(user);
    }
}
