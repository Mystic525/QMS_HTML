package com.qms.modules.masterdata.controller;

import com.qms.common.web.ApiResponse;
import com.qms.modules.masterdata.entity.Customer;
import com.qms.modules.masterdata.repository.CustomerRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 고객(OEM) 기준정보 API.
 */
@RestController
@RequestMapping("/api/masterdata/customers")
@RequiredArgsConstructor
public class CustomerController {

    private final CustomerRepository customerRepository;

    public record CustomerRequest(@NotBlank String code, @NotBlank String name) {
    }

    @GetMapping
    @PreAuthorize("hasAuthority('masterdata:read')")
    public ApiResponse<List<Customer>> list() {
        return ApiResponse.ok(customerRepository.findAll());
    }

    @PostMapping
    @PreAuthorize("hasAuthority('masterdata:write')")
    public ApiResponse<Customer> create(@Valid @RequestBody CustomerRequest req) {
        Customer c = new Customer();
        c.setCode(req.code());
        c.setName(req.name());
        return ApiResponse.ok(customerRepository.save(c));
    }
}
