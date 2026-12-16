
package com.healthcare.doctorappointment.service;

import com.healthcare.doctorappointment.dto.AdminDashboardResponse;
import com.healthcare.doctorappointment.dto.AdminPatientResponse;
import com.healthcare.doctorappointment.dto.AdminDoctorResponse;

import com.healthcare.doctorappointment.entity.Admin;
import com.healthcare.doctorappointment.entity.Patient;
import com.healthcare.doctorappointment.entity.Doctor;

import com.healthcare.doctorappointment.repository.AdminRepository;
import com.healthcare.doctorappointment.repository.PatientRepository;
import com.healthcare.doctorappointment.repository.DoctorRepository;
import com.healthcare.doctorappointment.repository.AppointmentRepository;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AdminService {

    private final AdminRepository adminRepository;
    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;
    private final AppointmentRepository appointmentRepository;
    private final PasswordEncoder passwordEncoder;

    public AdminService(
            AdminRepository adminRepository,
            PatientRepository patientRepository,
            DoctorRepository doctorRepository,
            AppointmentRepository appointmentRepository,
            PasswordEncoder passwordEncoder) {

        this.adminRepository = adminRepository;
        this.patientRepository = patientRepository;
        this.doctorRepository = doctorRepository;
        this.appointmentRepository = appointmentRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // REGISTER ADMIN
    public String registerAdmin(
            String fullName,
            String email,
            String password) {

        if (adminRepository.existsByEmail(email)) {
            throw new RuntimeException(
                    "Admin email is already registered.");
        }

        Admin admin = new Admin();

        admin.setFullName(fullName);
        admin.setEmail(email);
        admin.setPasswordHash(passwordEncoder.encode(password));

        adminRepository.save(admin);

        return "Admin account created successfully!";
    }

    // RESET ADMIN PASSWORD
    public String resetAdminPassword(
            String email,
            String newPassword) {

        Admin admin = adminRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("Admin not found."));

        admin.setPasswordHash(
                passwordEncoder.encode(newPassword));

        adminRepository.save(admin);

        return "Admin password updated successfully!";
    }

    // GET ADMIN DASHBOARD STATISTICS
    public AdminDashboardResponse getDashboardStatistics() {

        long totalPatients = patientRepository.count();

        long totalDoctors = doctorRepository.count();

        long totalAppointments = appointmentRepository.count();

        long pendingAppointments =
                appointmentRepository.countByStatus("PENDING");

        long approvedAppointments =
                appointmentRepository.countByStatus("APPROVED");

        long completedAppointments =
                appointmentRepository.countByStatus("COMPLETED");

        return new AdminDashboardResponse(
                totalPatients,
                totalDoctors,
                totalAppointments,
                pendingAppointments,
                approvedAppointments,
                completedAppointments
        );
    }

    // GET ALL PATIENTS
    public List<AdminPatientResponse> getAllPatients() {

        return patientRepository.findAll()
                .stream()
                .map(patient -> new AdminPatientResponse(
                        patient.getId(),
                        patient.getFullName(),
                        patient.getEmail(),
                        patient.getPhoneNumber(),
                        patient.getDateOfBirth(),
                        patient.getGender(),
                        patient.isActive(),
                        patient.getCreatedAt()
                ))
                .toList();
    }

    // GET ALL DOCTORS
    public List<AdminDoctorResponse> getAllDoctors() {

        return doctorRepository.findAll()
                .stream()
                .map(doctor -> new AdminDoctorResponse(
                        doctor.getId(),
                        doctor.getFullName(),
                        doctor.getEmail(),
                        doctor.getPhoneNumber(),
                        doctor.getSpecialization(),
                        doctor.getQualification(),
                        doctor.isActive(),
                        doctor.getCreatedAt()
                ))
                .toList();
    }

    // ACTIVATE OR DEACTIVATE PATIENT
    public String updatePatientStatus(
            Long patientId,
            boolean active) {

        Patient patient = patientRepository.findById(patientId)
                .orElseThrow(() ->
                        new RuntimeException("Patient not found."));

        patient.setActive(active);

        patientRepository.save(patient);

        return active
                ? "Patient account activated successfully!"
                : "Patient account deactivated successfully!";
    }

    // ACTIVATE OR DEACTIVATE DOCTOR
    public String updateDoctorStatus(
            Long doctorId,
            boolean active) {

        Doctor doctor = doctorRepository.findById(doctorId)
                .orElseThrow(() ->
                        new RuntimeException("Doctor not found."));

        doctor.setActive(active);

        doctorRepository.save(doctor);

        return active
                ? "Doctor account activated successfully!"
                : "Doctor account deactivated successfully!";
    }
}
