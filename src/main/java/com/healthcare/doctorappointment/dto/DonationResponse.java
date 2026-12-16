
package com.healthcare.doctorappointment.dto;

import java.time.LocalDateTime;

public class DonationResponse {

    private Long id;
    private Long patientId;
    private String patientName;
    private String campaignTitle;
    private String description;
    private double targetAmount;
    private double collectedAmount;
    private String medicalPurpose;
    private String status;
    private LocalDateTime createdAt;

    public DonationResponse(
            Long id,
            Long patientId,
            String patientName,
            String campaignTitle,
            String description,
            double targetAmount,
            double collectedAmount,
            String medicalPurpose,
            String status,
            LocalDateTime createdAt) {

        this.id = id;
        this.patientId = patientId;
        this.patientName = patientName;
        this.campaignTitle = campaignTitle;
        this.description = description;
        this.targetAmount = targetAmount;
        this.collectedAmount = collectedAmount;
        this.medicalPurpose = medicalPurpose;
        this.status = status;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public Long getPatientId() {
        return patientId;
    }

    public String getPatientName() {
        return patientName;
    }

    public String getCampaignTitle() {
        return campaignTitle;
    }

    public String getDescription() {
        return description;
    }

    public double getTargetAmount() {
        return targetAmount;
    }

    public double getCollectedAmount() {
        return collectedAmount;
    }

    public String getMedicalPurpose() {
        return medicalPurpose;
    }

    public String getStatus() {
        return status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
