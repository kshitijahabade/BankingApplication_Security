package com.ofss.AccountService.service;

import com.ofss.AccountService.DTO.*;
import com.ofss.AccountService.models.Account;
import com.ofss.AccountService.models.Bank;
import com.ofss.AccountService.models.Customer;
import com.ofss.AccountService.repository.AccountRepository;
import com.ofss.AccountService.repository.BankRepository;
import com.ofss.AccountService.repository.CustomerRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class AccountServiceImpl implements AccountService {

    private final AccountRepository accountRepository;
    private final CustomerRepository customerRepository;
    private final BankRepository bankRepository;

    @Override
    public List<AccountResponseDTO> getAllAccounts() {
        List<Account> accounts = (List<Account>) accountRepository.findAll();
        return accounts.stream().map(this::mapToDTO).collect(Collectors.toList());
    }

    @Override
    public AccountResponseDTO getAccountById(Long id) {
        Account acc = accountRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Account not found with id: " + id));
        return mapToDTO(acc);
    }

    @Override
    public AccountResponseDTO createAccount(AccountResponseDTO dto) {
        if (dto == null) throw new RuntimeException("Request body is required");
        if (dto.getCustomer() == null) throw new RuntimeException("Customer information is required");
        if (dto.getBank() == null) throw new RuntimeException("Bank information is required");

        // ✅ Check for duplicate account number before saving
        if (dto.getAccountNumber() != null &&
                accountRepository.findByAccountNumber(dto.getAccountNumber()).isPresent()) {
            throw new RuntimeException("Account number already exists!");
        }

        Account account = new Account();
        account.setAccountNumber(dto.getAccountNumber());
        account.setAccountType(dto.getAccountType());
        account.setBalance(dto.getBalance() != null ? dto.getBalance() : BigDecimal.ZERO);
        account.setStatus(dto.getStatus() != null ? dto.getStatus() : account.getStatus());
        account.setCreatedAt(dto.getCreatedAt() != null ? dto.getCreatedAt() : LocalDateTime.now());

        // Handle Customer
        Customer customer;
        CustomerResponseDTO cDto = dto.getCustomer();
        if (cDto.getCustomerId() != null) {
            customer = customerRepository.findById(cDto.getCustomerId())
                    .orElseThrow(() -> new RuntimeException("Customer not found with id: " + cDto.getCustomerId()));
        } else {
            customer = new Customer();
            customer.setName(cDto.getName());
            customer.setEmail(cDto.getEmail());
            customer.setPhone(cDto.getPhone());
            customer.setAddress(cDto.getAddress());
        }
        account.setCustomer(customer);

        // Handle Bank
        Bank bank;
        BankResponseDTO bDto = dto.getBank();
        if (bDto.getId() != null) {
            bank = bankRepository.findById(bDto.getId())
                    .orElseThrow(() -> new RuntimeException("Bank not found with id: " + bDto.getId()));
        } else {
            bank = new Bank();
            bank.setName(bDto.getName());
            bank.setIfscCode(bDto.getIfscCode());
            bank.setAddress(bDto.getAddress());
        }
        account.setBank(bank);

        Account saved = accountRepository.saveAndFlush(account);
        return mapToDTO(saved);
    }

    @Override
    public AccountResponseDTO updateAccount(Long id, AccountResponseDTO dto) {
        Account existing = accountRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Account not found with id: " + id));

        if (dto.getAccountNumber() != null) existing.setAccountNumber(dto.getAccountNumber());
        if (dto.getAccountType() != null) existing.setAccountType(dto.getAccountType());
        if (dto.getBalance() != null) existing.setBalance(dto.getBalance());
        if (dto.getStatus() != null) existing.setStatus(dto.getStatus());
        if (dto.getCreatedAt() != null) existing.setCreatedAt(dto.getCreatedAt());

        if (dto.getCustomer() != null) {
            CustomerResponseDTO cDto = dto.getCustomer();
            Customer customer;

            if (cDto.getCustomerId() != null) {
                customer = customerRepository.findById(cDto.getCustomerId())
                        .orElseThrow(() -> new RuntimeException("Customer not found with id: " + cDto.getCustomerId()));
            } else if (cDto.getEmail() != null) {
                customer = customerRepository.findByEmail(cDto.getEmail())
                        .orElseGet(() -> {
                            Customer newCustomer = new Customer();
                            newCustomer.setName(cDto.getName());
                            newCustomer.setEmail(cDto.getEmail());
                            newCustomer.setPhone(cDto.getPhone());
                            newCustomer.setAddress(cDto.getAddress());
                            return newCustomer;
                        });
            } else {
                customer = new Customer();
                customer.setName(cDto.getName());
                customer.setEmail(cDto.getEmail());
                customer.setPhone(cDto.getPhone());
                customer.setAddress(cDto.getAddress());
            }

            existing.setCustomer(customer);
        }

        if (dto.getBank() != null) {
            BankResponseDTO bDto = dto.getBank();
            Bank bank;

            if (bDto.getId() != null) {
                bank = bankRepository.findById(bDto.getId())
                        .orElseThrow(() -> new RuntimeException("Bank not found with id: " + bDto.getId()));
            } else if (bDto.getIfscCode() != null) {
                bank = bankRepository.findByIfscCode(bDto.getIfscCode())
                        .orElseThrow(() -> new RuntimeException("Bank not found with IFSC: " + bDto.getIfscCode()));
                bank.setName(bDto.getName());
                bank.setAddress(bDto.getAddress());
            } else {
                throw new RuntimeException("Bank id or IFSC is required for update");
            }

            existing.setBank(bank);
        }

        Account updated = accountRepository.saveAndFlush(existing);
        return mapToDTO(updated);
    }

    @Override
    @Transactional
    public AccountResponseDTO partialUpdateAccount(Long id, AccountResponseDTO dto) {
        Account existing = accountRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Account not found with id: " + id));

        if (dto.getAccountNumber() != null) existing.setAccountNumber(dto.getAccountNumber());
        if (dto.getAccountType() != null) existing.setAccountType(dto.getAccountType());
        if (dto.getBalance() != null) existing.setBalance(dto.getBalance());
        if (dto.getStatus() != null) existing.setStatus(dto.getStatus());
        if (dto.getCreatedAt() != null) existing.setCreatedAt(dto.getCreatedAt());

        if (dto.getCustomer() != null) {
            CustomerResponseDTO cDto = dto.getCustomer();
            Customer customer;

            if (cDto.getCustomerId() != null) {
                customer = customerRepository.findById(cDto.getCustomerId())
                        .orElseThrow(() -> new RuntimeException("Customer not found with id: " + cDto.getCustomerId()));
            } else {
                throw new RuntimeException("Customer id is required for partial update");
            }

            if (cDto.getName() != null) customer.setName(cDto.getName());
            if (cDto.getPhone() != null) customer.setPhone(cDto.getPhone());
            if (cDto.getAddress() != null) customer.setAddress(cDto.getAddress());

            existing.setCustomer(customer);
        }

        if (dto.getBank() != null) {
            BankResponseDTO bDto = dto.getBank();
            Bank bank;

            if (bDto.getId() != null) {
                bank = bankRepository.findById(bDto.getId())
                        .orElseThrow(() -> new RuntimeException("Bank not found with id: " + bDto.getId()));
            } else if (bDto.getIfscCode() != null) {
                bank = bankRepository.findByIfscCode(bDto.getIfscCode())
                        .orElseGet(() -> {
                            Bank newBank = new Bank();
                            newBank.setName(bDto.getName());
                            newBank.setIfscCode(bDto.getIfscCode());
                            newBank.setAddress(bDto.getAddress());
                            return newBank;
                        });
            } else {
                bank = existing.getBank();
            }

            if (bDto.getName() != null) bank.setName(bDto.getName());
            if (bDto.getAddress() != null) bank.setAddress(bDto.getAddress());

            existing.setBank(bank);
        }

        Account updated = accountRepository.saveAndFlush(existing);
        return mapToDTO(updated);
    }

    @Override
    @Transactional
    public void deleteAccountById(Long id) {
        Account existing = accountRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Account not found with id: " + id));

        accountRepository.delete(existing);
        accountRepository.flush();
    }

    @Override
    public AccountResponseDTO depositMoney(Long id, BigDecimal amount) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("Deposit amount must be greater than zero");
        }

        Account account = accountRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Account not found with id " + id));

        account.setBalance(account.getBalance().add(amount));
        Account saved = accountRepository.save(account);

        return mapToDTO(saved);
    }

    @Override
    public AccountResponseDTO withdrawMoney(Long id, BigDecimal amount) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("Withdrawal amount must be greater than zero");
        }

        Account account = accountRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Account not found with id " + id));

        if (account.getBalance().compareTo(amount) < 0) {
            throw new RuntimeException("Insufficient balance");
        }

        account.setBalance(account.getBalance().subtract(amount));
        Account saved = accountRepository.save(account);

        return mapToDTO(saved);
    }

    @Override
    public AccountResponseDTO transferMoney(Long sourceId, Long targetId, BigDecimal amount) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("Transfer amount must be greater than zero");
        }

        Account source = accountRepository.findById(sourceId)
                .orElseThrow(() -> new RuntimeException("Source account not found: " + sourceId));
        Account target = accountRepository.findById(targetId)
                .orElseThrow(() -> new RuntimeException("Target account not found: " + targetId));

        if (source.getBalance().compareTo(amount) < 0) {
            throw new RuntimeException("Insufficient balance in source account");
        }

        source.setBalance(source.getBalance().subtract(amount));
        target.setBalance(target.getBalance().add(amount));

        accountRepository.save(source);
        accountRepository.save(target);

        return mapToDTO(source);
    }

    // ✅ mapToDTO helper
    private AccountResponseDTO mapToDTO(Account acc) {
        if (acc == null) return null;

        CustomerResponseDTO customerDTO = null;
        if (acc.getCustomer() != null) {
            Customer c = acc.getCustomer();
            customerDTO = new CustomerResponseDTO(
                    c.getCustomerId(),
                    c.getName(),
                    c.getEmail(),
                    c.getPhone(),
                    c.getAddress()
            );
        }

        BankResponseDTO bankDTO = null;
        if (acc.getBank() != null) {
            Bank b = acc.getBank();
            bankDTO = new BankResponseDTO(
                    b.getId(),
                    b.getName(),
                    b.getIfscCode(),
                    b.getAddress()
            );
        }

        return new AccountResponseDTO(
                acc.getId(),
                acc.getAccountNumber(),
                acc.getAccountType(),
                acc.getBalance(),
                acc.getStatus(),
                acc.getCreatedAt(),
                customerDTO,
                bankDTO
        );
    }
}
