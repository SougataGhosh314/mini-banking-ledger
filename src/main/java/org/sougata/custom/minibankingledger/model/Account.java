package org.sougata.custom.minibankingledger.model;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "accounts")
@Data
public class Account {
    @Id
    private String id;

    private String name;
    private double balance;
}