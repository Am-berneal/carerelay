package com.carerelay.repository;

import com.carerelay.model.Alert;
import com.carerelay.model.Severity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface AlertRepository extends JpaRepository<Alert, Long> {
    List<Alert> findAllByOrderByRaisedAtDesc();
    List<Alert> findByResolvedAtIsNullOrderByRaisedAtDesc();
    List<Alert> findByResolvedAtIsNotNullOrderByRaisedAtDesc();
    boolean existsByRefKey(String refKey);
    long countByResolvedAtIsNull();
    long countBySeverityAndRaisedAtAfter(Severity severity, LocalDateTime after);
}
