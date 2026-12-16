
package com.healthcare.doctorappointment.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;


@Entity
@Table(name = "appointment_selected_services")
public class AppointmentSelectedService {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "appointment_id", nullable = false)
    private Appointment appointment;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "hospital_service_id", nullable = false)
    private HospitalServiceEntity hospitalService;

    @Column(nullable = false)
    private double price;

    private LocalDateTime createdAt;

    @PrePersist
    public void onCreate() {
        createdAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public Appointment getAppointment() {
        return appointment;
    }

    public void setAppointment(Appointment appointment) {
        this.appointment = appointment;
    }

    public HospitalServiceEntity getHospitalService() {
        return hospitalService;
    }

    public void setHospitalService(HospitalServiceEntity hospitalService) {
        this.hospitalService = hospitalService;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
