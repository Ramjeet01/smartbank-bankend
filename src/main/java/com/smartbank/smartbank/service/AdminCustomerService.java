package com.smartbank.smartbank.service;

import com.smartbank.smartbank.dto.CustomerResponse;
import com.smartbank.smartbank.entity.User;
import com.smartbank.smartbank.repository.UserRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AdminCustomerService {

    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public Page<CustomerResponse> getCustomers(
            String keyword,
            int page,
            int size
    ) {

        if (page < 0) {
            throw new IllegalArgumentException("Page cannot be negative");
        }

        if (size < 1 || size > 50) {
            throw new IllegalArgumentException(
                    "Page size must be between 1 and 50"
            );
        }

        String searchKeyword = keyword == null ? "" : keyword.trim();

        Page<User> customers = userRepository.searchCustomers(
                searchKeyword,
                PageRequest.of(page, size)
        );

        return customers.map(user -> new CustomerResponse(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getPhoneNumber(),
                user.getCreatedAt()
        ));
    }
}