
package com.healthcare.doctorappointment.dto;

import java.time.LocalDate;
import java.time.LocalTime;

public class DoctorAvailabilityResponse {

    private Long id;
    private Long doctorId;
    private String doctorName;
    private LocalDate availableDate;
    private LocalTime startTime;
    private LocalTime endTime;
    private boolean available;

    public DoctorAvailabilityResponse(
            Long id,
            Long doctorId,
            String doctorName,
            LocalDate availableDate,
            LocalTime startTime,
            LocalTime endTime,
            boolean available) {

        this.id = id;
        this.doctorId = doctorId;
        this.doctorName = doctorName;
        this.availableDate = availableDate;
        this.startTime = startTime;
        this.endTime = endTime;
        this.available = available;
    }

    public Long getId() {
        return id;
    }

    public Long getDoctorId() {
        return doctorId;
    }

    public String getDoctorName() {
        return doctorName;
    }

    public LocalDate getAvailableDate() {
        return availableDate;
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public LocalTime getEndTime() {
        return endTime;
    }

    public boolean isAvailable() {
        return available;
    }
}
