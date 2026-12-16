
package com.healthcare.doctorappointment.service;

import com.healthcare.doctorappointment.dto.PrescriptionRequest;
import com.healthcare.doctorappointment.dto.PrescriptionResponse;

import com.healthcare.doctorappointment.entity.Prescription;
import com.healthcare.doctorappointment.entity.Patient;
import com.healthcare.doctorappointment.entity.Doctor;

import com.healthcare.doctorappointment.repository.PrescriptionRepository;
import com.healthcare.doctorappointment.repository.PatientRepository;
import com.healthcare.doctorappointment.repository.DoctorRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class PrescriptionService {

    private final PrescriptionRepository prescriptionRepository;
    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;

    public PrescriptionService(
            PrescriptionRepository prescriptionRepository,
            PatientRepository patientRepository,
            DoctorRepository doctorRepository) {

        this.prescriptionRepository = prescriptionRepository;
        this.patientRepository = patientRepository;
        this.doctorRepository = doctorRepository;
    }

    // DOCTOR CREATES PRESCRIPTION
    public PrescriptionResponse createPrescription(
            String doctorEmail,
            PrescriptionRequest request) {

        Doctor doctor = doctorRepository.findByEmail(doctorEmail)
                .orElseThrow(() ->
                        new RuntimeException("Doctor not found.")
                );

        Patient patient = patientRepository
                .findById(request.getPatientId())
                .orElseThrow(() ->
                        new RuntimeException("Patient not found.")
                );

        if (request.getPrescriptionDate() != null &&
                request.getPrescriptionDate().isAfter(LocalDate.now())) {
            throw new RuntimeException(
                    "Prescription date cannot be in the future."
            );
        }

        if (request.getFollowUpDate() != null &&
                request.getPrescriptionDate() != null &&
                request.getFollowUpDate()
                        .isBefore(request.getPrescriptionDate())) {
            throw new RuntimeException(
                    "Follow-up date cannot be before prescription date."
            );
        }

        Prescription prescription = new Prescription();

        prescription.setDoctor(doctor);
        prescription.setPatient(patient);
        prescription.setMedicines(request.getMedicines());
        prescription.setInstructions(request.getInstructions());
        prescription.setPrescriptionDate(request.getPrescriptionDate());
        prescription.setFollowUpDate(request.getFollowUpDate());

        Prescription savedPrescription =
                prescriptionRepository.save(prescription);

        return convertToResponse(savedPrescription);
    }

    // PATIENT VIEWS THEIR PRESCRIPTIONS
    @Transactional(readOnly = true)
    public List<PrescriptionResponse> getPatientPrescriptions(
            String patientEmail) {

        Patient patient = patientRepository.findByEmail(patientEmail)
                .orElseThrow(() ->
                        new RuntimeException("Patient not found.")
                );

        return prescriptionRepository
                .findByPatientIdOrderByCreatedAtDesc(patient.getId())
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    // DOCTOR VIEWS PRESCRIPTIONS THEY ISSUED
    @Transactional(readOnly = true)
    public List<PrescriptionResponse> getDoctorPrescriptions(
            String doctorEmail) {

        Doctor doctor = doctorRepository.findByEmail(doctorEmail)
                .orElseThrow(() ->
                        new RuntimeException("Doctor not found.")
                );

        return prescriptionRepository
                .findByDoctorIdOrderByCreatedAtDesc(doctor.getId())
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    // ADMIN VIEWS ALL PRESCRIPTIONS
@Transactional(readOnly = true)
public List<PrescriptionResponse> getAllPrescriptions() {

    return prescriptionRepository.findAll()
            .stream()
            .map(this::convertToResponse)
            .toList();
}

    // PATIENT VIEWS A PARTICULAR PRESCRIPTION
    @Transactional(readOnly = true)
    public PrescriptionResponse getPatientPrescription(
            Long prescriptionId,
            String patientEmail) {

        Patient patient = patientRepository.findByEmail(patientEmail)
                .orElseThrow(() ->
                        new RuntimeException("Patient not found.")
                );

        Prescription prescription = prescriptionRepository
                .findByIdAndPatientId(
                        prescriptionId,
                        patient.getId()
                )
                .orElseThrow(() ->
                        new RuntimeException("Prescription not found.")
                );

        return convertToResponse(prescription);
    }

    // DOCTOR VIEWS A PARTICULAR PRESCRIPTION THEY ISSUED
    @Transactional(readOnly = true)
    public PrescriptionResponse getDoctorPrescription(
            Long prescriptionId,
            String doctorEmail) {

        Doctor doctor = doctorRepository.findByEmail(doctorEmail)
                .orElseThrow(() ->
                        new RuntimeException("Doctor not found.")
                );

        Prescription prescription = prescriptionRepository
                .findByIdAndDoctorId(
                        prescriptionId,
                        doctor.getId()
                )
                .orElseThrow(() ->
                        new RuntimeException("Prescription not found.")
                );

        return convertToResponse(prescription);
    }

    // CONVERT ENTITY TO RESPONSE DTO
    private PrescriptionResponse convertToResponse(
            Prescription prescription) {

        return new PrescriptionResponse(
                prescription.getId(),
                prescription.getPatient().getId(),
                prescription.getPatient().getFullName(),
                prescription.getDoctor().getId(),
                prescription.getDoctor().getFullName(),
                prescription.getMedicines(),
                prescription.getInstructions(),
                prescription.getPrescriptionDate(),
                prescription.getFollowUpDate(),
                prescription.getCreatedAt()
        );
    }
}
