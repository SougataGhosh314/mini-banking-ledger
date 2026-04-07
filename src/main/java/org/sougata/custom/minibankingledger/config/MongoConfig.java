package org.sougata.custom.minibankingledger.config;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class MongoConfig {

    @Bean
    public MongoClient mongoClient() {
        System.out.println("USING MANUAL MONGO URI");
        return MongoClients.create(
            "mongodb+srv://ledger-app:qwerty1234@cluster0.cihdlwk.mongodb.net/bankdb?retryWrites=true&w=majority"
        );
    }
}