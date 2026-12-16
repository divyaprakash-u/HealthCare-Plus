
package com.healthcare.doctorappointment.service;

import com.healthcare.doctorappointment.entity.EmergencyMedicalSummary;
import com.healthcare.doctorappointment.entity.Patient;
import com.healthcare.doctorappointment.repository.EmergencyMedicalSummaryRepository;
import com.healthcare.doctorappointment.repository.PatientRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EmergencyMedicalSummaryService {

    private final EmergencyMedicalSummaryRepository summaryRepository;
    private final PatientRepository patientRepository;

    public EmergencyMedicalSummaryService(
            EmergencyMedicalSummaryRepository summaryRepository,
            PatientRepository patientRepository) {

        this.summaryRepository = summaryRepository;
        this.patientRepository = patientRepository;
    }

    // CREATE OR UPDATE EMERGENCY MEDICAL SUMMARY
    @Transactional
    public EmergencyMedicalSummary saveSummary(
            Long patientId,
            EmergencyMedicalSummary request) {

        Patient patient = patientRepository.findById(patientId)
                .orElseThrow(() ->
                        new RuntimeException("Patient not found."));

        EmergencyMedicalSummary summary =
                summaryRepository.findByPatientId(patientId)
                        .orElse(new EmergencyMedicalSummary());

        summary.setPatient(patient);
        summary.setBloodGroup(request.getBloodGroup());
        summary.setAllergies(request.getAllergies());
        summary.setMedicalConditions(request.getMedicalConditions());
        summary.setCurrentMedications(request.getCurrentMedications());
        summary.setEmergencyContactName(request.getEmergencyContactName());
        summary.setEmergencyContactNumber(request.getEmergencyContactNumber());
        summary.setAdditionalInformation(request.getAdditionalInformation());

        return summaryRepository.save(summary);
    }

    // GET PATIENT EMERGENCY MEDICAL SUMMARY
    @Transactional(readOnly = true)
    public EmergencyMedicalSummary getSummary(Long patientId) {

        return summaryRepository.findByPatientId(patientId)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Emergency medical summary not found."));
    }
}
