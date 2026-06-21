package com.nefora.backend.service;

import com.nefora.backend.entity.AppAuditLog;
import com.nefora.backend.entity.AuditEventType;
import com.nefora.backend.entity.User;
import com.nefora.backend.repository.AppAuditLogRepository;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuditLogService {

    private static final Logger logger = LogManager.getLogger(AuditLogService.class);

    private final AppAuditLogRepository auditLogRepository;

    public AuditLogService(AppAuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    @Transactional
    public void logEvent(User user, AuditEventType eventType, String ipAddress, String metadataJson) {
        try {
            AppAuditLog log = new AppAuditLog();
            log.setUser(user);
            log.setEventType(eventType);
            log.setIpAddress(ipAddress);
            log.setMetadata(metadataJson);
            auditLogRepository.save(log);
            logger.info("Audit log written - Event: {}, User: {}", eventType, user != null ? user.getUsername() : "ANONYMOUS");
        } catch (Exception e) {
            logger.error("Failed to write audit log event: {}", eventType, e);
        }
    }
}
