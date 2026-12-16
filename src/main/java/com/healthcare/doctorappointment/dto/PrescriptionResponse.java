
package com.healthcare.doctorappointment.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class PrescriptionResponse {

    private Long id;
    private Long patientId;
    private String patientName;
    private Long doctorId;
    private String doctorName;
    private String medicines;
    private String instructions;
    private LocalDate prescriptionDate;
    private LocalDate followUpDate;
    private LocalDateTime createdAt;

    public PrescriptionResponse(
            Long id,
            Long patientId,
            String patientName,
            Long doctorId,
            String doctorName,
            String medicines,
            String instructions,
            LocalDate prescriptionDate,
            LocalDate followUpDate,
            LocalDateTime createdAt) {

        this.id = id;
        this.patientId = patientId;
        this.patientName = patientName;
        this.doctorId = doctorId;
        this.doctorName = doctorName;
        this.medicines = medicines;
        this.instructions = instructions;
        this.prescriptionDate = prescriptionDate;
        this.followUpDate = followUpDate;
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

    public Long getDoctorId() {
        return doctorId;
    }

    public String getDoctorName() {
        return doctorName;
    }

    public String getMedicines() {
        return medicines;
    }

    public String getInstructions() {
        return instructions;
    }

    public LocalDate getPrescriptionDate() {
        return prescriptionDate;
    }

    public LocalDate getFollowUpDate() {
        return followUpDate;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
