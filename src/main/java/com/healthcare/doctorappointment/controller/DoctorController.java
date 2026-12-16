
package com.healthcare.doctorappointment.controller;

import com.healthcare.doctorappointment.dto.DoctorRegistrationRequest;
import com.healthcare.doctorappointment.dto.DoctorLoginRequest;
import com.healthcare.doctorappointment.dto.DoctorLoginResponse;
import com.healthcare.doctorappointment.dto.DoctorResponse;
import com.healthcare.doctorappointment.dto.DoctorProfileUpdateRequest;

import com.healthcare.doctorappointment.entity.Doctor;
import com.healthcare.doctorappointment.repository.DoctorRepository;
import com.healthcare.doctorappointment.service.DoctorService;
import com.healthcare.doctorappointment.service.SessionAuthenticationService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/doctors")
public class DoctorController {

    private final DoctorService doctorService;
    private final DoctorRepository doctorRepository;
    private final SessionAuthenticationService sessionAuthenticationService;

    public DoctorController(
            DoctorService doctorService,
            DoctorRepository doctorRepository,
            SessionAuthenticationService sessionAuthenticationService) {

        this.doctorService = doctorService;
        this.doctorRepository = doctorRepository;
        this.sessionAuthenticationService = sessionAuthenticationService;
    }

    // DOCTOR REGISTRATION
    @PostMapping("/register")
    public ResponseEntity<String> registerDoctor(
            @Valid @RequestBody DoctorRegistrationRequest request) {

        String message = doctorService.registerDoctor(request);

        return ResponseEntity.ok(message);
    }

    // DOCTOR LOGIN
    @PostMapping("/login")
    public ResponseEntity<DoctorLoginResponse> loginDoctor(
            @RequestBody DoctorLoginRequest request,
            HttpServletRequest httpRequest,
            HttpServletResponse httpResponse) {

        sessionAuthenticationService.login(
                "DOCTOR:" + request.getEmail(),
                request.getPassword(),
                httpRequest,
                httpResponse
        );

        Doctor doctor = doctorRepository
                .findByEmail(request.getEmail())
                .orElseThrow();

        DoctorLoginResponse response = new DoctorLoginResponse(
                "Doctor login successful!",
                doctor.getFullName(),
                doctor.getSpecialization()
        );

        return ResponseEntity.ok(response);
    }

    // VIEW ALL DOCTORS
    @GetMapping
    public ResponseEntity<List<DoctorResponse>> getAllDoctors() {

        List<DoctorResponse> doctors =
                doctorService.getAllDoctors();

        return ResponseEntity.ok(doctors);
    }
    // ADMIN: ASSIGN HOSPITAL TO EXISTING DOCTOR
@PutMapping("/{doctorId}/assign-hospital/{hospitalId}")
public ResponseEntity<String> assignHospitalToDoctor(
        @PathVariable Long doctorId,
        @PathVariable Long hospitalId) {

    String message = doctorService.assignHospitalToDoctor(
            doctorId,
            hospitalId
    );

    return ResponseEntity.ok(message);
}

    // UPDATE LOGGED-IN DOCTOR PROFILE
    @PutMapping("/profile")
    public ResponseEntity<DoctorResponse> updateDoctorProfile(
            @Valid @RequestBody DoctorProfileUpdateRequest request,
            Authentication authentication) {

        String email = authentication.getName()
                .replaceFirst("^DOCTOR:", "");

        DoctorResponse updatedDoctor =
                doctorService.updateDoctorProfile(email, request);

        return ResponseEntity.ok(updatedDoctor);
    }
}
