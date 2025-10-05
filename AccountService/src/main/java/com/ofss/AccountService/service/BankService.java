package com.ofss.AccountService.service;

import com.ofss.AccountService.DTO.BankResponseDTO;
import java.util.List;

public interface BankService {
    List<BankResponseDTO> getAllBanks();
    BankResponseDTO getBankById(Long id);
    BankResponseDTO createBank(BankResponseDTO dto);
    BankResponseDTO updateBank(Long id, BankResponseDTO dto);
    BankResponseDTO partialUpdateBank(Long id, BankResponseDTO dto);
    void deleteBank(Long id);
}
