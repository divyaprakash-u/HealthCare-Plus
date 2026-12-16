
package com.healthcare.doctorappointment.dto;

import java.time.LocalDateTime;

public class AdminDoctorResponse {

    private Long id;
    private String fullName;
    private String email;
    private String phoneNumber;
    private String specialization;
    private String qualification;
    private boolean active;
    private LocalDateTime createdAt;

    public AdminDoctorResponse(
            Long id,
            String fullName,
            String email,
            String phoneNumber,
            String specialization,
            String qualification,
            boolean active,
            LocalDateTime createdAt) {

        this.id = id;
        this.fullName = fullName;
        this.email = email;
        this.phoneNumber = phoneNumber;
        this.specialization = specialization;
        this.qualification = qualification;
        this.active = active;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public String getFullName() {
        return fullName;
    }

    public String getEmail() {
        return email;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public String getSpecialization() {
        return specialization;
    }

    public String getQualification() {
        return qualification;
    }

    public boolean isActive() {
        return active;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
