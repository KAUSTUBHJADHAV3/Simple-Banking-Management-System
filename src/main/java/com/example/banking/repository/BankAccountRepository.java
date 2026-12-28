package com.example.banking.repository;

import com.example.banking.model.BankAccount;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface BankAccountRepository extends JpaRepository<BankAccount, Long> {
    Optional<BankAccount> findByEmail(String email);
    Optional<BankAccount> findByAccountNumber(String accountNumber);
    boolean existsByEmail(String email);
}
