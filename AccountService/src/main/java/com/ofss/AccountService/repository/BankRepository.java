package com.ofss.AccountService.repository;

import com.ofss.AccountService.models.Bank;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface BankRepository extends JpaRepository<Bank, Long> {

    Optional<Bank> findByIfscCode(String ifscCode);

}
