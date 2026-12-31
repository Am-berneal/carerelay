package com.carerelay.repository;

import com.carerelay.model.Dose;
import com.carerelay.model.DoseStatus;
import com.carerelay.model.Patient;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface DoseRepository extends JpaRepository<Dose, Long> {

    List<Dose> findByScheduledAtBetweenOrderByScheduledAt(LocalDateTime from, LocalDateTime to);

    List<Dose> findByPatientAndScheduledAtBetweenOrderByScheduledAt(Patient patient, LocalDateTime from, LocalDateTime to);

    List<Dose> findByStatusAndScheduledAtBefore(DoseStatus status, LocalDateTime time);

    List<Dose> findByStatusInAndScheduledAtBetween(List<DoseStatus> statuses, LocalDateTime from, LocalDateTime to);

    /** Locks the dose row so two nurses cannot mark the same dose at the same time. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select d from Dose d where d.id = :id")
    Optional<Dose> lockById(@Param("id") Long id);
}
