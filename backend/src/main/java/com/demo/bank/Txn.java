package com.demo.bank;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
public class Txn {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long fromId;
    private Long toId;
    @Column(precision = 15, scale = 2)
    private BigDecimal amount;
    private Instant createdAt = Instant.now();

    protected Txn() {}
    public Txn(Long fromId, Long toId, BigDecimal amount) {
        this.fromId = fromId;
        this.toId = toId;
        this.amount = amount;
    }
    public Long getId() { return id; }
    public Long getFromId() { return fromId; }
    public Long getToId() { return toId; }
    public BigDecimal getAmount() { return amount; }
    public Instant getCreatedAt() { return createdAt; }
}
