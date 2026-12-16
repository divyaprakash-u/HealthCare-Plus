
package com.healthcare.doctorappointment.dto;

public class DoctorLoginResponse {

    private String message;
    private String fullName;
    private String specialization;

    public DoctorLoginResponse(
            String message,
            String fullName,
            String specialization) {

        this.message = message;
        this.fullName = fullName;
        this.specialization = specialization;
    }

    public String getMessage() {
        return message;
    }

    public String getFullName() {
        return fullName;
    }

    public String getSpecialization() {
        return specialization;
    }
}
