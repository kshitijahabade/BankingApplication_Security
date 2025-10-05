package com.ofss.AccountService.controllers;

import com.ofss.AccountService.DTO.BankResponseDTO;
import com.ofss.AccountService.service.BankService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/banks")
@RequiredArgsConstructor
public class BankController {

    private final BankService bankService;

    @GetMapping
    public ResponseEntity<?> getAllBanks() {
        List<BankResponseDTO> banks = bankService.getAllBanks();
        if (banks.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("No banks found");
        }
        return ResponseEntity.ok(banks);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getBankById(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(bankService.getBankById(id));
        } catch (RuntimeException ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ex.getMessage());
        }
    }

    @PostMapping
    public ResponseEntity<?> createBank(@RequestBody BankResponseDTO dto) {
        try {
            return ResponseEntity.status(HttpStatus.CREATED).body(bankService.createBank(dto));
        } catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Failed to create bank: " + ex.getMessage());
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateBank(@PathVariable Long id, @RequestBody BankResponseDTO dto) {
        try {
            return ResponseEntity.ok(bankService.updateBank(id, dto));
        } catch (RuntimeException ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ex.getMessage());
        }
    }

    @PatchMapping("/{id}")
    public ResponseEntity<?> partialUpdateBank(@PathVariable Long id, @RequestBody BankResponseDTO dto) {
        try {
            return ResponseEntity.ok(bankService.partialUpdateBank(id, dto));
        } catch (RuntimeException ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ex.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteBank(@PathVariable Long id) {
        try {
            bankService.deleteBank(id);
            return ResponseEntity.ok("Bank deleted successfully with id: " + id);
        } catch (RuntimeException ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ex.getMessage());
        }
    }
}
