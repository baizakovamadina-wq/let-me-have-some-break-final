package com.letmehaveabreak.request.entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "vacation_applications")
public class VacationApplication {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Column(nullable = false)
    public Long employeeId;

    public String employeeName;

    public String department;

    @Column(nullable = false)
    public LocalDate startDate;

    public LocalDate endDate;

    @Column(nullable = false)
    public int days;

    public String reason;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    public VacationStatus status = VacationStatus.PENDING;

    public boolean balanceChecked = false;

    public boolean balanceReserved = false;

    public boolean balanceFinalized = false;

    public Long managerId;

    public Long currentApproverId;

    public Long finalApproverId;

    public String rejectionReason;

    public LocalDateTime createdAt = LocalDateTime.now();

    public LocalDateTime updatedAt = LocalDateTime.now();

    @Version
    public Long version;

    public VacationApplication() {}

    @PreUpdate
    public void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
