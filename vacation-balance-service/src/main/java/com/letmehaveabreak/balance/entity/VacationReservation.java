package com.letmehaveabreak.balance.entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "vacation_reservations")
public class VacationReservation {

    @Id
    public Long requestId;

    @Column(nullable = false)
    public Long employeeId;

    public int days;

    public LocalDate startDate;

    public LocalDate endDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    public ReservationStatus status;

    public String reason;

    public LocalDateTime createdAt = LocalDateTime.now();

    public LocalDateTime updatedAt = LocalDateTime.now();

    @Version
    public Long version;

    public VacationReservation() {}

    @PreUpdate
    public void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
