
package com.healthcare.doctorappointment.repository;

import com.healthcare.doctorappointment.entity.Doctor;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface DoctorRepository extends JpaRepository<Doctor, Long> {

    Optional<Doctor> findByEmail(String email);

    

    boolean existsByEmail(String email);

    // FIND DOCTORS BY HOSPITAL
    java.util.List<Doctor> findByHospitalId(Long hospitalId);
}
