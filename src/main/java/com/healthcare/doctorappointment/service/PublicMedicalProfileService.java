
package com.healthcare.doctorappointment.service;

import com.healthcare.doctorappointment.dto.PublicMedicalProfileResponse;
import com.healthcare.doctorappointment.entity.*;
import com.healthcare.doctorappointment.repository.*;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class PublicMedicalProfileService {

    private final PatientRepository patientRepository;
    private final EmergencyMedicalSummaryRepository emergencyRepository;
    private final MedicalRecordRepository medicalRecordRepository;
    private final MedicineReminderRepository reminderRepository;
    private final PrescriptionRepository prescriptionRepository;
    private final AppointmentRepository appointmentRepository;

    public PublicMedicalProfileService(
            PatientRepository patientRepository,
            EmergencyMedicalSummaryRepository emergencyRepository,
            MedicalRecordRepository medicalRecordRepository,
            MedicineReminderRepository reminderRepository,
            PrescriptionRepository prescriptionRepository,
            AppointmentRepository appointmentRepository) {

        this.patientRepository = patientRepository;
        this.emergencyRepository = emergencyRepository;
        this.medicalRecordRepository = medicalRecordRepository;
        this.reminderRepository = reminderRepository;
        this.prescriptionRepository = prescriptionRepository;
        this.appointmentRepository = appointmentRepository;
    }

    @Transactional(readOnly = true)
    public PublicMedicalProfileResponse getMedicalProfile(String qrToken) {

        Patient patient = patientRepository.findByQrToken(qrToken)
                .orElseThrow(() ->
                        new RuntimeException("Patient profile not found"));

        PublicMedicalProfileResponse response =
                new PublicMedicalProfileResponse();

        // 1. PATIENT PERSONAL DETAILS
        response.setFullName(patient.getFullName());
        response.setEmail(patient.getEmail());
        response.setPhoneNumber(patient.getPhoneNumber());
        response.setDateOfBirth(patient.getDateOfBirth());
        response.setGender(patient.getGender());

        Long patientId = patient.getId();

        // 2. EMERGENCY MEDICAL SUMMARY
        emergencyRepository.findByPatientId(patientId)
                .ifPresent(summary -> {
                    response.setBloodGroup(summary.getBloodGroup());
                    response.setAllergies(summary.getAllergies());
                    response.setMedicalConditions(summary.getMedicalConditions());
                    response.setCurrentMedications(summary.getCurrentMedications());
                    response.setEmergencyContactName(summary.getEmergencyContactName());
                    response.setEmergencyContactNumber(summary.getEmergencyContactNumber());
                    response.setAdditionalInformation(summary.getAdditionalInformation());
                });

        // 3. MEDICAL RECORDS
        List<PublicMedicalProfileResponse.MedicalRecordInfo> records =
                medicalRecordRepository
                        .findByPatientIdOrderByUploadedAtDesc(patientId)
                        .stream()
                        .map(record -> {
                            PublicMedicalProfileResponse.MedicalRecordInfo info =
                                    new PublicMedicalProfileResponse.MedicalRecordInfo();

                            info.setRecordTitle(record.getRecordTitle());
                            info.setRecordType(record.getRecordType());
                            info.setRecordDate(record.getRecordDate());
                            info.setDescription(record.getDescription());
                            info.setFileName(record.getFileName());

                            return info;
                        })
                        .collect(Collectors.toList());

        response.setMedicalRecords(records);

        // 4. MEDICINE REMINDERS
        List<PublicMedicalProfileResponse.MedicineReminderInfo> reminders =
                reminderRepository
                        .findByPatientIdOrderByReminderDateAscReminderTimeAsc(patientId)
                        .stream()
                        .map(reminder -> {
                            PublicMedicalProfileResponse.MedicineReminderInfo info =
                                    new PublicMedicalProfileResponse.MedicineReminderInfo();

                            info.setMedicineName(reminder.getMedicineName());
                            info.setDosage(reminder.getDosage());
                            info.setReminderDate(reminder.getReminderDate());
                            info.setReminderTime(reminder.getReminderTime());
                            info.setInstructions(reminder.getInstructions());
                            info.setTaken(reminder.isTaken());

                            return info;
                        })
                        .collect(Collectors.toList());

        response.setMedicineReminders(reminders);

        // 5. DOCTOR PRESCRIPTIONS
        List<PublicMedicalProfileResponse.PrescriptionInfo> prescriptions =
                prescriptionRepository
                        .findByPatientIdOrderByCreatedAtDesc(patientId)
                        .stream()
                        .map(prescription -> {
                            PublicMedicalProfileResponse.PrescriptionInfo info =
                                    new PublicMedicalProfileResponse.PrescriptionInfo();

                            info.setDoctorName(
                                    prescription.getDoctor().getFullName());

                            info.setMedicines(prescription.getMedicines());
                            info.setInstructions(prescription.getInstructions());
                            info.setPrescriptionDate(prescription.getPrescriptionDate());
                            info.setFollowUpDate(prescription.getFollowUpDate());

                            return info;
                        })
                        .collect(Collectors.toList());

        response.setPrescriptions(prescriptions);

        // 6. APPOINTMENT HISTORY
        List<PublicMedicalProfileResponse.AppointmentInfo> appointments =
                appointmentRepository
                        .findByPatientIdOrderByAppointmentDateDesc(patientId)
                        .stream()
                        .map(appointment -> {
                            PublicMedicalProfileResponse.AppointmentInfo info =
                                    new PublicMedicalProfileResponse.AppointmentInfo();

                            Doctor doctor = appointment.getDoctor();

                            info.setDoctorName(doctor.getFullName());

                            if (doctor.getHospital() != null) {
                                info.setHospitalName(
                                        doctor.getHospital().getHospitalName());
                            }

                            info.setAppointmentDate(appointment.getAppointmentDate());
                            info.setAppointmentTime(appointment.getAppointmentTime());
                            info.setReason(appointment.getReason());
                            info.setStatus(appointment.getStatus());

                            return info;
                        })
                        .collect(Collectors.toList());

        response.setAppointments(appointments);

        return response;
    }
}
