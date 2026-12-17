package com.letmehaveabreak.balance.repository;

import com.letmehaveabreak.balance.entity.VacationBalance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.persistence.LockModeType;
import java.util.Optional;

public interface VacationBalanceRepository
        extends JpaRepository<VacationBalance, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT b FROM VacationBalance b WHERE b.employeeId = :id")
    Optional<VacationBalance> findForUpdate(
            @Param("id") Long employeeId);
}
