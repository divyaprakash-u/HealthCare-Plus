
package com.healthcare.doctorappointment.dto;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.LocalDateTime;
import java.math.BigDecimal;
import java.util.List;

public class AppointmentResponse {

    private Long appointmentId;

    private Long patientId;
    private String patientName;
    private String patientEmail;
    private String patientPhone;

    private Long doctorId;
    private String doctorName;
    private String specialization;
    private String hospitalName;

    private BigDecimal consultationFee;
    private BigDecimal estimatedAdditionalCharges;
    private BigDecimal estimatedTotalAmount;

    private List<SelectedHospitalServiceResponse> selectedServices;

    private LocalDate appointmentDate;
    private LocalTime appointmentTime;
    private String reason;
    private String status;
    private LocalDateTime createdAt;

    public AppointmentResponse(
            Long appointmentId,
            Long patientId,
            String patientName,
            String patientEmail,
            String patientPhone,
            Long doctorId,
            String doctorName,
            String specialization,
            String hospitalName,
            BigDecimal consultationFee,
            BigDecimal estimatedAdditionalCharges,
            BigDecimal estimatedTotalAmount,
            List<SelectedHospitalServiceResponse> selectedServices,
            LocalDate appointmentDate,
            LocalTime appointmentTime,
            String reason,
            String status,
            LocalDateTime createdAt) {

        this.appointmentId = appointmentId;
        this.patientId = patientId;
        this.patientName = patientName;
        this.patientEmail = patientEmail;
        this.patientPhone = patientPhone;
        this.doctorId = doctorId;
        this.doctorName = doctorName;
        this.specialization = specialization;
        this.hospitalName = hospitalName;
        this.consultationFee = consultationFee;
        this.estimatedAdditionalCharges = estimatedAdditionalCharges;
        this.estimatedTotalAmount = estimatedTotalAmount;
        this.selectedServices = selectedServices;
        this.appointmentDate = appointmentDate;
        this.appointmentTime = appointmentTime;
        this.reason = reason;
        this.status = status;
        this.createdAt = createdAt;
    }

    public Long getAppointmentId() {
        return appointmentId;
    }

    public Long getPatientId() {
        return patientId;
    }

    public String getPatientName() {
        return patientName;
    }

    public String getPatientEmail() {
        return patientEmail;
    }

    public String getPatientPhone() {
        return patientPhone;
    }

    public Long getDoctorId() {
        return doctorId;
    }

    public String getDoctorName() {
        return doctorName;
    }

    public String getSpecialization() {
        return specialization;
    }

    public String getHospitalName() {
        return hospitalName;
    }

    public BigDecimal getConsultationFee() {
        return consultationFee;
    }

    public BigDecimal getEstimatedAdditionalCharges() {
        return estimatedAdditionalCharges;
    }

    public BigDecimal getEstimatedTotalAmount() {
        return estimatedTotalAmount;
    }

    public List<SelectedHospitalServiceResponse> getSelectedServices() {
        return selectedServices;
    }

    public LocalDate getAppointmentDate() {
        return appointmentDate;
    }

    public LocalTime getAppointmentTime() {
        return appointmentTime;
    }

    public String getReason() {
        return reason;
    }

    public String getStatus() {
        return status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
