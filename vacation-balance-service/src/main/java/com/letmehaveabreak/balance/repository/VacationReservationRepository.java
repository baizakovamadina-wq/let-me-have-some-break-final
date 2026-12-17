package com.letmehaveabreak.balance.repository;

import com.letmehaveabreak.balance.entity.VacationReservation;
import com.letmehaveabreak.balance.entity.ReservationStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface VacationReservationRepository
        extends JpaRepository<VacationReservation, Long> {

    List<VacationReservation> findByEmployeeId(Long employeeId);

    List<VacationReservation> findByStatus(ReservationStatus status);
}
