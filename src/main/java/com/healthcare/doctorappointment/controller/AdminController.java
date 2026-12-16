
package com.healthcare.doctorappointment.controller;

import com.healthcare.doctorappointment.dto.AdminLoginRequest;
import com.healthcare.doctorappointment.dto.AdminDashboardResponse;
import com.healthcare.doctorappointment.dto.AdminPatientResponse;
import com.healthcare.doctorappointment.dto.AdminDoctorResponse;
import com.healthcare.doctorappointment.dto.AppointmentResponse;
import com.healthcare.doctorappointment.dto.MedicalRecordResponse;
import com.healthcare.doctorappointment.dto.PrescriptionResponse;
import com.healthcare.doctorappointment.dto.MedicineReminderResponse;

import com.healthcare.doctorappointment.service.AdminService;
import com.healthcare.doctorappointment.service.AppointmentService;
import com.healthcare.doctorappointment.service.MedicalRecordService;
import com.healthcare.doctorappointment.service.PrescriptionService;
import com.healthcare.doctorappointment.service.MedicineReminderService;
import com.healthcare.doctorappointment.service.SessionAuthenticationService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final SessionAuthenticationService sessionAuthenticationService;
    private final AdminService adminService;
    private final AppointmentService appointmentService;
    private final MedicalRecordService medicalRecordService;
    private final PrescriptionService prescriptionService;
    private final MedicineReminderService medicineReminderService;

    // CONSTRUCTOR
    public AdminController(
            SessionAuthenticationService sessionAuthenticationService,
            AdminService adminService,
            AppointmentService appointmentService,
            MedicalRecordService medicalRecordService,
            PrescriptionService prescriptionService,
            MedicineReminderService medicineReminderService) {

        this.sessionAuthenticationService = sessionAuthenticationService;
        this.adminService = adminService;
        this.appointmentService = appointmentService;
        this.medicalRecordService = medicalRecordService;
        this.prescriptionService = prescriptionService;
        this.medicineReminderService = medicineReminderService;
    }

    // ADMIN LOGIN
    @PostMapping("/login")
    public ResponseEntity<?> loginAdmin(
            @RequestBody AdminLoginRequest request,
            HttpServletRequest httpRequest,
            HttpServletResponse httpResponse) throws IOException {

        sessionAuthenticationService.login(
                "ADMIN:" + request.getEmail(),
                request.getPassword(),
                httpRequest,
                httpResponse
        );

        return ResponseEntity.ok(
                Map.of("message", "Admin login successful!")
        );
    }

    // ADMIN DASHBOARD STATISTICS
    @GetMapping("/dashboard")
    public ResponseEntity<AdminDashboardResponse> getDashboard() {
        return ResponseEntity.ok(adminService.getDashboardStatistics());
    }

    // GET ALL PATIENTS
    @GetMapping("/patients")
    public ResponseEntity<List<AdminPatientResponse>> getAllPatients() {
        return ResponseEntity.ok(adminService.getAllPatients());
    }

    // GET ALL DOCTORS
    @GetMapping("/doctors")
    public ResponseEntity<List<AdminDoctorResponse>> getAllDoctors() {
        return ResponseEntity.ok(adminService.getAllDoctors());
    }

    // ACTIVATE OR DEACTIVATE PATIENT
    @PutMapping("/patients/{patientId}/status")
    public ResponseEntity<Map<String, String>> updatePatientStatus(
            @PathVariable Long patientId,
            @RequestParam boolean active) {

        String message = adminService.updatePatientStatus(patientId, active);
        return ResponseEntity.ok(Map.of("message", message));
    }

    // ACTIVATE OR DEACTIVATE DOCTOR
    @PutMapping("/doctors/{doctorId}/status")
    public ResponseEntity<Map<String, String>> updateDoctorStatus(
            @PathVariable Long doctorId,
            @RequestParam boolean active) {

        String message = adminService.updateDoctorStatus(doctorId, active);
        return ResponseEntity.ok(Map.of("message", message));
    }

    // GET ALL APPOINTMENTS FOR ADMIN
    @GetMapping("/appointments")
    public ResponseEntity<List<AppointmentResponse>> getAllAppointments() {
        return ResponseEntity.ok(appointmentService.getAllAppointments());
    }

    // ADMIN UPDATE APPOINTMENT STATUS
    @PutMapping("/appointments/{appointmentId}/status")
    public ResponseEntity<AppointmentResponse> updateAppointmentStatus(
            @PathVariable Long appointmentId,
            @RequestParam String status) {

        return ResponseEntity.ok(
                appointmentService.updateAppointmentStatusByAdmin(
                        appointmentId, status
                )
        );
    }

    // ADMIN GET ALL MEDICAL RECORDS
    @GetMapping("/medical-records")
    public ResponseEntity<List<MedicalRecordResponse>> getAllMedicalRecords() {
        return ResponseEntity.ok(
                medicalRecordService.getAllMedicalRecords()
        );
    }

    // ADMIN GET ALL PRESCRIPTIONS
    @GetMapping("/prescriptions")
    public ResponseEntity<List<PrescriptionResponse>> getAllPrescriptions() {
        return ResponseEntity.ok(
                prescriptionService.getAllPrescriptions()
        );
    }

    // ADMIN GET ALL MEDICINE REMINDERS
    @GetMapping("/medicine-reminders")
    public ResponseEntity<List<MedicineReminderResponse>> getAllMedicineReminders() {
        return ResponseEntity.ok(
                medicineReminderService.getAllReminders()
        );
    }
}
