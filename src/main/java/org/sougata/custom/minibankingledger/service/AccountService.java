package org.sougata.custom.minibankingledger.service;

import lombok.RequiredArgsConstructor;
import org.sougata.custom.minibankingledger.model.Account;
import org.sougata.custom.minibankingledger.model.Transaction;
import org.sougata.custom.minibankingledger.repository.AccountRepository;
import org.sougata.custom.minibankingledger.repository.TransactionRepository;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class AccountService {
    private final AccountRepository accountRepo;
    private final TransactionRepository txnRepo;
    private final MongoTemplate mongoTemplate;

    // ✅ CREATE account
    public Account create(Account acc) {
        if (acc.getBalance() < 0) {
            throw new RuntimeException("Initial balance cannot be negative");
        }
        return accountRepo.save(acc);
    }

    // ✅ DEPOSIT
    public Account deposit(String accountId, double amount) {
        if (amount <= 0) throw new RuntimeException("Amount must be positive");

        Account acc = accountRepo.findById(accountId)
                .orElseThrow(() -> new RuntimeException("Account not found"));

        acc.setBalance(acc.getBalance() + amount);
        accountRepo.save(acc);

        saveTxn(null, accountId, amount, "DEPOSIT");
        return acc;
    }

    // ✅ WITHDRAW
    public Account withdraw(String accountId, double amount) {
        if (amount <= 0) throw new RuntimeException("Amount must be positive");

        Account acc = accountRepo.findById(accountId)
                .orElseThrow(() -> new RuntimeException("Account not found"));

        if (acc.getBalance() < amount) {
            throw new RuntimeException("Insufficient funds");
        }

        acc.setBalance(acc.getBalance() - amount);
        accountRepo.save(acc);

        saveTxn(accountId, null, amount, "WITHDRAW");
        return acc;
    }

    // ✅ TRANSFER
    public void transfer(String fromId, String toId, double amount) {
        if (amount <= 0) throw new RuntimeException("Amount must be positive");
        if (fromId.equals(toId)) throw new RuntimeException("Cannot transfer to same account");

        Account from = accountRepo.findById(fromId)
                .orElseThrow(() -> new RuntimeException("From account not found"));

        Account to = accountRepo.findById(toId)
                .orElseThrow(() -> new RuntimeException("To account not found"));

        if (from.getBalance() < amount) {
            throw new RuntimeException("Insufficient funds");
        }

        from.setBalance(from.getBalance() - amount);
        to.setBalance(to.getBalance() + amount);

        accountRepo.save(from);
        accountRepo.save(to);

        saveTxn(fromId, toId, amount, "TRANSFER");
    }

    // ✅ TRANSACTION HELPER (this was missing)
    private void saveTxn(String from, String to, double amount, String type) {
        Transaction txn = new Transaction();
        txn.setFromAccountId(from);
        txn.setToAccountId(to);
        txn.setAmount(amount);
        txn.setType(type);
        txn.setTimestamp(LocalDateTime.now());

        txnRepo.save(txn);
    }

    public Account get(String id) {
        return accountRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Account not found"));
    }
}