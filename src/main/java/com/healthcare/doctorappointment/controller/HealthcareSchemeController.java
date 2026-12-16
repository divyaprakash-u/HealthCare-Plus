
package com.healthcare.doctorappointment.controller;

import com.healthcare.doctorappointment.entity.HealthcareScheme;
import com.healthcare.doctorappointment.service.HealthcareSchemeService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/healthcare-schemes")
public class HealthcareSchemeController {

    private final HealthcareSchemeService schemeService;

    public HealthcareSchemeController(
            HealthcareSchemeService schemeService) {

        this.schemeService = schemeService;
    }

    // GET ALL ACTIVE HEALTHCARE SCHEMES
    @GetMapping
    public ResponseEntity<List<HealthcareScheme>> getAllSchemes() {

        return ResponseEntity.ok(
                schemeService.getAllActiveSchemes()
        );
    }

    // GET SCHEMES BY STATE
    @GetMapping("/state")
    public ResponseEntity<List<HealthcareScheme>> getSchemesByState(
            @RequestParam String state) {

        return ResponseEntity.ok(
                schemeService.getSchemesByState(state)
        );
    }

    // ADMIN ADD NEW SCHEME
    @PostMapping
    public ResponseEntity<HealthcareScheme> addScheme(
            @RequestBody HealthcareScheme scheme) {

        return ResponseEntity.ok(
                schemeService.addScheme(scheme)
        );
    }

    // ADMIN UPDATE SCHEME
    @PutMapping("/{schemeId}")
    public ResponseEntity<HealthcareScheme> updateScheme(
            @PathVariable Long schemeId,
            @RequestBody HealthcareScheme scheme) {

        return ResponseEntity.ok(
                schemeService.updateScheme(schemeId, scheme)
        );
    }

    // ADMIN ACTIVATE OR DEACTIVATE SCHEME
    @PutMapping("/{schemeId}/status")
    public ResponseEntity<Map<String, String>> updateSchemeStatus(
            @PathVariable Long schemeId,
            @RequestParam boolean active) {

        String message = schemeService.updateSchemeStatus(
                schemeId, active
        );

        return ResponseEntity.ok(
                Map.of("message", message)
        );
    }
}
