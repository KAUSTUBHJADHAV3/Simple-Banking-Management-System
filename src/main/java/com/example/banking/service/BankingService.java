package com.example.banking.service;

import com.example.banking.model.*;
import com.example.banking.repository.*;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Service
public class BankingService {
    private final BankAccountRepository accounts;
    private final BankTransactionRepository transactions;
    private final PasswordEncoder encoder;
    private final StringRedisTemplate redis;
    private final KafkaTemplate<String, String> kafka;

    public BankingService(BankAccountRepository accounts, BankTransactionRepository transactions,
            PasswordEncoder encoder, StringRedisTemplate redis, KafkaTemplate<String, String> kafka) {
        this.accounts = accounts; this.transactions = transactions; this.encoder = encoder;
        this.redis = redis; this.kafka = kafka;
    }

    public BankAccount register(String name, String email, String rawPassword) {
        if (accounts.existsByEmail(email)) throw new IllegalArgumentException("Email is already registered.");
        BankAccount account = new BankAccount();
        account.setFullName(name);
        account.setEmail(email);
        account.setPassword(encoder.encode(rawPassword));
        account.setAccountNumber("SB" + UUID.randomUUID().toString().replace("-", "").substring(0, 10).toUpperCase());
        account.setBalance(BigDecimal.ZERO);
        return accounts.save(account);
    }

    public BankAccount login(String email, String password) {
        BankAccount account = accounts.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Invalid email or password."));
        if (!encoder.matches(password, account.getPassword()))
            throw new IllegalArgumentException("Invalid email or password.");
        return account;
    }

    public BankAccount getAccount(Long id) {
        return accounts.findById(id).orElseThrow(() -> new IllegalArgumentException("Account not found."));
    }

    public BigDecimal getBalance(Long id) {
        String key = "bank:balance:" + id;
        String cached = redis.opsForValue().get(key);
        if (cached != null) return new BigDecimal(cached);
        BigDecimal balance = getAccount(id).getBalance();
        redis.opsForValue().set(key, balance.toPlainString(), 10, TimeUnit.MINUTES);
        return balance;
    }

    @Transactional
    public void deposit(Long id, BigDecimal amount) {
        validateAmount(amount);
        BankAccount account = getAccount(id);
        account.setBalance(account.getBalance().add(amount));
        accounts.save(account);
        saveTransaction("DEPOSIT", "Money deposited", amount, id);
        publishEvent("DEPOSIT", id, amount);
    }

    @Transactional
    public void withdraw(Long id, BigDecimal amount) {
        validateAmount(amount);
        BankAccount account = getAccount(id);
        if (account.getBalance().compareTo(amount) < 0) throw new IllegalArgumentException("Insufficient balance.");
        account.setBalance(account.getBalance().subtract(amount));
        accounts.save(account);
        saveTransaction("WITHDRAW", "Money withdrawn", amount, id);
        publishEvent("WITHDRAW", id, amount);
    }

    @Transactional
    public void transfer(Long fromId, String toAccountNumber, BigDecimal amount) {
        validateAmount(amount);
        BankAccount from = getAccount(fromId);
        BankAccount to = accounts.findByAccountNumber(toAccountNumber)
                .orElseThrow(() -> new IllegalArgumentException("Receiver account not found."));
        if (from.getId().equals(to.getId())) throw new IllegalArgumentException("Cannot transfer to the same account.");
        if (from.getBalance().compareTo(amount) < 0) throw new IllegalArgumentException("Insufficient balance.");
        from.setBalance(from.getBalance().subtract(amount));
        to.setBalance(to.getBalance().add(amount));
        accounts.save(from); accounts.save(to);
        saveTransaction("TRANSFER", "Sent to " + toAccountNumber, amount, fromId);
        saveTransaction("RECEIVED", "Received from " + from.getAccountNumber(), amount, to.getId());
        publishEvent("TRANSFER", fromId, amount);
    }

    private void validateAmount(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0)
            throw new IllegalArgumentException("Amount must be greater than zero.");
    }

    private void saveTransaction(String type, String description, BigDecimal amount, Long accountId) {
        transactions.save(new BankTransaction(type, description, amount, accountId));
        redis.delete("bank:balance:" + accountId);
    }

    private void publishEvent(String type, Long accountId, BigDecimal amount) {
        try {
            kafka.send("bank-transactions", accountId.toString(),
                    type + "|account=" + accountId + "|amount=" + amount.toPlainString());
        } catch (Exception ignored) {
            // Keep the banking demo usable if Kafka is temporarily unavailable.
        }
    }
}
