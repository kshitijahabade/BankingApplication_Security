package com.ofss.AccountService.service;

import com.ofss.AccountService.DTO.CustomerCreateRequest;
import com.ofss.AccountService.DTO.CustomerResponseDTO;
import com.ofss.AccountService.models.Customer;
import com.ofss.AccountService.models.Role;
import com.ofss.AccountService.repository.CustomerRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class CustomerServiceImpl implements CustomerService {

    private final PasswordEncoder passwordEncoder;
    private final CustomerRepository customerRepository;

    @Override
    public List<CustomerResponseDTO> getAllCustomers() {
        return customerRepository.findAll().stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public CustomerResponseDTO getCustomerById(Long id) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Customer not found with id: " + id));
        return mapToDTO(customer);
    }

    @Override
    public CustomerResponseDTO createCustomer(CustomerCreateRequest req) {
        Customer customer = new Customer();
        customer.setName(req.getName());
        customer.setEmail(req.getEmail());
        customer.setPhone(req.getPhone());
        customer.setAddress(req.getAddress());

        // ✅ encode password from request
        if (req.getPassword() == null || req.getPassword().isBlank()) {
            throw new IllegalArgumentException("Password cannot be null or blank");
        }
        customer.setPassword(passwordEncoder.encode(req.getPassword()));

        customer.setEnabled(true);
        customer.setRole(Role.CUSTOMER);

        Customer saved = customerRepository.save(customer);
        return mapToDTO(saved);
    }

    @Override
    public CustomerResponseDTO updateCustomer(Long id, CustomerCreateRequest req) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Customer not found with id: " + id));

        customer.setName(req.getName());
        customer.setEmail(req.getEmail());
        customer.setPhone(req.getPhone());
        customer.setAddress(req.getAddress());

        // ✅ encode password if updated
        if (req.getPassword() != null && !req.getPassword().isBlank()) {
            customer.setPassword(passwordEncoder.encode(req.getPassword()));
        }

        Customer updated = customerRepository.save(customer);
        return mapToDTO(updated);
    }

    @Override
    public CustomerResponseDTO partialUpdateCustomer(Long id, CustomerCreateRequest req) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Customer not found with id: " + id));

        if (req.getName() != null) customer.setName(req.getName());
        if (req.getEmail() != null) customer.setEmail(req.getEmail());
        if (req.getPhone() != null) customer.setPhone(req.getPhone());
        if (req.getAddress() != null) customer.setAddress(req.getAddress());

        if (req.getPassword() != null && !req.getPassword().isBlank()) {
            customer.setPassword(passwordEncoder.encode(req.getPassword()));
        }

        Customer updated = customerRepository.save(customer);
        return mapToDTO(updated);
    }

    @Override
    public void deleteCustomer(Long id) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Customer not found with id: " + id));
        customerRepository.delete(customer);
    }

    // ✅ Map Customer → Response DTO (no password exposed)
    private CustomerResponseDTO mapToDTO(Customer c) {
        return new CustomerResponseDTO(
                c.getCustomerId(),
                c.getName(),
                c.getEmail(),
                c.getPhone(),
                c.getAddress()
        );
    }
}
