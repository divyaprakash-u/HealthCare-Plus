
package com.healthcare.doctorappointment.controller;

import com.healthcare.doctorappointment.dto.AppointmentResponse;
import com.healthcare.doctorappointment.dto.AppointmentRequest;
import com.healthcare.doctorappointment.dto.AppointmentRescheduleRequest;
import com.healthcare.doctorappointment.dto.AppointmentServiceSelectionRequest;

import com.healthcare.doctorappointment.entity.Appointment;
import com.healthcare.doctorappointment.entity.Patient;
import com.healthcare.doctorappointment.entity.Doctor;
import com.healthcare.doctorappointment.entity.Hospital;

import com.healthcare.doctorappointment.repository.PatientRepository;
import com.healthcare.doctorappointment.repository.DoctorRepository;

import com.healthcare.doctorappointment.service.AppointmentService;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/appointments")
public class AppointmentController {

    private final AppointmentService appointmentService;
    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;

    public AppointmentController(
            AppointmentService appointmentService,
            PatientRepository patientRepository,
            DoctorRepository doctorRepository) {

        this.appointmentService = appointmentService;
        this.patientRepository = patientRepository;
        this.doctorRepository = doctorRepository;
    }

    // BOOK APPOINTMENT
    @PostMapping("/book")
    public ResponseEntity<?> bookAppointment(
            @Valid @RequestBody AppointmentRequest request,
            Authentication authentication) {

        String email = authentication.getName()
                .replace("PATIENT:", "");

        Patient patient = patientRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("Patient not found."));

        Doctor doctor = doctorRepository
                .findById(request.getDoctorId())
                .orElseThrow(() ->
                        new RuntimeException("Doctor not found."));

        Appointment appointment = new Appointment();

        appointment.setPatient(patient);
        appointment.setDoctor(doctor);
        appointment.setAppointmentDate(request.getAppointmentDate());
        appointment.setAppointmentTime(request.getAppointmentTime());
        appointment.setReason(request.getReason());

        Appointment savedAppointment =
                appointmentService.bookAppointment(appointment);

        return ResponseEntity.ok(
        appointmentService.getAppointmentResponse(
                savedAppointment.getId()
                )
        );
    }

    // GET LOGGED-IN PATIENT APPOINTMENTS
    @GetMapping("/my-appointments")
    public ResponseEntity<?> getMyAppointments(
            Authentication authentication) {

        String email = authentication.getName()
                .replace("PATIENT:", "");

        Patient patient = patientRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("Patient not found."));

        List<AppointmentResponse> appointments =
                appointmentService.getPatientAppointments(patient.getId());

        return ResponseEntity.ok(appointments);
    }

    // GET LOGGED-IN DOCTOR APPOINTMENTS
    @GetMapping("/doctor/my-appointments")
    public ResponseEntity<?> getDoctorAppointments(
            Authentication authentication) {

        String email = authentication.getName()
                .replace("DOCTOR:", "");

        Doctor doctor = doctorRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("Doctor not found."));

        List<AppointmentResponse> appointments =
                appointmentService.getDoctorAppointments(doctor.getId());

        return ResponseEntity.ok(appointments);
    }

    // DOCTOR GETS AVAILABLE SERVICES AT THEIR HOSPITAL
    @GetMapping("/doctor/hospital-services")
    public ResponseEntity<?> getDoctorHospitalServices(
            Authentication authentication) {

        String email = authentication.getName()
                .replace("DOCTOR:", "");

        Doctor doctor = doctorRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("Doctor not found."));

        Hospital hospital = doctor.getHospital();

        if (hospital == null) {
            throw new RuntimeException(
                    "No hospital is assigned to this doctor.");
        }

        if (!hospital.isActive()) {
    throw new RuntimeException(
            "Your assigned hospital is currently inactive.");
}

        return ResponseEntity.ok(
                appointmentService.getAvailableHospitalServices(
                        hospital.getId())
        );
    }

    // DOCTOR SELECTS SERVICES FOR AN APPOINTMENT
    @PostMapping("/doctor/{appointmentId}/select-services")
    public ResponseEntity<?> selectAppointmentServices(
            @PathVariable Long appointmentId,
            @Valid @RequestBody AppointmentServiceSelectionRequest request,
            Authentication authentication) {

        String email = authentication.getName()
                .replace("DOCTOR:", "");

        Doctor doctor = doctorRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("Doctor not found."));

        if (!appointmentId.equals(request.getAppointmentId())) {
            throw new RuntimeException(
                    "Appointment ID does not match the request.");
        }

        AppointmentResponse response =
                appointmentService.selectHospitalServices(
                        appointmentId,
                        doctor.getId(),
                        request.getHospitalServiceIds());

        return ResponseEntity.ok(response);
    }

    // DOCTOR APPROVE OR REJECT APPOINTMENT
    @PutMapping("/doctor/{appointmentId}/status")
    public ResponseEntity<?> updateAppointmentStatus(
            @PathVariable Long appointmentId,
            @RequestParam String status,
            Authentication authentication) {

        String email = authentication.getName()
                .replace("DOCTOR:", "");

        Doctor doctor = doctorRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("Doctor not found."));

        AppointmentResponse response =
                appointmentService.updateAppointmentStatus(
                        appointmentId,
                        doctor.getId(),
                        status.toUpperCase()
                );

        return ResponseEntity.ok(response);
    }

    // PATIENT CANCEL APPOINTMENT
    @PutMapping("/patient/{appointmentId}/cancel")
    public ResponseEntity<?> cancelPatientAppointment(
            @PathVariable Long appointmentId,
            Authentication authentication) {

        String email = authentication.getName()
                .replace("PATIENT:", "");

        Patient patient = patientRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("Patient not found."));

        AppointmentResponse response =
                appointmentService.cancelPatientAppointment(
                        appointmentId, patient.getId());

        return ResponseEntity.ok(response);
    }

    // PATIENT RESCHEDULE APPOINTMENT
    @PutMapping("/patient/{appointmentId}/reschedule")
    public ResponseEntity<?> reschedulePatientAppointment(
            @PathVariable Long appointmentId,
            @Valid @RequestBody AppointmentRescheduleRequest request,
            Authentication authentication) {

        String email = authentication.getName()
                .replace("PATIENT:", "");

        Patient patient = patientRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("Patient not found."));

        AppointmentResponse response =
                appointmentService.reschedulePatientAppointment(
                        appointmentId,
                        patient.getId(),
                        request.getNewDate(),
                        request.getNewTime());

        return ResponseEntity.ok(response);
    }

    // DOCTOR MARK APPOINTMENT AS COMPLETED
    @PutMapping("/doctor/{appointmentId}/complete")
    public ResponseEntity<?> completeAppointment(
            @PathVariable Long appointmentId,
            Authentication authentication) {

        String email = authentication.getName()
                .replace("DOCTOR:", "");

        Doctor doctor = doctorRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("Doctor not found."));

        AppointmentResponse response =
                appointmentService.completeAppointment(
                        appointmentId, doctor.getId());

        return ResponseEntity.ok(response);
    }
}
