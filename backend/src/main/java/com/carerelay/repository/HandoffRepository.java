package com.carerelay.repository;

import com.carerelay.core.Shift;
import com.carerelay.model.AppUser;
import com.carerelay.model.Handoff;
import com.carerelay.model.HandoffStatus;
import com.carerelay.model.Patient;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface HandoffRepository extends JpaRepository<Handoff, Long> {

    Optional<Handoff> findByPatientAndShiftAndShiftDateAndFromNurse(Patient patient, Shift shift, LocalDate shiftDate, AppUser fromNurse);

    List<Handoff> findByToNurseAndStatusInOrderByPatientBedNo(AppUser toNurse, List<HandoffStatus> statuses);

    List<Handoff> findByToNurseAndSubmittedAtAfterOrderByPatientBedNo(AppUser toNurse, LocalDateTime after);

    List<Handoff> findBySubmittedAtAfterOrderBySubmittedAtDesc(LocalDateTime after);

    List<Handoff> findByStatus(HandoffStatus status);

    List<Handoff> findByPatientAndStatusOrderBySubmittedAtDesc(Patient patient, HandoffStatus status);
}
