
package com.healthcare.doctorappointment.service;

import com.healthcare.doctorappointment.dto.DoctorRegistrationRequest;
import com.healthcare.doctorappointment.dto.DoctorLoginRequest;
import com.healthcare.doctorappointment.dto.DoctorLoginResponse;
import com.healthcare.doctorappointment.dto.DoctorResponse;
import com.healthcare.doctorappointment.dto.DoctorProfileUpdateRequest;

import com.healthcare.doctorappointment.entity.Doctor;
import com.healthcare.doctorappointment.entity.Hospital;

import com.healthcare.doctorappointment.repository.DoctorRepository;
import com.healthcare.doctorappointment.repository.HospitalRepository;

import com.healthcare.doctorappointment.exception.InvalidCredentialsException;

import org.springframework.stereotype.Service;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;

@Service
public class DoctorService {

    private final DoctorRepository doctorRepository;
    private final HospitalRepository hospitalRepository;
    private final PasswordEncoder passwordEncoder;

    public DoctorService(
            DoctorRepository doctorRepository,
            HospitalRepository hospitalRepository,
            PasswordEncoder passwordEncoder) {

        this.doctorRepository = doctorRepository;
        this.hospitalRepository = hospitalRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // DOCTOR REGISTRATION
    public String registerDoctor(DoctorRegistrationRequest request) {

        if (doctorRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email is already registered.");
        }

        if (!request.getPassword().equals(request.getConfirmPassword())) {
            throw new RuntimeException("Passwords do not match.");
        }

        if (request.getHospitalId() == null) {
            throw new RuntimeException("Please select a hospital.");
        }

        Hospital hospital = hospitalRepository
                .findById(request.getHospitalId())
                .orElseThrow(() ->
                        new RuntimeException("Selected hospital not found.")
                );

        if (!hospital.isActive()) {
            throw new RuntimeException(
                    "Selected hospital is currently inactive."
            );
        }

        Doctor doctor = new Doctor();

        doctor.setFullName(request.getFullName());
        doctor.setEmail(request.getEmail());
        doctor.setPhoneNumber(request.getPhoneNumber());
        doctor.setSpecialization(request.getSpecialization());
        doctor.setQualification(request.getQualification());

        doctor.setHospital(hospital);

        doctor.setPasswordHash(
                passwordEncoder.encode(request.getPassword())
        );

        // NEW DOCTORS ARE ACTIVE BY DEFAULT
        doctor.setActive(true);

        doctorRepository.save(doctor);

        return "Doctor registered successfully!";
    }

    // DOCTOR LOGIN
    public DoctorLoginResponse loginDoctor(DoctorLoginRequest request) {

        Doctor doctor = doctorRepository
                .findByEmail(request.getEmail())
                .orElseThrow(() ->
                        new InvalidCredentialsException(
                                "Invalid email or password."
                        )
                );

        if (!passwordEncoder.matches(
                request.getPassword(),
                doctor.getPasswordHash())) {

            throw new InvalidCredentialsException(
                    "Invalid email or password."
            );
        }

        if (!doctor.isActive()) {
            throw new InvalidCredentialsException(
                    "Your account is disabled. Contact the administrator."
            );
        }

        return new DoctorLoginResponse(
                "Doctor login successful!",
                doctor.getFullName(),
                doctor.getSpecialization()
        );
    }

    // VIEW ALL DOCTORS
   
// VIEW ALL DOCTORS
public List<DoctorResponse> getAllDoctors() {

    List<Doctor> doctors = doctorRepository.findAll();

    return doctors.stream()
            .map(doctor -> {

                Hospital hospital = doctor.getHospital();

                String hospitalName = null;
                java.math.BigDecimal consultationFee =
                        java.math.BigDecimal.ZERO;

                if (hospital != null) {
                    hospitalName = hospital.getHospitalName();

                    consultationFee =
                            java.math.BigDecimal.valueOf(
                                    hospital.getConsultationFee()
                            );
                }

                return new DoctorResponse(
                        doctor.getId(),
                        doctor.getFullName(),
                        doctor.getEmail(),
                        doctor.getPhoneNumber(),
                        doctor.getSpecialization(),
                        doctor.getQualification(),
                        hospitalName,
                        consultationFee,
                        doctor.getCreatedAt()
                );
            })
            .toList();
}

    // ASSIGN HOSPITAL TO EXISTING DOCTOR
public String assignHospitalToDoctor(Long doctorId, Long hospitalId) {

    // FIND EXISTING DOCTOR
    Doctor doctor = doctorRepository.findById(doctorId)
            .orElseThrow(() ->
                    new RuntimeException("Doctor not found.")
            );

    // FIND SELECTED HOSPITAL
    Hospital hospital = hospitalRepository.findById(hospitalId)
            .orElseThrow(() ->
                    new RuntimeException("Hospital not found.")
            );

    // CHECK HOSPITAL STATUS
    if (!hospital.isActive()) {
        throw new RuntimeException(
                "Cannot assign an inactive hospital."
        );
    }

    // ASSIGN HOSPITAL
    doctor.setHospital(hospital);

    // SAVE UPDATED DOCTOR
    doctorRepository.save(doctor);

    return "Hospital assigned to doctor successfully!";
}

    // UPDATE DOCTOR PROFILE
    public DoctorResponse updateDoctorProfile(
            String email,
            DoctorProfileUpdateRequest request) {

        Doctor doctor = doctorRepository
                .findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("Doctor not found.")
                );

        doctor.setFullName(request.getFullName());
        doctor.setPhoneNumber(request.getPhoneNumber());
        doctor.setSpecialization(request.getSpecialization());
        doctor.setQualification(request.getQualification());

        Doctor updatedDoctor = doctorRepository.save(doctor);

        Hospital hospital = updatedDoctor.getHospital();

String hospitalName = null;
java.math.BigDecimal consultationFee =
        java.math.BigDecimal.ZERO;

if (hospital != null) {
    hospitalName = hospital.getHospitalName();

    consultationFee = java.math.BigDecimal.valueOf(
            hospital.getConsultationFee()
    );
}

return new DoctorResponse(
        updatedDoctor.getId(),
        updatedDoctor.getFullName(),
        updatedDoctor.getEmail(),
        updatedDoctor.getPhoneNumber(),
        updatedDoctor.getSpecialization(),
        updatedDoctor.getQualification(),
        hospitalName,
        consultationFee,
        updatedDoctor.getCreatedAt()
);
    }
}
