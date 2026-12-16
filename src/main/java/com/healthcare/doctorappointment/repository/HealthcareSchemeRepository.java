
package com.healthcare.doctorappointment.repository;

import com.healthcare.doctorappointment.entity.HealthcareScheme;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface HealthcareSchemeRepository
        extends JpaRepository<HealthcareScheme, Long> {

    // GET ALL ACTIVE SCHEMES
    List<HealthcareScheme> findByActiveTrue();

    // GET ACTIVE SCHEMES FOR A PARTICULAR STATE
    List<HealthcareScheme> findByActiveTrueAndStateIn(
            List<String> states
    );
}
