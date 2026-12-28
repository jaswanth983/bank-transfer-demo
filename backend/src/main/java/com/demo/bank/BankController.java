package com.demo.bank;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api")
public class BankController {
    record TransferRequest(
        @NotNull Long fromId,
        @NotNull Long toId,
        @NotNull @DecimalMin("0.01") @Digits(integer = 13, fraction = 2) BigDecimal amount) {}

    private final AccountRepository accounts;
    private final TxnRepository txns;
    private final TransferService service;

    BankController(AccountRepository accounts, TxnRepository txns, TransferService service) {
        this.accounts = accounts;
        this.txns = txns;
        this.service = service;
    }

    @GetMapping("/accounts")
    List<Account> accounts() { return accounts.findAll(); }

    @GetMapping("/accounts/{id}/transactions")
    List<Txn> history(@PathVariable Long id) {
        return txns.findByFromIdOrToIdOrderByIdDesc(id, id);
    }

    @PostMapping("/transfers")
    Txn transfer(@Valid @RequestBody TransferRequest r) {
        return service.transfer(r.fromId(), r.toId(), r.amount());
    }

    @ExceptionHandler(ResponseStatusException.class)
    ResponseEntity<Map<String, String>> failed(ResponseStatusException e) {
        return ResponseEntity.status(e.getStatusCode()).body(Map.of("message", e.getReason()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<Map<String, String>> invalid() {
        return ResponseEntity.badRequest()
            .body(Map.of("message", "Enter both accounts and an amount above 0, up to 2 decimals"));
    }
}
