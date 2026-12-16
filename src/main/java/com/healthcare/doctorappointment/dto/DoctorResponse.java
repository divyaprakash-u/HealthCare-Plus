
package com.healthcare.doctorappointment.dto;

import java.time.LocalDateTime;
import java.math.BigDecimal;

public class DoctorResponse {

    private Long id;
    private String fullName;
    private String email;
    private String phoneNumber;
    private String specialization;
    private String qualification;
    private String hospitalName;
    private BigDecimal consultationFee;
    private LocalDateTime createdAt;

    public DoctorResponse(
            Long id,
            String fullName,
            String email,
            String phoneNumber,
            String specialization,
            String qualification,
            String hospitalName,
            BigDecimal consultationFee,
            LocalDateTime createdAt) {

        this.id = id;
        this.fullName = fullName;
        this.email = email;
        this.phoneNumber = phoneNumber;
        this.specialization = specialization;
        this.qualification = qualification;
        this.hospitalName = hospitalName;
        this.consultationFee = consultationFee;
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

    public String getHospitalName() {
        return hospitalName;
    }

    public BigDecimal getConsultationFee() {
        return consultationFee;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
