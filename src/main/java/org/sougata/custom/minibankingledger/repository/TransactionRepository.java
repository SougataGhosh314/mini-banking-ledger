package org.sougata.custom.minibankingledger.repository;

import org.sougata.custom.minibankingledger.model.Transaction;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface TransactionRepository extends MongoRepository<Transaction, String> {
    List<Transaction> findByFromAccountIdOrToAccountId(String from, String to);
}