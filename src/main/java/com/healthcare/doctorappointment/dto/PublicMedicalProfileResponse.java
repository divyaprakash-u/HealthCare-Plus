package com.healthcare.doctorappointment.dto;

import java.time.LocalDate;

public class PublicMedicalProfileResponse {

    private String fullName;
    private String email;
    private String phoneNumber;
    private LocalDate dateOfBirth;
    private String gender;
    private String bloodGroup;
    private String allergies;
    private String medicalConditions;
    private String currentMedications;
    private String emergencyContactName;
    private String emergencyContactNumber;
    private String additionalInformation;

    public PublicMedicalProfileResponse() {
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public LocalDate getDateOfBirth() {
        return dateOfBirth;
    }

    public void setDateOfBirth(LocalDate dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public String getBloodGroup() {
    return bloodGroup;
    }

    public void setBloodGroup(String bloodGroup) {
        this.bloodGroup = bloodGroup;
    }

    public String getAllergies() {
        return allergies;
    }

    public void setAllergies(String allergies) {
        this.allergies = allergies;
    }

    public String getMedicalConditions() {
        return medicalConditions;
    }

    public void setMedicalConditions(String medicalConditions) {
        this.medicalConditions = medicalConditions;
    }

    public String getCurrentMedications() {
        return currentMedications;
    }

    public void setCurrentMedications(String currentMedications) {
        this.currentMedications = currentMedications;
    }

    public String getEmergencyContactName() {
        return emergencyContactName;
    }

    public void setEmergencyContactName(String emergencyContactName) {
        this.emergencyContactName = emergencyContactName;
    }

    public String getEmergencyContactNumber() {
        return emergencyContactNumber;
    }

    public void setEmergencyContactNumber(String emergencyContactNumber) {
        this.emergencyContactNumber = emergencyContactNumber;
    }

    public String getAdditionalInformation() {
        return additionalInformation;
    }

    public void setAdditionalInformation(String additionalInformation) {
        this.additionalInformation = additionalInformation;
    }

    private java.util.List<MedicalRecordInfo> medicalRecords;

public static class MedicalRecordInfo {

    private String recordTitle;
    private String recordType;
    private java.time.LocalDate recordDate;
    private String description;
    private String fileName;

    public String getRecordTitle() {
        return recordTitle;
    }

    public void setRecordTitle(String recordTitle) {
        this.recordTitle = recordTitle;
    }

    public String getRecordType() {
        return recordType;
    }

    public void setRecordType(String recordType) {
        this.recordType = recordType;
    }

    public java.time.LocalDate getRecordDate() {
        return recordDate;
    }

    public void setRecordDate(java.time.LocalDate recordDate) {
        this.recordDate = recordDate;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }
}

public java.util.List<MedicalRecordInfo> getMedicalRecords() {
    return medicalRecords;
}

public void setMedicalRecords(java.util.List<MedicalRecordInfo> medicalRecords) {
    this.medicalRecords = medicalRecords;
}

private java.util.List<MedicineReminderInfo> medicineReminders;

public static class MedicineReminderInfo {

    private String medicineName;
    private String dosage;
    private java.time.LocalDate reminderDate;
    private java.time.LocalTime reminderTime;
    private String instructions;
    private boolean taken;

    public String getMedicineName() {
        return medicineName;
    }

    public void setMedicineName(String medicineName) {
        this.medicineName = medicineName;
    }

    public String getDosage() {
        return dosage;
    }

    public void setDosage(String dosage) {
        this.dosage = dosage;
    }

    public java.time.LocalDate getReminderDate() {
        return reminderDate;
    }

    public void setReminderDate(java.time.LocalDate reminderDate) {
        this.reminderDate = reminderDate;
    }

    public java.time.LocalTime getReminderTime() {
        return reminderTime;
    }

    public void setReminderTime(java.time.LocalTime reminderTime) {
        this.reminderTime = reminderTime;
    }

    public String getInstructions() {
        return instructions;
    }

    public void setInstructions(String instructions) {
        this.instructions = instructions;
    }

    public boolean isTaken() {
        return taken;
    }

    public void setTaken(boolean taken) {
        this.taken = taken;
    }
}

public java.util.List<MedicineReminderInfo> getMedicineReminders() {
    return medicineReminders;
}

public void setMedicineReminders(
        java.util.List<MedicineReminderInfo> medicineReminders) {
    this.medicineReminders = medicineReminders;
}

private java.util.List<PrescriptionInfo> prescriptions;

public static class PrescriptionInfo {

    private String doctorName;
    private String medicines;
    private String instructions;
    private java.time.LocalDate prescriptionDate;
    private java.time.LocalDate followUpDate;

    public String getDoctorName() {
        return doctorName;
    }

    public void setDoctorName(String doctorName) {
        this.doctorName = doctorName;
    }

    public String getMedicines() {
        return medicines;
    }

    public void setMedicines(String medicines) {
        this.medicines = medicines;
    }

    public String getInstructions() {
        return instructions;
    }

    public void setInstructions(String instructions) {
        this.instructions = instructions;
    }

    public java.time.LocalDate getPrescriptionDate() {
        return prescriptionDate;
    }

    public void setPrescriptionDate(java.time.LocalDate prescriptionDate) {
        this.prescriptionDate = prescriptionDate;
    }

    public java.time.LocalDate getFollowUpDate() {
        return followUpDate;
    }

    public void setFollowUpDate(java.time.LocalDate followUpDate) {
        this.followUpDate = followUpDate;
    }
}

public java.util.List<PrescriptionInfo> getPrescriptions() {
    return prescriptions;
}

public void setPrescriptions(
        java.util.List<PrescriptionInfo> prescriptions) {
    this.prescriptions = prescriptions;
}

private java.util.List<AppointmentInfo> appointments;

public static class AppointmentInfo {

    private String doctorName;
    private String hospitalName;
    private java.time.LocalDate appointmentDate;
    private java.time.LocalTime appointmentTime;
    private String reason;
    private String status;

    public String getDoctorName() {
        return doctorName;
    }

    public void setDoctorName(String doctorName) {
        this.doctorName = doctorName;
    }

    public String getHospitalName() {
        return hospitalName;
    }

    public void setHospitalName(String hospitalName) {
        this.hospitalName = hospitalName;
    }

    public java.time.LocalDate getAppointmentDate() {
        return appointmentDate;
    }

    public void setAppointmentDate(java.time.LocalDate appointmentDate) {
        this.appointmentDate = appointmentDate;
    }

    public java.time.LocalTime getAppointmentTime() {
        return appointmentTime;
    }

    public void setAppointmentTime(java.time.LocalTime appointmentTime) {
        this.appointmentTime = appointmentTime;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}

public java.util.List<AppointmentInfo> getAppointments() {
    return appointments;
}

public void setAppointments(
        java.util.List<AppointmentInfo> appointments) {
    this.appointments = appointments;
}
}