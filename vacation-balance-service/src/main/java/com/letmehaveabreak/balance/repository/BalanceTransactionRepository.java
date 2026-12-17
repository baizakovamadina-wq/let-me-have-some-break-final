package com.letmehaveabreak.balance.repository;

import com.letmehaveabreak.balance.entity.BalanceTransaction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BalanceTransactionRepository
        extends JpaRepository<BalanceTransaction, Long> {

    List<BalanceTransaction>
        findByEmployeeIdOrderByCreatedAtDesc(Long employeeId);
}
