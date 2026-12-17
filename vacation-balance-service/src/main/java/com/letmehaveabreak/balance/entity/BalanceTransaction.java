package com.letmehaveabreak.balance.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "balance_transactions")
public class BalanceTransaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Column(nullable = false)
    public Long employeeId;

    public Long requestId;

    public String action;

    public int days;

    public int availableBefore;

    public int availableAfter;

    public String description;

    public LocalDateTime createdAt = LocalDateTime.now();

    public BalanceTransaction() {}
}
