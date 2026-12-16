
package com.healthcare.doctorappointment.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class MedicalRecordResponse {

    private Long id;
    private Long patientId;
    private String patientName;
    private String recordTitle;
    private String recordType;
    private LocalDate recordDate;
    private String description;
    private String fileName;
    private LocalDateTime uploadedAt;

    public MedicalRecordResponse(
            Long id,
            Long patientId,
            String patientName,
            String recordTitle,
            String recordType,
            LocalDate recordDate,
            String description,
            String fileName,
            LocalDateTime uploadedAt) {

        this.id = id;
        this.patientId = patientId;
        this.patientName = patientName;
        this.recordTitle = recordTitle;
        this.recordType = recordType;
        this.recordDate = recordDate;
        this.description = description;
        this.fileName = fileName;
        this.uploadedAt = uploadedAt;
    }

    public Long getId() {
        return id;
    }

    public Long getPatientId() {
        return patientId;
    }

    public String getPatientName() {
        return patientName;
    }

    public String getRecordTitle() {
        return recordTitle;
    }

    public String getRecordType() {
        return recordType;
    }

    public LocalDate getRecordDate() {
        return recordDate;
    }

    public String getDescription() {
        return description;
    }

    public String getFileName() {
        return fileName;
    }

    public LocalDateTime getUploadedAt() {
        return uploadedAt;
    }
}
