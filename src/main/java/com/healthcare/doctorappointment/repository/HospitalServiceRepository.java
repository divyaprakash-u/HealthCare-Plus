package com.healthcare.doctorappointment.repository;

import com.healthcare.doctorappointment.entity.HospitalServiceEntity;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface HospitalServiceRepository
        extends JpaRepository<HospitalServiceEntity, Long> {

    List<HospitalServiceEntity> findByHospitalIdAndActiveTrue(Long hospitalId);

    // GET ALL SERVICES OF A HOSPITAL (FOR ADMIN)
    List<HospitalServiceEntity> findByHospitalId(Long hospitalId);

    List<HospitalServiceEntity>
    findByHospitalIdAndServiceNameContainingIgnoreCaseAndActiveTrue(
            Long hospitalId, String serviceName);
}