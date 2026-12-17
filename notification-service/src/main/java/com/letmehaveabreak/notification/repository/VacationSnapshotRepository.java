package com.letmehaveabreak.notification.repository;

import com.letmehaveabreak.notification.entity.VacationSnapshot;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VacationSnapshotRepository
        extends JpaRepository<VacationSnapshot, Long> {
}
