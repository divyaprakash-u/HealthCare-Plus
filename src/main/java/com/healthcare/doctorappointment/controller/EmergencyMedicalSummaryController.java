
package com.healthcare.doctorappointment.controller;

import com.healthcare.doctorappointment.entity.EmergencyMedicalSummary;
import com.healthcare.doctorappointment.entity.Patient;

import com.healthcare.doctorappointment.repository.PatientRepository;
import com.healthcare.doctorappointment.service.EmergencyMedicalSummaryService;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/emergency-medical-summary")
public class EmergencyMedicalSummaryController {

    private final EmergencyMedicalSummaryService summaryService;
    private final PatientRepository patientRepository;

    public EmergencyMedicalSummaryController(
            EmergencyMedicalSummaryService summaryService,
            PatientRepository patientRepository) {

        this.summaryService = summaryService;
        this.patientRepository = patientRepository;
    }

    // GET LOGGED-IN PATIENT'S EMERGENCY SUMMARY
    @GetMapping
    public ResponseEntity<EmergencyMedicalSummary> getSummary() {

        Long patientId = getLoggedInPatientId();

        return ResponseEntity.ok(
                summaryService.getSummary(patientId)
        );
    }

    // CREATE OR UPDATE LOGGED-IN PATIENT'S SUMMARY
    @PostMapping
    public ResponseEntity<EmergencyMedicalSummary> saveSummary(
            @RequestBody EmergencyMedicalSummary request) {

        Long patientId = getLoggedInPatientId();

        return ResponseEntity.ok(
                summaryService.saveSummary(patientId, request)
        );
    }

    // GET LOGGED-IN PATIENT ID
    private Long getLoggedInPatientId() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null ||
                !authentication.isAuthenticated() ||
                !authentication.getName().startsWith("PATIENT:")) {

            throw new RuntimeException(
                    "Only logged-in patients can access this information."
            );
        }

        String email = authentication.getName().substring(8);

        Patient patient = patientRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("Patient not found.")
                );

        return patient.getId();
    }
}
