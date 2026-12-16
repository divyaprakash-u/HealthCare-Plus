
package com.healthcare.doctorappointment.repository;

import com.healthcare.doctorappointment.entity.MedicineReminder;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MedicineReminderRepository
        extends JpaRepository<MedicineReminder, Long> {

    // Get all reminders belonging to a patient
    List<MedicineReminder> findByPatientIdOrderByReminderDateAscReminderTimeAsc(
            Long patientId
    );

    // Find one reminder belonging to a particular patient
    Optional<MedicineReminder> findByIdAndPatientId(
            Long id,
            Long patientId
    );
}
