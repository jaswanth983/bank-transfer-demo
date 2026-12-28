package com.demo.bank;

import java.math.BigDecimal;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class TransferService {
    private final AccountRepository accounts;
    private final TxnRepository txns;

    public TransferService(AccountRepository accounts, TxnRepository txns) {
        this.accounts = accounts;
        this.txns = txns;
    }

    @Transactional
    public Txn transfer(Long fromId, Long toId, BigDecimal amount) {
        if (fromId.equals(toId)) throw bad("Choose two different accounts");
        // Lock in id order so two opposite transfers cannot deadlock
        Account first = lock(Math.min(fromId, toId));
        Account second = lock(Math.max(fromId, toId));
        Account from = first.getId().equals(fromId) ? first : second;
        Account to = from == first ? second : first;
        if (from.getBalance().compareTo(amount) < 0) throw bad("Insufficient balance");
        from.debit(amount);
        to.credit(amount);
        return txns.save(new Txn(fromId, toId, amount));
    }

    private Account lock(Long id) {
        return accounts.lockById(id).orElseThrow(
            () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Account not found"));
    }

    private ResponseStatusException bad(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }
}
