
package com.healthcare.doctorappointment.service;

import com.healthcare.doctorappointment.dto.DoctorAvailabilityRequest;
import com.healthcare.doctorappointment.dto.DoctorAvailabilityResponse;

import com.healthcare.doctorappointment.entity.Doctor;
import com.healthcare.doctorappointment.entity.DoctorAvailability;

import com.healthcare.doctorappointment.repository.DoctorRepository;
import com.healthcare.doctorappointment.repository.DoctorAvailabilityRepository;

import com.healthcare.doctorappointment.exception.AppointmentConflictException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class DoctorAvailabilityService {

    private final DoctorRepository doctorRepository;
    private final DoctorAvailabilityRepository availabilityRepository;

    public DoctorAvailabilityService(
            DoctorRepository doctorRepository,
            DoctorAvailabilityRepository availabilityRepository) {

        this.doctorRepository = doctorRepository;
        this.availabilityRepository = availabilityRepository;
    }

    // ADD DOCTOR AVAILABILITY
    @Transactional
    public DoctorAvailabilityResponse addAvailability(
            String email,
            DoctorAvailabilityRequest request) {

        if (request.getAvailableDate() == null
                || request.getStartTime() == null
                || request.getEndTime() == null) {

            throw new IllegalArgumentException(
                    "Availability date and times are required.");
        }

        if (!request.getAvailableDate().isAfter(LocalDate.now())) {
            throw new IllegalArgumentException(
                    "Availability date must be in the future.");
        }

        if (!request.getEndTime().isAfter(request.getStartTime())) {
            throw new IllegalArgumentException(
                    "End time must be later than start time.");
        }

        Doctor doctor = doctorRepository
                .findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("Doctor not found.")
                );

        // CHECK FOR OVERLAPPING AVAILABILITY
        List<DoctorAvailability> existingSlots =
                availabilityRepository
                        .findByDoctorIdAndAvailableDateAndAvailableTrue(
                                doctor.getId(),
                                request.getAvailableDate());

        boolean overlapping = existingSlots.stream().anyMatch(slot ->
                request.getStartTime().isBefore(slot.getEndTime())
                        && request.getEndTime().isAfter(slot.getStartTime()));

        if (overlapping) {
            throw new AppointmentConflictException(
                    "This availability time overlaps with an existing slot.");
        }

        DoctorAvailability availability = new DoctorAvailability();

        availability.setDoctor(doctor);
        availability.setAvailableDate(request.getAvailableDate());
        availability.setStartTime(request.getStartTime());
        availability.setEndTime(request.getEndTime());
        availability.setAvailable(true);

        DoctorAvailability saved =
                availabilityRepository.save(availability);

        return convertToResponse(saved);
    }

    // VIEW LOGGED-IN DOCTOR AVAILABILITY
    @Transactional(readOnly = true)
    public List<DoctorAvailabilityResponse> getMyAvailability(
            String email) {

        Doctor doctor = doctorRepository
                .findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("Doctor not found.")
                );

        return availabilityRepository.findByDoctorId(doctor.getId())
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    // VIEW AVAILABLE SLOTS FOR A DOCTOR AND DATE
    @Transactional(readOnly = true)
    public List<DoctorAvailabilityResponse> getAvailableSlots(
            Long doctorId,
            LocalDate date) {

        return availabilityRepository
                .findByDoctorIdAndAvailableDateAndAvailableTrue(
                        doctorId,
                        date
                )
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    // CONVERT ENTITY TO RESPONSE DTO
    private DoctorAvailabilityResponse convertToResponse(
            DoctorAvailability availability) {

        return new DoctorAvailabilityResponse(
                availability.getId(),
                availability.getDoctor().getId(),
                availability.getDoctor().getFullName(),
                availability.getAvailableDate(),
                availability.getStartTime(),
                availability.getEndTime(),
                availability.isAvailable()
        );
    }
}
