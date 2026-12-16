
package com.healthcare.doctorappointment.repository;

import com.healthcare.doctorappointment.entity.Hospital;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface HospitalRepository extends JpaRepository<Hospital, Long> {

    // GET ALL ACTIVE HOSPITALS
    List<Hospital> findByActiveTrue();

    // GET ALL HOSPITALS (ACTIVE AND INACTIVE) FOR ADMIN
    List<Hospital> findAll();

    // GET ACTIVE HOSPITALS BY CITY
    List<Hospital> findByActiveTrueAndCityIgnoreCase(String city);

    // GET ACTIVE HOSPITALS BY STATE
    List<Hospital> findByActiveTrueAndStateIgnoreCase(String state);
}
