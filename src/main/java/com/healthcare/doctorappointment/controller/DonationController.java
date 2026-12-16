
package com.healthcare.doctorappointment.controller;

import com.healthcare.doctorappointment.dto.DonationResponse;
import com.healthcare.doctorappointment.entity.Donation;
import com.healthcare.doctorappointment.entity.Patient;

import com.healthcare.doctorappointment.repository.PatientRepository;
import com.healthcare.doctorappointment.service.DonationService;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/donations")
public class DonationController {

    private final DonationService donationService;
    private final PatientRepository patientRepository;

    public DonationController(
            DonationService donationService,
            PatientRepository patientRepository) {

        this.donationService = donationService;
        this.patientRepository = patientRepository;
    }

    // PATIENT CREATE CAMPAIGN
    @PostMapping
    public ResponseEntity<DonationResponse> createCampaign(
            @RequestBody Donation request) {

        Long patientId = getLoggedInPatientId();

        return ResponseEntity.ok(
                donationService.createCampaign(patientId, request)
        );
    }

    // PATIENT VIEW OWN CAMPAIGNS
    @GetMapping("/my-campaigns")
    public ResponseEntity<List<DonationResponse>> getMyCampaigns() {

        Long patientId = getLoggedInPatientId();

        return ResponseEntity.ok(
                donationService.getPatientCampaigns(patientId)
        );
    }

    // ADMIN VIEW ALL CAMPAIGNS
    @GetMapping("/admin/all")
    public ResponseEntity<List<DonationResponse>> getAllCampaigns() {

        return ResponseEntity.ok(
                donationService.getAllCampaigns()
        );
    }

    // ADMIN APPROVE OR REJECT CAMPAIGN
    @PutMapping("/admin/{campaignId}/status")
    public ResponseEntity<DonationResponse> updateCampaignStatus(
            @PathVariable Long campaignId,
            @RequestParam String status) {

        return ResponseEntity.ok(
                donationService.updateCampaignStatus(
                        campaignId, status
                )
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
