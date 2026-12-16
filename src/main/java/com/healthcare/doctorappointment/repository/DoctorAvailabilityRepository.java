
package com.healthcare.doctorappointment.repository;

import com.healthcare.doctorappointment.entity.DoctorAvailability;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface DoctorAvailabilityRepository
        extends JpaRepository<DoctorAvailability, Long> {

    // Find all availability slots of a doctor
    List<DoctorAvailability> findByDoctorId(Long doctorId);

    // Find available slots for a doctor on a particular date
    List<DoctorAvailability> findByDoctorIdAndAvailableDateAndAvailableTrue(
            Long doctorId,
            LocalDate availableDate
    );
}
