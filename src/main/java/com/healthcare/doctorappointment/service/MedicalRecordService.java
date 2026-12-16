
package com.healthcare.doctorappointment.service;

import com.healthcare.doctorappointment.dto.MedicalRecordResponse;
import com.healthcare.doctorappointment.entity.MedicalRecord;
import com.healthcare.doctorappointment.entity.Patient;
import com.healthcare.doctorappointment.repository.MedicalRecordRepository;
import com.healthcare.doctorappointment.repository.PatientRepository;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
public class MedicalRecordService {

    private final MedicalRecordRepository medicalRecordRepository;
    private final PatientRepository patientRepository;
    private final Path uploadDirectory;

    private static final Set<String> ALLOWED_TYPES = Set.of(
            "application/pdf",
            "image/jpeg",
            "image/png"
    );

    private static final long MAX_FILE_SIZE = 10 * 1024 * 1024;

    public MedicalRecordService(
            MedicalRecordRepository medicalRecordRepository,
            PatientRepository patientRepository,
            @Value("${app.upload.dir:uploads}") String uploadDir) {

        this.medicalRecordRepository = medicalRecordRepository;
        this.patientRepository = patientRepository;
        this.uploadDirectory = Paths.get(uploadDir)
                .toAbsolutePath().normalize();
    }

    // UPLOAD MEDICAL RECORD
    public MedicalRecordResponse uploadRecord(
            String email,
            String recordTitle,
            String recordType,
            LocalDate recordDate,
            String description,
            MultipartFile file) throws IOException {

        if (file == null || file.isEmpty()) {
            throw new RuntimeException("Please select a file.");
        }

        if (file.getSize() > MAX_FILE_SIZE) {
            throw new RuntimeException("File size must not exceed 10 MB.");
        }

        if (!ALLOWED_TYPES.contains(file.getContentType())) {
            throw new RuntimeException(
                    "Only PDF, JPG, JPEG and PNG files are allowed."
            );
        }

        Patient patient = patientRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("Patient not found.")
                );

        Files.createDirectories(uploadDirectory);

        String originalFileName = Paths.get(file.getOriginalFilename())
                .getFileName().toString();

        String storedFileName = UUID.randomUUID() + "_" + originalFileName;

        Path targetPath = uploadDirectory.resolve(storedFileName)
                .normalize();

        if (!targetPath.startsWith(uploadDirectory)) {
            throw new RuntimeException("Invalid file path.");
        }

        Files.copy(
                file.getInputStream(),
                targetPath,
                StandardCopyOption.REPLACE_EXISTING
        );

        MedicalRecord record = new MedicalRecord();

        record.setPatient(patient);
        record.setRecordTitle(recordTitle);
        record.setRecordType(recordType);
        record.setRecordDate(recordDate);
        record.setDescription(description);
        record.setFileName(originalFileName);
        record.setFilePath(storedFileName);

        try {
            MedicalRecord savedRecord =
                    medicalRecordRepository.save(record);

            return convertToResponse(savedRecord);

        } catch (RuntimeException exception) {
            Files.deleteIfExists(targetPath);
            throw exception;
        }
    }

    // GET PATIENT MEDICAL RECORDS
    @Transactional(readOnly = true)
    public List<MedicalRecordResponse> getPatientRecords(String email) {

        Patient patient = patientRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("Patient not found.")
                );

        return medicalRecordRepository
                .findByPatientIdOrderByUploadedAtDesc(patient.getId())
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    // GET ALL MEDICAL RECORDS FOR ADMIN
@Transactional(readOnly = true)
public List<MedicalRecordResponse> getAllMedicalRecords() {

    return medicalRecordRepository.findAll()
            .stream()
            .map(this::convertToResponse)
            .toList();
}

    // DOWNLOAD MEDICAL RECORD
    @Transactional(readOnly = true)
    public Resource downloadRecord(Long recordId, String email)
            throws IOException {

        Patient patient = patientRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("Patient not found.")
                );

        MedicalRecord record = medicalRecordRepository
                .findByIdAndPatientId(recordId, patient.getId())
                .orElseThrow(() ->
                        new RuntimeException("Medical record not found.")
                );

        Path filePath = uploadDirectory.resolve(record.getFilePath())
                .normalize();

        if (!filePath.startsWith(uploadDirectory)) {
            throw new RuntimeException("Invalid file path.");
        }

        Resource resource = new UrlResource(filePath.toUri());

        if (!resource.exists() || !resource.isReadable()) {
            throw new RuntimeException("File not found.");
        }

        return resource;
    }

    // DELETE MEDICAL RECORD
    @Transactional
    public String deleteRecord(Long recordId, String email)
            throws IOException {

        Patient patient = patientRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("Patient not found.")
                );

        MedicalRecord record = medicalRecordRepository
                .findByIdAndPatientId(recordId, patient.getId())
                .orElseThrow(() ->
                        new RuntimeException("Medical record not found.")
                );

        Path filePath = uploadDirectory.resolve(record.getFilePath())
                .normalize();

        if (!filePath.startsWith(uploadDirectory)) {
            throw new RuntimeException("Invalid file path.");
        }

        Files.deleteIfExists(filePath);

        medicalRecordRepository.delete(record);

        return "Medical record deleted successfully.";
    }

    // CONVERT ENTITY TO RESPONSE DTO
    private MedicalRecordResponse convertToResponse(
            MedicalRecord record) {

        return new MedicalRecordResponse(
                record.getId(),
                record.getPatient().getId(),
                record.getPatient().getFullName(),
                record.getRecordTitle(),
                record.getRecordType(),
                record.getRecordDate(),
                record.getDescription(),
                record.getFileName(),
                record.getUploadedAt()
        );
    }
}
