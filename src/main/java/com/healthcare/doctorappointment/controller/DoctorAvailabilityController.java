
package com.healthcare.doctorappointment.controller;

import com.healthcare.doctorappointment.dto.DoctorAvailabilityRequest;
import com.healthcare.doctorappointment.dto.DoctorAvailabilityResponse;

import com.healthcare.doctorappointment.service.DoctorAvailabilityService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/doctor-availability")
public class DoctorAvailabilityController {

    private final DoctorAvailabilityService availabilityService;

    public DoctorAvailabilityController(
            DoctorAvailabilityService availabilityService) {

        this.availabilityService = availabilityService;
    }

    // ADD AVAILABILITY - LOGGED-IN DOCTOR
    @PostMapping
    public ResponseEntity<DoctorAvailabilityResponse> addAvailability(
            @Valid @RequestBody DoctorAvailabilityRequest request,
            Authentication authentication) {

        String email = authentication.getName()
                .replaceFirst("^DOCTOR:", "");

        DoctorAvailabilityResponse response =
                availabilityService.addAvailability(email, request);

        return ResponseEntity.ok(response);
    }

    // VIEW MY AVAILABILITY - LOGGED-IN DOCTOR
    @GetMapping("/my-availability")
    public ResponseEntity<List<DoctorAvailabilityResponse>> getMyAvailability(
            Authentication authentication) {

        String email = authentication.getName()
                .replaceFirst("^DOCTOR:", "");

        List<DoctorAvailabilityResponse> response =
                availabilityService.getMyAvailability(email);

        return ResponseEntity.ok(response);
    }

    // VIEW AVAILABLE SLOTS - PATIENTS CAN USE THIS
    @GetMapping("/{doctorId}")
    public ResponseEntity<List<DoctorAvailabilityResponse>> getAvailableSlots(
            @PathVariable Long doctorId,
            @RequestParam LocalDate date) {

        List<DoctorAvailabilityResponse> response =
                availabilityService.getAvailableSlots(doctorId, date);

        return ResponseEntity.ok(response);
    }
}
