package com.ofss.AccountService.service;

import com.ofss.AccountService.DTO.AccountResponseDTO;
import com.ofss.AccountService.models.Account;

import java.math.BigDecimal;
import java.util.List;

public interface AccountService {
    List<AccountResponseDTO> getAllAccounts();
    AccountResponseDTO getAccountById(Long id);
    AccountResponseDTO createAccount(AccountResponseDTO dto);
    AccountResponseDTO updateAccount(Long id, AccountResponseDTO dto);
    AccountResponseDTO partialUpdateAccount(Long id, AccountResponseDTO dto);
    void deleteAccountById(Long id);
    AccountResponseDTO depositMoney(Long id, BigDecimal amount);

    AccountResponseDTO withdrawMoney(Long id, BigDecimal amount);
    AccountResponseDTO transferMoney(Long sourceId, Long targetId, BigDecimal amount);





//
}