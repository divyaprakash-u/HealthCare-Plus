
package com.healthcare.doctorappointment.controller;

import com.healthcare.doctorappointment.entity.Patient;
import com.healthcare.doctorappointment.repository.PatientRepository;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/patients")
public class PatientQrController {

    private final PatientRepository patientRepository;

    public PatientQrController(PatientRepository patientRepository) {
        this.patientRepository = patientRepository;
    }

    @GetMapping("/qr-token")
    public ResponseEntity<?> getPatientQrToken(Authentication authentication) {

        String principalName = authentication.getName();

        String email = principalName.startsWith("PATIENT:")
                ? principalName.substring("PATIENT:".length())
                : principalName;

        Patient patient = patientRepository.findByEmail(email)
                .orElse(null);

        if (patient == null || patient.getQrToken() == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(
                Map.of("qrToken", patient.getQrToken())
        );
    }
}
