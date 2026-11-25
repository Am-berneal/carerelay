package com.carerelay.repository;

import com.carerelay.model.AppUser;
import com.carerelay.model.Patient;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PatientRepository extends JpaRepository<Patient, Long> {
    List<Patient> findByActiveTrueOrderByBedNo();
    List<Patient> findByActiveTrueAndAssignedNurseOrderByBedNo(AppUser nurse);
}
