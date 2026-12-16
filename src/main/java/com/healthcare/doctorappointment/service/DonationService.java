
package com.healthcare.doctorappointment.service;

import com.healthcare.doctorappointment.dto.DonationResponse;
import com.healthcare.doctorappointment.entity.Donation;
import com.healthcare.doctorappointment.entity.Patient;

import com.healthcare.doctorappointment.repository.DonationRepository;
import com.healthcare.doctorappointment.repository.PatientRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class DonationService {

    private final DonationRepository donationRepository;
    private final PatientRepository patientRepository;

    public DonationService(
            DonationRepository donationRepository,
            PatientRepository patientRepository) {

        this.donationRepository = donationRepository;
        this.patientRepository = patientRepository;
    }

    // CREATE FINANCIAL ASSISTANCE CAMPAIGN
    @Transactional
    public DonationResponse createCampaign(
            Long patientId, Donation request) {

        Patient patient = patientRepository.findById(patientId)
                .orElseThrow(() ->
                        new RuntimeException("Patient not found.")
                );

        Donation donation = new Donation();

        donation.setPatient(patient);
        donation.setCampaignTitle(request.getCampaignTitle());
        donation.setDescription(request.getDescription());
        donation.setTargetAmount(request.getTargetAmount());
        donation.setMedicalPurpose(request.getMedicalPurpose());
        donation.setCollectedAmount(0.0);
        donation.setStatus("PENDING");

        Donation savedDonation = donationRepository.save(donation);

        return convertToResponse(savedDonation);
    }

    // GET PATIENT'S CAMPAIGNS
    @Transactional(readOnly = true)
    public List<DonationResponse> getPatientCampaigns(Long patientId) {

        return donationRepository
                .findByPatientIdOrderByCreatedAtDesc(patientId)
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    // ADMIN GET ALL CAMPAIGNS
    @Transactional(readOnly = true)
    public List<DonationResponse> getAllCampaigns() {

        return donationRepository.findAll()
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    // ADMIN UPDATE CAMPAIGN STATUS
    @Transactional
    public DonationResponse updateCampaignStatus(
            Long campaignId, String status) {

        if (status == null ||
                !List.of(
                        "PENDING",
                        "APPROVED",
                        "REJECTED",
                        "COMPLETED"
                ).contains(status.toUpperCase())) {

            throw new RuntimeException("Invalid campaign status.");
        }

        Donation donation = donationRepository.findById(campaignId)
                .orElseThrow(() ->
                        new RuntimeException("Donation campaign not found.")
                );

        donation.setStatus(status.toUpperCase());

        Donation updatedDonation = donationRepository.save(donation);

        return convertToResponse(updatedDonation);
    }

    // CONVERT ENTITY TO RESPONSE DTO
    private DonationResponse convertToResponse(Donation donation) {

        return new DonationResponse(
                donation.getId(),
                donation.getPatient().getId(),
                donation.getPatient().getFullName(),
                donation.getCampaignTitle(),
                donation.getDescription(),
                donation.getTargetAmount(),
                donation.getCollectedAmount(),
                donation.getMedicalPurpose(),
                donation.getStatus(),
                donation.getCreatedAt()
        );
    }
}
