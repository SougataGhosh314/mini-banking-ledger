package org.sougata.custom.minibankingledger.repository;

import org.sougata.custom.minibankingledger.model.Account;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface AccountRepository extends MongoRepository<Account, String> {}

