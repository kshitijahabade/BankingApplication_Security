package com.ofss.AccountService.controllers;

import com.ofss.AccountService.DTO.CustomerCreateRequest;
import com.ofss.AccountService.DTO.CustomerResponseDTO;
import com.ofss.AccountService.service.CustomerService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/customers")
@RequiredArgsConstructor
public class CustomerController {

    private final CustomerService customerService;

    // ✅ Get all customers
    @GetMapping
    public ResponseEntity<List<CustomerResponseDTO>> getAllCustomers() {
        return ResponseEntity.ok(customerService.getAllCustomers());
    }

    // ✅ Get customer by ID
    @GetMapping("/{id}")
    public ResponseEntity<CustomerResponseDTO> getCustomerById(@PathVariable Long id) {
        return ResponseEntity.ok(customerService.getCustomerById(id));
    }

    // ✅ Create new customer (Admin use)
    @PostMapping
    public ResponseEntity<CustomerResponseDTO> createCustomer(@RequestBody CustomerCreateRequest req) {
        CustomerResponseDTO created = customerService.createCustomer(req);
        return ResponseEntity.ok(created);
    }

    // ✅ Full update (PUT)
    @PutMapping("/{id}")
    public ResponseEntity<CustomerResponseDTO> updateCustomer(
            @PathVariable Long id,
            @RequestBody CustomerCreateRequest req) {
        CustomerResponseDTO updated = customerService.updateCustomer(id, req);
        return ResponseEntity.ok(updated);
    }

    // ✅ Partial update (PATCH)
    @PatchMapping("/{id}")
    public ResponseEntity<CustomerResponseDTO> partialUpdateCustomer(
            @PathVariable Long id,
            @RequestBody CustomerCreateRequest req) {
        CustomerResponseDTO updated = customerService.partialUpdateCustomer(id, req);
        return ResponseEntity.ok(updated);
    }

    // ✅ Delete customer
    @DeleteMapping("/{id}")
    public ResponseEntity<Object> deleteCustomer(@PathVariable Long id) {
        customerService.deleteCustomer(id);
        return ResponseEntity.status(HttpStatus.OK).body("Customer Deleted Successfully with ID : "+id);
    }
}
