
package com.healthcare.doctorappointment.repository;

import com.healthcare.doctorappointment.entity.Donation;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DonationRepository extends JpaRepository<Donation, Long> {

    // GET ALL DONATIONS CREATED BY A PATIENT
    List<Donation> findByPatientIdOrderByCreatedAtDesc(Long patientId);

    // GET DONATIONS BY STATUS
    List<Donation> findByStatus(String status);
}
