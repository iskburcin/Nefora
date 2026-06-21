package com.nefora.backend.repository;

import com.nefora.backend.entity.AppAuditLog;
import com.nefora.backend.entity.AuditEventType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;

@Repository
public interface AppAuditLogRepository extends JpaRepository<AppAuditLog, Long> {

    long countByEventType(AuditEventType eventType);

    long countByEventTypeAndCreatedAtAfter(AuditEventType eventType, LocalDateTime since);

    Page<AppAuditLog> findAllByOrderByCreatedAtDesc(Pageable pageable);
}
