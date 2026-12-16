package com.healthcare.doctorappointment.controller;

import com.healthcare.doctorappointment.dto.PublicMedicalProfileResponse;
import com.healthcare.doctorappointment.service.PublicMedicalProfileService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/public/medical-profile")
public class PublicMedicalProfileController {

    private final PublicMedicalProfileService medicalProfileService;

    public PublicMedicalProfileController(
            PublicMedicalProfileService medicalProfileService) {
        this.medicalProfileService = medicalProfileService;
    }

    @GetMapping("/{qrToken}")
    public ResponseEntity<PublicMedicalProfileResponse> getMedicalProfile(
            @PathVariable String qrToken) {

        PublicMedicalProfileResponse response =
                medicalProfileService.getMedicalProfile(qrToken);

        return ResponseEntity.ok(response);
    }
}