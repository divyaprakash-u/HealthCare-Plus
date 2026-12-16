
package com.healthcare.doctorappointment.controller;

import com.healthcare.doctorappointment.dto.PatientRegistrationRequest;
import com.healthcare.doctorappointment.dto.PatientLoginRequest;
import com.healthcare.doctorappointment.dto.PatientProfileResponse;

import com.healthcare.doctorappointment.service.PatientService;
import com.healthcare.doctorappointment.service.SessionAuthenticationService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import com.healthcare.doctorappointment.dto.PatientProfileUpdateRequest;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/patients")
@CrossOrigin(origins = "*")
public class PatientController {

    private final PatientService patientService;
    private final SessionAuthenticationService sessionAuthenticationService;

    public PatientController(
            PatientService patientService,
            SessionAuthenticationService sessionAuthenticationService) {

        this.patientService = patientService;
        this.sessionAuthenticationService = sessionAuthenticationService;
    }

    // PATIENT REGISTRATION
    @PostMapping("/register")
    public ResponseEntity<String> registerPatient(
            @RequestBody PatientRegistrationRequest request) {

        String message = patientService.registerPatient(request);

        return ResponseEntity.ok(message);
    }

    // PATIENT LOGIN
    @PostMapping("/login")
    public ResponseEntity<String> loginPatient(
            @RequestBody PatientLoginRequest request,
            HttpServletRequest httpRequest,
            HttpServletResponse httpResponse) {

        Authentication authentication =
                sessionAuthenticationService.login(
                        "PATIENT:" + request.getEmail(),
                        request.getPassword(),
                        httpRequest,
                        httpResponse
                );

        return ResponseEntity.ok(
                "Patient login successful!"
        );
    }

    // GET LOGGED-IN PATIENT PROFILE
    @GetMapping("/profile")
    public ResponseEntity<PatientProfileResponse> getPatientProfile(
            Authentication authentication) {

        String email = authentication.getName().replace("PATIENT:", "");

        PatientProfileResponse profile =
                patientService.getPatientProfile(email);

        return ResponseEntity.ok(profile);
    }

    // UPDATE LOGGED-IN PATIENT PROFILE
    @PutMapping("/profile")
    public ResponseEntity<PatientProfileResponse> updatePatientProfile(
            @Valid @RequestBody PatientProfileUpdateRequest request,
            Authentication authentication) {

        String email = authentication.getName().replace("PATIENT:", "");

        PatientProfileResponse updatedProfile =
                patientService.updatePatientProfile(email, request);

        return ResponseEntity.ok(updatedProfile);
    }
    // TEMPORARY PASSWORD RESET FOR TESTING


}
