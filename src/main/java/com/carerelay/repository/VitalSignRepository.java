package com.carerelay.repository;

import com.carerelay.model.Patient;
import com.carerelay.model.VitalSign;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface VitalSignRepository extends JpaRepository<VitalSign, Long> {
    List<VitalSign> findByPatientOrderByRecordedAtDesc(Patient patient);
    List<VitalSign> findByPatientOrderByRecordedAtAsc(Patient patient);
    Optional<VitalSign> findFirstByPatientOrderByRecordedAtDesc(Patient patient);
}
