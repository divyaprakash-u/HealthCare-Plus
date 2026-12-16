
package com.healthcare.doctorappointment.service;

import com.healthcare.doctorappointment.dto.MedicineReminderRequest;
import com.healthcare.doctorappointment.dto.MedicineReminderResponse;

import com.healthcare.doctorappointment.entity.MedicineReminder;
import com.healthcare.doctorappointment.entity.Patient;

import com.healthcare.doctorappointment.repository.MedicineReminderRepository;
import com.healthcare.doctorappointment.repository.PatientRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class MedicineReminderService {

    private final MedicineReminderRepository reminderRepository;
    private final PatientRepository patientRepository;

    public MedicineReminderService(
            MedicineReminderRepository reminderRepository,
            PatientRepository patientRepository) {

        this.reminderRepository = reminderRepository;
        this.patientRepository = patientRepository;
    }

    // ADD MEDICINE REMINDER
    public MedicineReminderResponse addReminder(
            String email,
            MedicineReminderRequest request) {

        Patient patient = patientRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("Patient not found."));

        MedicineReminder reminder = new MedicineReminder();

        reminder.setPatient(patient);
        updateReminderDetails(reminder, request);
        reminder.setTaken(false);

        MedicineReminder savedReminder =
                reminderRepository.save(reminder);

        return convertToResponse(savedReminder);
    }

    // GET ALL PATIENT REMINDERS
    @Transactional(readOnly = true)
    public List<MedicineReminderResponse> getPatientReminders(
            String email) {

        Patient patient = patientRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("Patient not found."));

        return reminderRepository
                .findByPatientIdOrderByReminderDateAscReminderTimeAsc(
                        patient.getId())
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    // ADMIN VIEWS ALL MEDICINE REMINDERS
@Transactional(readOnly = true)
public List<MedicineReminderResponse> getAllReminders() {

    return reminderRepository.findAll()
            .stream()
            .map(this::convertToResponse)
            .toList();
}

    // MARK REMINDER AS TAKEN
    @Transactional
    public MedicineReminderResponse markAsTaken(
            Long reminderId,
            String email) {

        MedicineReminder reminder =
                getOwnedReminder(reminderId, email);

        reminder.setTaken(true);

        return convertToResponse(
                reminderRepository.save(reminder));
    }

    // UPDATE REMINDER
    @Transactional
    public MedicineReminderResponse updateReminder(
            Long reminderId,
            String email,
            MedicineReminderRequest request) {

        MedicineReminder reminder =
                getOwnedReminder(reminderId, email);

        updateReminderDetails(reminder, request);

        return convertToResponse(
                reminderRepository.save(reminder));
    }

    // DELETE REMINDER
    @Transactional
    public void deleteReminder(
            Long reminderId,
            String email) {

        MedicineReminder reminder =
                getOwnedReminder(reminderId, email);

        reminderRepository.delete(reminder);
    }

    // FIND REMINDER BELONGING TO PATIENT
    private MedicineReminder getOwnedReminder(
            Long reminderId,
            String email) {

        Patient patient = patientRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("Patient not found."));

        return reminderRepository
                .findByIdAndPatientId(
                        reminderId, patient.getId())
                .orElseThrow(() ->
                        new RuntimeException(
                                "Medicine reminder not found."));
    }

    // UPDATE REMINDER DETAILS
    private void updateReminderDetails(
            MedicineReminder reminder,
            MedicineReminderRequest request) {

        reminder.setMedicineName(request.getMedicineName());
        reminder.setDosage(request.getDosage());
        reminder.setReminderDate(request.getReminderDate());
        reminder.setReminderTime(request.getReminderTime());
        reminder.setInstructions(request.getInstructions());
    }

    // CONVERT ENTITY TO RESPONSE DTO
    private MedicineReminderResponse convertToResponse(
            MedicineReminder reminder) {

        return new MedicineReminderResponse(
                reminder.getId(),
                reminder.getPatient().getId(),
                reminder.getMedicineName(),
                reminder.getDosage(),
                reminder.getReminderDate(),
                reminder.getReminderTime(),
                reminder.getInstructions(),
                reminder.isTaken(),
                reminder.getCreatedAt()
        );
    }
}
