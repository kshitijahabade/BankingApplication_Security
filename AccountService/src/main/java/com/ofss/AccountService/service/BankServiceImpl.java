package com.ofss.AccountService.service;

import com.ofss.AccountService.DTO.BankResponseDTO;
import com.ofss.AccountService.models.Bank;
import com.ofss.AccountService.repository.BankRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class BankServiceImpl implements BankService {

    private final BankRepository bankRepository;

    @Override
    public List<BankResponseDTO> getAllBanks() {
        return bankRepository.findAll().stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public BankResponseDTO getBankById(Long id) {
        Bank bank = bankRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Bank not found with id: " + id));
        return mapToDTO(bank);
    }

    @Override
    public BankResponseDTO createBank(BankResponseDTO dto) {
        Bank bank = new Bank();
        bank.setName(dto.getName());
        bank.setIfscCode(dto.getIfscCode());
        bank.setAddress(dto.getAddress());

        // 🔹 Check for duplicate IFSC CODE before saving
        if (bankRepository.findByIfscCode(dto.getIfscCode()).isPresent()) {
            throw new RuntimeException("IFSC CODE already exists!");
        }
        Bank saved = bankRepository.saveAndFlush(bank);
        return mapToDTO(saved);
    }

    @Override
    public BankResponseDTO updateBank(Long id, BankResponseDTO dto) {
        Bank bank = bankRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Bank not found with id: " + id));
        bank.setName(dto.getName());
        bank.setIfscCode(dto.getIfscCode());
        bank.setAddress(dto.getAddress());
        Bank updated = bankRepository.saveAndFlush(bank);
        return mapToDTO(updated);
    }

    @Override
    public BankResponseDTO partialUpdateBank(Long id, BankResponseDTO dto) {
        Bank bank = bankRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Bank not found with id: " + id));

        if (dto.getName() != null) bank.setName(dto.getName());
        if (dto.getIfscCode() != null) bank.setIfscCode(dto.getIfscCode());
        if (dto.getAddress() != null) bank.setAddress(dto.getAddress());

        Bank updated = bankRepository.saveAndFlush(bank);
        return mapToDTO(updated);
    }

    @Override
    public void deleteBank(Long id) {
        Bank bank = bankRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Bank not found with id: " + id));
        bankRepository.delete(bank);
    }

    private BankResponseDTO mapToDTO(Bank b) {
        return new BankResponseDTO(
                b.getId(),
                b.getName(),
                b.getIfscCode(),
                b.getAddress()
        );
    }
}
