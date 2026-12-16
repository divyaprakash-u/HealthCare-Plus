
package com.healthcare.doctorappointment.repository;

import com.healthcare.doctorappointment.entity.Appointment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AppointmentRepository extends JpaRepository<Appointment, Long> {

    // Get appointments belonging to a patient
    List<Appointment> findByPatientIdOrderByAppointmentDateDesc(Long patientId);

    // Get appointments belonging to a doctor
    List<Appointment> findByDoctorIdOrderByAppointmentDateDesc(Long doctorId);

    // Count appointments by status
    long countByStatus(String status);
    // CHECK WHETHER DOCTOR'S TIME SLOT IS ALREADY BOOKED
    boolean existsByDoctorIdAndAppointmentDateAndAppointmentTimeAndStatusIn(
        Long doctorId,
        java.time.LocalDate appointmentDate,
        java.time.LocalTime appointmentTime,
        List<String> statuses
    );
    // CHECK DOUBLE BOOKING WHILE EXCLUDING CURRENT APPOINTMENT
    boolean existsByDoctorIdAndAppointmentDateAndAppointmentTimeAndStatusInAndIdNot(
        Long doctorId,
        java.time.LocalDate appointmentDate,
        java.time.LocalTime appointmentTime,
        List<String> statuses,
        Long appointmentId
    );
}
