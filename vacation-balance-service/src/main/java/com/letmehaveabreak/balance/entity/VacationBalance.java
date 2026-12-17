package com.letmehaveabreak.balance.entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "vacation_balances")
public class VacationBalance {

    @Id
    public Long employeeId;

    @Column(nullable = false)
    public String fullName;

    public String department;

    @Column(nullable = false)
    public LocalDate hireDate;

    public int accruedDays = 0;

    public int usedDays = 0;

    public int reservedDays = 0;

    public LocalDateTime updatedAt = LocalDateTime.now();

    @Version
    public Long version;

    public VacationBalance() {}

    public int getAvailableDays() {
        return accruedDays - usedDays - reservedDays;
    }

    @PreUpdate
    public void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
