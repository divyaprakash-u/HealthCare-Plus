
package com.healthcare.doctorappointment.repository;

import com.healthcare.doctorappointment.entity.EmergencyMedicalSummary;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface EmergencyMedicalSummaryRepository
        extends JpaRepository<EmergencyMedicalSummary, Long> {

    Optional<EmergencyMedicalSummary> findByPatientId(Long patientId);
}
