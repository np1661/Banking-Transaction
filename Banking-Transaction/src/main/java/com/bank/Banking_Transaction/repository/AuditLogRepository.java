package com.bank.Banking_Transaction.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.bank.Banking_Transaction.entity.AuditLog;

public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {
}
