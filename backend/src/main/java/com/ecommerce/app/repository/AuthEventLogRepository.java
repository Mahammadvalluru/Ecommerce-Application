package com.ecommerce.app.repository;

import com.ecommerce.app.model.AuthEventLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AuthEventLogRepository extends JpaRepository<AuthEventLog, Long> {
}
