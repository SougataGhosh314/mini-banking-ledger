package org.sougata.custom.minibankingledger.service;

import lombok.RequiredArgsConstructor;
import org.sougata.custom.minibankingledger.exception.InsufficientFundsException;
import org.sougata.custom.minibankingledger.model.Account;
import org.sougata.custom.minibankingledger.model.Transaction;
import org.sougata.custom.minibankingledger.repository.AccountRepository;
import org.sougata.custom.minibankingledger.repository.TransactionRepository;
import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
        if (amount <= 0) throw new RuntimeException("Invalid amount");

        Query query = new Query(Criteria.where("_id").is(accountId));
        Update update = new Update().inc("balance", amount);

        Account updated = mongoTemplate.findAndModify(
                query,
                update,
                FindAndModifyOptions.options().returnNew(true),
                Account.class
        );

        if (updated == null) {
            throw new RuntimeException("Account not found");
        }

        saveTxn(null, accountId, amount, "DEPOSIT");
        return updated;
    }

    // ✅ WITHDRAW
    public Account withdraw(String accountId, double amount) {
        if (amount <= 0) throw new RuntimeException("Invalid amount");

        Query query = new Query(
                Criteria.where("_id").is(accountId)
                        .and("balance").gte(amount) // 🔥 critical
        );

        Update update = new Update().inc("balance", -amount);

        Account updated = mongoTemplate.findAndModify(
                query,
                update,
                FindAndModifyOptions.options().returnNew(true),
                Account.class
        );

        if (updated == null) {
            throw new InsufficientFundsException();
        }

        saveTxn(accountId, null, amount, "WITHDRAW");
        return updated;
    }

    // ✅ TRANSFER
    @Transactional
    public void transfer(String fromId, String toId, double amount) {
        if (amount <= 0) throw new RuntimeException("Invalid amount");
        if (fromId.equals(toId)) throw new RuntimeException("Same account");

        // 🔻 withdraw atomically
        Query withdrawQuery = new Query(
                Criteria.where("_id").is(fromId)
                        .and("balance").gte(amount)
        );

        Update withdrawUpdate = new Update().inc("balance", -amount);

        Account from = mongoTemplate.findAndModify(
                withdrawQuery,
                withdrawUpdate,
                FindAndModifyOptions.options().returnNew(true),
                Account.class
        );

        if (from == null) {
            throw new InsufficientFundsException();
        }

        // 🔺 deposit
        Query depositQuery = new Query(Criteria.where("_id").is(toId));
        Update depositUpdate = new Update().inc("balance", amount);

        Account to = mongoTemplate.findAndModify(
                depositQuery,
                depositUpdate,
                FindAndModifyOptions.options().returnNew(true),
                Account.class
        );

        if (to == null) {
            throw new RuntimeException("Target account not found");
        }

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