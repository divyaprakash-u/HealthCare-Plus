package com.healthcare.doctorappointment.repository;

import com.healthcare.doctorappointment.entity.AppointmentSelectedService;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AppointmentSelectedServiceRepository
        extends JpaRepository<AppointmentSelectedService, Long> {

    List<AppointmentSelectedService> findByAppointmentId(Long appointmentId);

    void deleteByAppointmentId(Long appointmentId);
}