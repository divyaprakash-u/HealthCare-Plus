
package com.healthcare.doctorappointment.dto;

public class HospitalResponse {

    private Long id;
    private String hospitalName;
    private String address;
    private String city;
    private String state;
    private String phoneNumber;
    private double consultationFee;
    private String website;
    private boolean active;

    public HospitalResponse(
            Long id,
            String hospitalName,
            String address,
            String city,
            String state,
            String phoneNumber,
            double consultationFee,
            String website,
            boolean active) {

        this.id = id;
        this.hospitalName = hospitalName;
        this.address = address;
        this.city = city;
        this.state = state;
        this.phoneNumber = phoneNumber;
        this.consultationFee = consultationFee;
        this.website = website;
        this.active = active;
    }

    public Long getId() {
        return id;
    }

    public String getHospitalName() {
        return hospitalName;
    }

    public String getAddress() {
        return address;
    }

    public String getCity() {
        return city;
    }

    public String getState() {
        return state;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public double getConsultationFee() {
        return consultationFee;
    }

    public String getWebsite() {
        return website;
    }

    public boolean isActive() {
        return active;
    }
}
