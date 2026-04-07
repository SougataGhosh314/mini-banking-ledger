package org.sougata.custom.minibankingledger.model;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;


@Data
@Document(collection = "transactions")
@CompoundIndex(name = "account_txn_idx",
        def = "{'fromAccountId':1, 'toAccountId':1}")
public class Transaction {
    @Id
    private String id;

    private String fromAccountId;
    private String toAccountId;
    private double amount;
    private String type; // DEPOSIT, WITHDRAW, TRANSFER
    private LocalDateTime timestamp;
}