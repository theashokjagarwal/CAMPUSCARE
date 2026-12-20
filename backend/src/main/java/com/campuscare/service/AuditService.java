package com.campuscare.service;

import com.campuscare.entity.AuditLog;
import com.campuscare.entity.User;
import com.campuscare.repository.AuditLogRepository;
import org.springframework.stereotype.Service;

@Service
public class AuditService {

    private final AuditLogRepository auditLogRepository;

    public AuditService(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    public void log(User actor, String action, String entityType, Long entityId, String details) {
        AuditLog log = new AuditLog();
        log.setActor(actor);
        log.setAction(action);
        log.setEntityType(entityType);
        log.setEntityId(entityId);
        log.setIpAddress("api");
        log.setDetails(details != null && details.length() > 990 ? details.substring(0, 990) : details);
        auditLogRepository.save(log);
    }
}
