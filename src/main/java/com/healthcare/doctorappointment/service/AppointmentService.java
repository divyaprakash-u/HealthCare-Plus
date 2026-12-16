
package com.healthcare.doctorappointment.service;

import com.healthcare.doctorappointment.entity.Appointment;
import com.healthcare.doctorappointment.entity.AppointmentSelectedService;
import com.healthcare.doctorappointment.entity.DoctorAvailability;
import com.healthcare.doctorappointment.entity.Hospital;
import com.healthcare.doctorappointment.entity.HospitalServiceEntity;

import com.healthcare.doctorappointment.dto.AppointmentResponse;

import com.healthcare.doctorappointment.repository.AppointmentRepository;
import com.healthcare.doctorappointment.repository.AppointmentSelectedServiceRepository;
import com.healthcare.doctorappointment.repository.DoctorAvailabilityRepository;
import com.healthcare.doctorappointment.repository.HospitalServiceRepository;

import com.healthcare.doctorappointment.exception.AppointmentConflictException;
import com.healthcare.doctorappointment.dto.SelectedHospitalServiceResponse;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Service
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final DoctorAvailabilityRepository availabilityRepository;
    private final HospitalServiceRepository hospitalServiceRepository;
    private final AppointmentSelectedServiceRepository selectedServiceRepository;

    public AppointmentService(
            AppointmentRepository appointmentRepository,
            DoctorAvailabilityRepository availabilityRepository,
            HospitalServiceRepository hospitalServiceRepository,
            AppointmentSelectedServiceRepository selectedServiceRepository) {

        this.appointmentRepository = appointmentRepository;
        this.availabilityRepository = availabilityRepository;
        this.hospitalServiceRepository = hospitalServiceRepository;
        this.selectedServiceRepository = selectedServiceRepository;
    }
    // GET ACTIVE SERVICES PROVIDED BY A HOSPITAL
       @Transactional(readOnly = true)

public List<HospitalServiceEntity> getAvailableHospitalServices(Long hospitalId) {

    return hospitalServiceRepository
            .findByHospitalIdAndActiveTrue(hospitalId);
}

    // VALIDATE DOCTOR AVAILABILITY
    private void validateDoctorAvailability(
            Long doctorId,
            LocalDate date,
            LocalTime time) {

        if (date == null || time == null) {
            throw new AppointmentConflictException(
                    "Appointment date and time are required.");
        }

        if (!date.isAfter(LocalDate.now())) {
            throw new AppointmentConflictException(
                    "Appointment date must be in the future.");
        }

        List<DoctorAvailability> slots =
                availabilityRepository
                        .findByDoctorIdAndAvailableDateAndAvailableTrue(
                                doctorId, date);

        boolean available = slots.stream().anyMatch(slot ->
                !time.isBefore(slot.getStartTime())
                        && time.isBefore(slot.getEndTime()));

        if (!available) {
            throw new AppointmentConflictException(
                    "Doctor is not available at the selected date and time.");
        }
    }

    // CHECK DOUBLE BOOKING
    private void validateNoDoubleBooking(
            Long doctorId,
            LocalDate date,
            LocalTime time) {

        boolean alreadyBooked =
                appointmentRepository
                        .existsByDoctorIdAndAppointmentDateAndAppointmentTimeAndStatusIn(
                                doctorId,
                                date,
                                time,
                                List.of("PENDING", "APPROVED"));

        if (alreadyBooked) {
            throw new AppointmentConflictException(
                    "This appointment time is already booked.");
        }
    }

    // CHECK DOUBLE BOOKING WHILE RESCHEDULING
    private void validateNoDoubleBooking(
            Long doctorId,
            LocalDate date,
            LocalTime time,
            Long appointmentId) {

        boolean alreadyBooked =
                appointmentRepository
                        .existsByDoctorIdAndAppointmentDateAndAppointmentTimeAndStatusInAndIdNot(
                                doctorId,
                                date,
                                time,
                                List.of("PENDING", "APPROVED"),
                                appointmentId);

        if (alreadyBooked) {
            throw new AppointmentConflictException(
                    "This appointment time is already booked.");
        }
    }

    // BOOK APPOINTMENT
    @Transactional
    public Appointment bookAppointment(Appointment appointment) {

        validateDoctorAvailability(
                appointment.getDoctor().getId(),
                appointment.getAppointmentDate(),
                appointment.getAppointmentTime());

        validateNoDoubleBooking(
                appointment.getDoctor().getId(),
                appointment.getAppointmentDate(),
                appointment.getAppointmentTime());

        appointment.setStatus("PENDING");

        return appointmentRepository.save(appointment);
    }
    // GET SINGLE APPOINTMENT RESPONSE
