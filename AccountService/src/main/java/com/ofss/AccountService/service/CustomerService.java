package com.ofss.AccountService.service;

import com.ofss.AccountService.DTO.CustomerCreateRequest;
import com.ofss.AccountService.DTO.CustomerResponseDTO;

import java.util.List;

public interface CustomerService {
    List<CustomerResponseDTO> getAllCustomers();
    CustomerResponseDTO getCustomerById(Long id);
    CustomerResponseDTO createCustomer(CustomerCreateRequest req);
    CustomerResponseDTO updateCustomer(Long id, CustomerCreateRequest req);
    CustomerResponseDTO partialUpdateCustomer(Long id, CustomerCreateRequest req);
    void deleteCustomer(Long id);
}
