
package com.healthcare.doctorappointment.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public class MedicineReminderResponse {

    private Long id;
    private Long patientId;
    private String medicineName;
    private String dosage;
    private LocalDate reminderDate;
    private LocalTime reminderTime;
    private String instructions;
    private boolean taken;
    private LocalDateTime createdAt;

    public MedicineReminderResponse(
            Long id,
            Long patientId,
            String medicineName,
            String dosage,
            LocalDate reminderDate,
            LocalTime reminderTime,
            String instructions,
            boolean taken,
            LocalDateTime createdAt) {

        this.id = id;
        this.patientId = patientId;
        this.medicineName = medicineName;
        this.dosage = dosage;
        this.reminderDate = reminderDate;
        this.reminderTime = reminderTime;
        this.instructions = instructions;
        this.taken = taken;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public Long getPatientId() {
        return patientId;
    }

    public String getMedicineName() {
        return medicineName;
    }

    public String getDosage() {
        return dosage;
    }

    public LocalDate getReminderDate() {
        return reminderDate;
    }

    public LocalTime getReminderTime() {
        return reminderTime;
    }

    public String getInstructions() {
        return instructions;
    }

    public boolean isTaken() {
        return taken;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
