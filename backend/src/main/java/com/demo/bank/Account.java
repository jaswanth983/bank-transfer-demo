package com.demo.bank;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
public class Account {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String holder;
    @Column(precision = 15, scale = 2)
    private BigDecimal balance;

    protected Account() {}
    public Account(String holder, BigDecimal balance) {
        this.holder = holder;
        this.balance = balance;
    }
    public Long getId() { return id; }
    public String getHolder() { return holder; }
    public BigDecimal getBalance() { return balance; }
    void debit(BigDecimal amount) { balance = balance.subtract(amount); }
    void credit(BigDecimal amount) { balance = balance.add(amount); }
}
