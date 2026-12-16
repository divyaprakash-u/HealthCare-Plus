
package com.healthcare.doctorappointment.service;

import com.healthcare.doctorappointment.dto.PatientRegistrationRequest;
import com.healthcare.doctorappointment.dto.PatientLoginRequest;
import com.healthcare.doctorappointment.dto.PatientProfileResponse;
import com.healthcare.doctorappointment.dto.PatientProfileUpdateRequest;
import com.healthcare.doctorappointment.entity.Patient;
import com.healthcare.doctorappointment.repository.PatientRepository;
import com.healthcare.doctorappointment.exception.InvalidCredentialsException;

import org.springframework.stereotype.Service;
import org.springframework.security.crypto.password.PasswordEncoder;

@Service
public class PatientService {

    private final PatientRepository patientRepository;
    private final PasswordEncoder passwordEncoder;

    public PatientService(
            PatientRepository patientRepository,
            PasswordEncoder passwordEncoder) {

        this.patientRepository = patientRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // PATIENT REGISTRATION
    public String registerPatient(PatientRegistrationRequest request) {

        if (patientRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email is already registered.");
        }

        if (!request.getPassword().equals(request.getConfirmPassword())) {
            throw new RuntimeException("Passwords do not match.");
        }

        Patient patient = new Patient();

        patient.setFullName(request.getFullName());
        patient.setEmail(request.getEmail());
        patient.setPhoneNumber(request.getPhoneNumber());
        patient.setDateOfBirth(request.getDateOfBirth());
        patient.setGender(request.getGender());

        patient.setPasswordHash(
                passwordEncoder.encode(request.getPassword())
        );

        // NEW PATIENTS ARE ACTIVE BY DEFAULT
        patient.setActive(true);

        patientRepository.save(patient);

        return "Patient registered successfully!";
    }

    // PATIENT LOGIN
    // PATIENT LOGIN
public String loginPatient(PatientLoginRequest request) {

    Patient patient = patientRepository
            .findByEmail(request.getEmail())
            .orElseThrow(() ->
                    new InvalidCredentialsException(
                            "Invalid email or password."
                    )
            );

    if (!passwordEncoder.matches(
            request.getPassword(),
            patient.getPasswordHash())) {

        throw new InvalidCredentialsException(
                "Invalid email or password."
        );
    }

    if (!patient.isActive()) {
        throw new InvalidCredentialsException(
                "Your account is disabled. Contact the administrator."
        );
    }

    return "Patient login successful!";
}

    // GET PATIENT PROFILE
    public PatientProfileResponse getPatientProfile(String email) {

        Patient patient = patientRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("Patient not found.")
                );

        return new PatientProfileResponse(
                patient.getId(),
                patient.getFullName(),
                patient.getEmail(),
                patient.getPhoneNumber(),
                patient.getDateOfBirth(),
                patient.getGender(),
                patient.getCreatedAt()
        );
    }

    // UPDATE PATIENT PROFILE
    public PatientProfileResponse updatePatientProfile(
            String email,
            PatientProfileUpdateRequest request) {

        Patient patient = patientRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("Patient not found.")
                );

        patient.setFullName(request.getFullName());
        patient.setPhoneNumber(request.getPhoneNumber());
        patient.setDateOfBirth(request.getDateOfBirth());
        patient.setGender(request.getGender());

        Patient updatedPatient = patientRepository.save(patient);

        return new PatientProfileResponse(
                updatedPatient.getId(),
                updatedPatient.getFullName(),
                updatedPatient.getEmail(),
                updatedPatient.getPhoneNumber(),
                updatedPatient.getDateOfBirth(),
                updatedPatient.getGender(),
                updatedPatient.getCreatedAt()
        );
    }
}
