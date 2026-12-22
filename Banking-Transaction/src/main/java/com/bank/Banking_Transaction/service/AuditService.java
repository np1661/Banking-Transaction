package com.bank.Banking_Transaction.service;

import java.time.LocalDateTime;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.bank.Banking_Transaction.entity.AuditLog;
import com.bank.Banking_Transaction.repository.AuditLogRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuditService {

    private final AuditLogRepository auditLogRepository;

    public void log(String action, String details) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();

        AuditLog audit = AuditLog.builder()
                .action(action)
                .username(username)
                .details(details)
                .timestamp(LocalDateTime.now())
                .build();

        auditLogRepository.save(audit);
    }
}
