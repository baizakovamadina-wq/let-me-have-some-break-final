package com.letmehaveabreak.request.repository;

import com.letmehaveabreak.request.entity.VacationApplication;
import com.letmehaveabreak.request.entity.VacationStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface VacationApplicationRepository
        extends JpaRepository<VacationApplication, Long> {

    List<VacationApplication> findByEmployeeId(Long employeeId);

    List<VacationApplication> findByStatus(VacationStatus status);

    List<VacationApplication> findByCurrentApproverId(Long approverId);

    List<VacationApplication> findAllByOrderByCreatedAtDesc();
}
