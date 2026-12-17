package com.letmehaveabreak.request.repository;

import com.letmehaveabreak.request.entity.ApprovalHistory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ApprovalHistoryRepository
        extends JpaRepository<ApprovalHistory, Long> {

    List<ApprovalHistory>
        findByRequestIdOrderByCreatedAtAsc(Long requestId);
}
