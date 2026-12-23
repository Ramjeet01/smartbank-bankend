package com.smartbank.smartbank.controller;

import com.smartbank.smartbank.dto.CustomerResponse;
import com.smartbank.smartbank.service.AdminCustomerService;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/customers")
@RequiredArgsConstructor
public class AdminCustomerController {

    private final AdminCustomerService adminCustomerService;

    @GetMapping
    public Page<CustomerResponse> getCustomers(

            @RequestParam(defaultValue = "") String keyword,

            @RequestParam(defaultValue = "0") int page,

            @RequestParam(defaultValue = "10") int size

    ) {

        return adminCustomerService.getCustomers(
                keyword,
                page,
                size
        );
    }
}