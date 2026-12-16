
package com.healthcare.doctorappointment.service;

import com.healthcare.doctorappointment.entity.Patient;
import com.healthcare.doctorappointment.entity.Doctor;
import com.healthcare.doctorappointment.entity.Admin;

import com.healthcare.doctorappointment.repository.PatientRepository;
import com.healthcare.doctorappointment.repository.DoctorRepository;
import com.healthcare.doctorappointment.repository.AdminRepository;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import org.springframework.stereotype.Service;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;
    private final AdminRepository adminRepository;

    public CustomUserDetailsService(
            PatientRepository patientRepository,
            DoctorRepository doctorRepository,
            AdminRepository adminRepository) {

        this.patientRepository = patientRepository;
        this.doctorRepository = doctorRepository;
        this.adminRepository = adminRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username)
            throws UsernameNotFoundException {

        // PATIENT LOGIN
        if (username.startsWith("PATIENT:")) {

            String email = username.substring(8);

            Patient patient = patientRepository.findByEmail(email)
                    .orElseThrow(() ->
                            new UsernameNotFoundException(
                                    "Patient account not found.")
                    );

            return User.withUsername("PATIENT:" + patient.getEmail())
                    .password(patient.getPasswordHash())
                    .disabled(!patient.isActive())
                    .roles("PATIENT")
                    .build();
        }

        // DOCTOR LOGIN
        if (username.startsWith("DOCTOR:")) {

            String email = username.substring(7);

            Doctor doctor = doctorRepository.findByEmail(email)
                    .orElseThrow(() ->
                            new UsernameNotFoundException(
                                    "Doctor account not found.")
                    );

            return User.withUsername("DOCTOR:" + doctor.getEmail())
                    .password(doctor.getPasswordHash())
                    .disabled(!doctor.isActive())
                    .roles("DOCTOR")
                    .build();
        }

        // ADMIN LOGIN
        if (username.startsWith("ADMIN:")) {

            String email = username.substring(6);

            Admin admin = adminRepository.findByEmail(email)
                    .orElseThrow(() ->
                            new UsernameNotFoundException(
                                    "Admin account not found.")
                    );

            return User.withUsername("ADMIN:" + admin.getEmail())
                    .password(admin.getPasswordHash())
                    .roles("ADMIN")
                    .build();
        }

        throw new UsernameNotFoundException(
                "Invalid account type.");
    }
}
