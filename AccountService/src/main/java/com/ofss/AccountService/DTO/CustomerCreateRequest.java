package com.ofss.AccountService.DTO;

import lombok.Data;

@Data
public class CustomerCreateRequest {
    private String name;
    private String email;
    private String phone;
    private String address;
    private String password;   // ✅ only here for input
}

