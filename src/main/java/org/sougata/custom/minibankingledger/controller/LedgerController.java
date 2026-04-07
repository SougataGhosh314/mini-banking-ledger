package org.sougata.custom.minibankingledger.controller;

import lombok.RequiredArgsConstructor;
import org.sougata.custom.minibankingledger.model.Account;
import org.sougata.custom.minibankingledger.service.AccountService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/accounts")
@RequiredArgsConstructor
public class LedgerController {
    private final AccountService service;

    @PostMapping
    public Account create(@RequestBody Account acc) {
        return service.create(acc);
    }

    @GetMapping("/{id}")
    public Account get(@PathVariable String id) {
        return service.get(id);
    }

    @PostMapping("/{id}/deposit")
    public Account deposit(@PathVariable String id, @RequestParam double amount) {
        return service.deposit(id, amount);
    }

    @PostMapping("/{id}/withdraw")
    public Account withdraw(@PathVariable String id, @RequestParam double amount) {
        return service.withdraw(id, amount);
    }

    @PostMapping("/transfer")
    public void transfer(@RequestParam String from,
                         @RequestParam String to,
                         @RequestParam double amount) {
        service.transfer(from, to, amount);
    }

}
