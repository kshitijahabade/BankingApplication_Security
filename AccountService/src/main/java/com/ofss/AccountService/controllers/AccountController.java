package com.ofss.AccountService.controllers;

import com.ofss.AccountService.DTO.AccountResponseDTO;
import com.ofss.AccountService.service.AccountService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/v1/accounts")
@RequiredArgsConstructor
public class AccountController {

    private final AccountService accountService;

    // ✅ List all accounts (ADMIN + CUSTOMER if allowed by security)
    @GetMapping
    public ResponseEntity<List<AccountResponseDTO>> getAllAccounts() {
        return ResponseEntity.ok(accountService.getAllAccounts());
    }

    // ✅ Get account by ID
    @GetMapping("/{id}")
    public ResponseEntity<AccountResponseDTO> getAccountById(@PathVariable Long id) {
        return ResponseEntity.ok(accountService.getAccountById(id));
    }

    // ✅ Create new account
    @PostMapping
    public ResponseEntity<AccountResponseDTO> createAccount(@RequestBody AccountResponseDTO dto) {
        return new ResponseEntity<>(accountService.createAccount(dto), HttpStatus.CREATED);
    }

    // ✅ Update account fully
    @PutMapping("/{id}")
    public ResponseEntity<AccountResponseDTO> updateAccount(@PathVariable Long id, @RequestBody AccountResponseDTO dto) {
        return ResponseEntity.ok(accountService.updateAccount(id, dto));
    }

    // ✅ Partial update
    @PatchMapping("/{id}")
    public ResponseEntity<AccountResponseDTO> partialUpdateAccount(@PathVariable Long id, @RequestBody AccountResponseDTO dto) {
        return ResponseEntity.ok(accountService.partialUpdateAccount(id, dto));
    }

    // ✅ Delete account
    @DeleteMapping("/{id}")
    public ResponseEntity<Object> deleteAccount(@PathVariable Long id) {
        accountService.deleteAccountById(id);
        return ResponseEntity.status(HttpStatus.OK).body("Account Deleted Successfully with ID : "+id);
    }

    // ✅ Deposit money
    @PostMapping("/{id}/deposit")
    public ResponseEntity<AccountResponseDTO> deposit(@PathVariable Long id, @RequestParam BigDecimal amount) {
        return ResponseEntity.ok(accountService.depositMoney(id, amount));
    }

    // ✅ Withdraw money
    @PostMapping("/{id}/withdraw")
    public ResponseEntity<AccountResponseDTO> withdraw(@PathVariable Long id, @RequestParam BigDecimal amount) {
        return ResponseEntity.ok(accountService.withdrawMoney(id, amount));
    }

    // ✅ Transfer money
    @PostMapping("/{sourceId}/transfer/{targetId}")
    public ResponseEntity<AccountResponseDTO> transfer(
            @PathVariable Long sourceId,
            @PathVariable Long targetId,
            @RequestParam BigDecimal amount) {
        return ResponseEntity.ok(accountService.transferMoney(sourceId, targetId, amount));
    }
}
