
package com.healthcare.doctorappointment.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public class AppointmentServiceSelectionRequest {

    @NotNull(message = "Appointment ID is required.")
    private Long appointmentId;

    @NotEmpty(message = "Please select at least one service.")
    private List<Long> hospitalServiceIds;

    public Long getAppointmentId() {
        return appointmentId;
    }

    public void setAppointmentId(Long appointmentId) {
        this.appointmentId = appointmentId;
    }

    public List<Long> getHospitalServiceIds() {
        return hospitalServiceIds;
    }

    public void setHospitalServiceIds(
            List<Long> hospitalServiceIds) {
        this.hospitalServiceIds = hospitalServiceIds;
    }
}