@Transactional(readOnly = true)
public AppointmentResponse getAppointmentResponse(Long appointmentId) {

    Appointment appointment = appointmentRepository
            .findById(appointmentId)
            .orElseThrow(() ->
                    new RuntimeException("Appointment not found."));

    return convertToResponse(appointment);
}

    // GET PATIENT APPOINTMENTS
    @Transactional(readOnly = true)
    public List<AppointmentResponse> getPatientAppointments(Long patientId) {

        List<Appointment> appointments =
                appointmentRepository
                        .findByPatientIdOrderByAppointmentDateDesc(patientId);

        return appointments.stream()
                .map(this::convertToResponse)
                .toList();
    }

    // GET DOCTOR APPOINTMENTS
    @Transactional(readOnly = true)
    public List<AppointmentResponse> getDoctorAppointments(Long doctorId) {

        List<Appointment> appointments =
                appointmentRepository
                        .findByDoctorIdOrderByAppointmentDateDesc(doctorId);

        return appointments.stream()
                .map(this::convertToResponse)
                .toList();
    }

    // GET ALL APPOINTMENTS FOR ADMIN
    @Transactional(readOnly = true)
    public List<AppointmentResponse> getAllAppointments() {

        List<Appointment> appointments =
                appointmentRepository.findAll();

        return appointments.stream()
                .map(this::convertToResponse)
                .toList();
    }

    // DOCTOR SELECTS HOSPITAL SERVICES FOR AN APPOINTMENT
    @Transactional
    public AppointmentResponse selectHospitalServices(
            Long appointmentId,
            Long doctorId,
            List<Long> hospitalServiceIds) {

        Appointment appointment = appointmentRepository
                .findById(appointmentId)
                .orElseThrow(() ->
                        new RuntimeException("Appointment not found."));

        if (!appointment.getDoctor().getId().equals(doctorId)) {
            throw new RuntimeException(
                    "You are not authorized to update this appointment.");
        }

        if (!"APPROVED".equals(appointment.getStatus())) {
            throw new RuntimeException(
                    "Services can only be selected for approved appointments.");
        }

        Hospital hospital = appointment.getDoctor().getHospital();

        if (hospital == null) {
            throw new RuntimeException(
                    "No hospital is assigned to this doctor.");
        }
        if (!hospital.isActive()) {
    throw new RuntimeException(
            "Services cannot be selected because the hospital is inactive.");
}

        if (hospitalServiceIds == null || hospitalServiceIds.isEmpty()) {
            throw new RuntimeException(
                    "Please select at least one hospital service.");
        }

        List<Long> uniqueIds = hospitalServiceIds.stream()
                .distinct()
                .toList();

        if (uniqueIds.size() != hospitalServiceIds.size()) {
            throw new RuntimeException(
                    "Duplicate hospital services are not allowed.");
        }

        List<HospitalServiceEntity> availableServices =
                hospitalServiceRepository
                        .findByHospitalIdAndActiveTrue(hospital.getId());

        List<HospitalServiceEntity> selectedServices = availableServices.stream()
                .filter(service -> uniqueIds.contains(service.getId()))
                .toList();

        if (selectedServices.size() != uniqueIds.size()) {
            throw new RuntimeException(
                    "One or more selected services are invalid or inactive.");
        }

        // REMOVE PREVIOUS SERVICE SELECTIONS
        selectedServiceRepository.deleteByAppointmentId(appointmentId);

        // SAVE NEW SERVICE SELECTIONS WITH PRICE SNAPSHOTS
        for (HospitalServiceEntity service : selectedServices) {

            AppointmentSelectedService selectedService =
                    new AppointmentSelectedService();

            selectedService.setAppointment(appointment);
            selectedService.setHospitalService(service);
            selectedService.setPrice(service.getPrice());

            selectedServiceRepository.save(selectedService);
        }

        return convertToResponse(appointment);
    }

    // ADMIN UPDATE APPOINTMENT STATUS
    @Transactional
    public AppointmentResponse updateAppointmentStatusByAdmin(
            Long appointmentId,
            String newStatus) {

        Appointment appointment = appointmentRepository
                .findById(appointmentId)
                .orElseThrow(() ->
                        new RuntimeException("Appointment not found."));

        if (!List.of(
                "PENDING",
                "APPROVED",
                "REJECTED",
                "CANCELLED",
                "COMPLETED"
        ).contains(newStatus)) {

            throw new RuntimeException("Invalid appointment status.");
        }

        appointment.setStatus(newStatus);

        Appointment updatedAppointment =
                appointmentRepository.save(appointment);

        return convertToResponse(updatedAppointment);
    }

    // CANCEL PATIENT APPOINTMENT
    @Transactional
    public AppointmentResponse cancelPatientAppointment(
            Long appointmentId,
            Long patientId) {

        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() ->
                        new RuntimeException("Appointment not found."));

        if (!appointment.getPatient().getId().equals(patientId)) {
            throw new RuntimeException(
                    "You are not authorized to cancel this appointment.");
        }

        if (!"PENDING".equals(appointment.getStatus())) {
            throw new RuntimeException(
                    "Only pending appointments can be cancelled.");
        }

        appointment.setStatus("CANCELLED");

        Appointment cancelledAppointment =
                appointmentRepository.save(appointment);

        return convertToResponse(cancelledAppointment);
    }

    // APPROVE OR REJECT APPOINTMENT
    @Transactional
    public AppointmentResponse updateAppointmentStatus(
            Long appointmentId,
            Long doctorId,
            String newStatus) {

        Appointment appointment = appointmentRepository
                .findById(appointmentId)
                .orElseThrow(() ->
                        new RuntimeException("Appointment not found."));

        if (!appointment.getDoctor().getId().equals(doctorId)) {
            throw new RuntimeException(
                    "You are not authorized to update this appointment.");
        }

        if (!"PENDING".equals(appointment.getStatus())) {
            throw new RuntimeException(
                    "Only pending appointments can be updated.");
        }

        if (!"APPROVED".equals(newStatus)
                && !"REJECTED".equals(newStatus)) {

            throw new RuntimeException("Invalid appointment status.");
        }

        appointment.setStatus(newStatus);

        Appointment updatedAppointment =
                appointmentRepository.save(appointment);

        return convertToResponse(updatedAppointment);
    }

    // RESCHEDULE PATIENT APPOINTMENT
    @Transactional
    public AppointmentResponse reschedulePatientAppointment(
            Long appointmentId,
            Long patientId,
            LocalDate newDate,
            LocalTime newTime) {

        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() ->
                        new RuntimeException("Appointment not found."));

        if (!appointment.getPatient().getId().equals(patientId)) {
            throw new RuntimeException(
                    "You are not authorized to reschedule this appointment.");
        }

        if (!"PENDING".equals(appointment.getStatus())
                && !"APPROVED".equals(appointment.getStatus())) {

            throw new RuntimeException(
                    "Only pending or approved appointments can be rescheduled.");
        }

        Long doctorId = appointment.getDoctor().getId();

        validateDoctorAvailability(doctorId, newDate, newTime);

        validateNoDoubleBooking(
                doctorId, newDate, newTime, appointmentId);

        appointment.setAppointmentDate(newDate);
        appointment.setAppointmentTime(newTime);

        Appointment updatedAppointment =
                appointmentRepository.save(appointment);

        return convertToResponse(updatedAppointment);
    }

    // MARK APPOINTMENT AS COMPLETED
    @Transactional
    public AppointmentResponse completeAppointment(
            Long appointmentId,
            Long doctorId) {

        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() ->
                        new RuntimeException("Appointment not found."));

        if (!appointment.getDoctor().getId().equals(doctorId)) {
            throw new RuntimeException(
                    "You are not authorized to complete this appointment.");
        }

        if (!"APPROVED".equals(appointment.getStatus())) {
            throw new RuntimeException(
                    "Only approved appointments can be completed.");
        }

        appointment.setStatus("COMPLETED");

        Appointment completedAppointment =
                appointmentRepository.save(appointment);

        return convertToResponse(completedAppointment);
    }

    
    // CONVERT ENTITY TO DTO
    private AppointmentResponse convertToResponse(Appointment appointment) {

        Hospital hospital = appointment.getDoctor().getHospital();

        String hospitalName = null;
        BigDecimal consultationFee = BigDecimal.ZERO;

        if (hospital != null) {
            hospitalName = hospital.getHospitalName();
            consultationFee =
                    BigDecimal.valueOf(hospital.getConsultationFee());
        }

        // GET SELECTED HOSPITAL SERVICES
        List<AppointmentSelectedService> selectedServices =
                selectedServiceRepository.findByAppointmentId(
                        appointment.getId());

        // CALCULATE ADDITIONAL SERVICE CHARGES
        BigDecimal additionalCharges = selectedServices.stream()
                .map(service -> BigDecimal.valueOf(service.getPrice()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // CALCULATE ESTIMATED TOTAL
        BigDecimal estimatedTotal =
                consultationFee.add(additionalCharges);

        // CONVERT SELECTED SERVICES INTO RESPONSE DTO
        List<SelectedHospitalServiceResponse> serviceResponses =
                selectedServices.stream()
                        .map(service -> new SelectedHospitalServiceResponse(
                                service.getHospitalService().getServiceName(),
                                BigDecimal.valueOf(service.getPrice())
                        ))
                        .toList();

        return new AppointmentResponse(
                appointment.getId(),

                appointment.getPatient().getId(),
                appointment.getPatient().getFullName(),
                appointment.getPatient().getEmail(),
                appointment.getPatient().getPhoneNumber(),

                appointment.getDoctor().getId(),
                appointment.getDoctor().getFullName(),
                appointment.getDoctor().getSpecialization(),

                hospitalName,
                consultationFee,
                additionalCharges,
                estimatedTotal,
                serviceResponses,

                appointment.getAppointmentDate(),
                appointment.getAppointmentTime(),
                appointment.getReason(),
                appointment.getStatus(),
                appointment.getCreatedAt()
        );
    }
}
