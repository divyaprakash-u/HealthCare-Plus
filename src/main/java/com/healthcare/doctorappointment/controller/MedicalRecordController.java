
package com.healthcare.doctorappointment.controller;

import com.healthcare.doctorappointment.dto.MedicalRecordResponse;
import com.healthcare.doctorappointment.service.MedicalRecordService;

import jakarta.servlet.http.HttpServletRequest;

import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/medical-records")
public class MedicalRecordController {

    private final MedicalRecordService medicalRecordService;

    public MedicalRecordController(
            MedicalRecordService medicalRecordService) {
        this.medicalRecordService = medicalRecordService;
    }

    // UPLOAD MEDICAL RECORD
    @PostMapping("/upload")
    public ResponseEntity<MedicalRecordResponse> uploadRecord(
            HttpServletRequest request,
            @RequestParam String recordTitle,
            @RequestParam(required = false) String recordType,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate recordDate,
            @RequestParam(required = false) String description,
            @RequestParam("file") MultipartFile file)
            throws IOException {

        String email = getAuthenticatedPatientEmail(request);

        MedicalRecordResponse response =
                medicalRecordService.uploadRecord(
                        email,
                        recordTitle,
                        recordType,
                        recordDate,
                        description,
                        file
                );

        return ResponseEntity.ok(response);
    }

    // VIEW PATIENT MEDICAL RECORDS
    @GetMapping("/my-records")
    public ResponseEntity<List<MedicalRecordResponse>> getMyRecords(
            HttpServletRequest request) {

        String email = getAuthenticatedPatientEmail(request);

        return ResponseEntity.ok(
                medicalRecordService.getPatientRecords(email)
        );
    }

    // DOWNLOAD MEDICAL RECORD
    @GetMapping("/download/{recordId}")
    public ResponseEntity<Resource> downloadRecord(
            @PathVariable Long recordId,
            HttpServletRequest request) throws IOException {

        String email = getAuthenticatedPatientEmail(request);

        Resource resource =
                medicalRecordService.downloadRecord(recordId, email);

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" +
                                resource.getFilename() + "\""
                )
                .body(resource);
    }

    // DELETE MEDICAL RECORD
    @DeleteMapping("/{recordId}")
    public ResponseEntity<String> deleteRecord(
            @PathVariable Long recordId,
            HttpServletRequest request) throws IOException {

        String email = getAuthenticatedPatientEmail(request);

        return ResponseEntity.ok(
                medicalRecordService.deleteRecord(recordId, email)
        );
    }

    // GET AUTHENTICATED PATIENT EMAIL
    // GET AUTHENTICATED PATIENT EMAIL
private String getAuthenticatedPatientEmail(
        HttpServletRequest request) {

    java.security.Principal principal = request.getUserPrincipal();

    if (principal == null ||
            !principal.getName().startsWith("PATIENT:")) {

        throw new RuntimeException(
                "Patient authentication required."
        );
    }

    return principal.getName().substring("PATIENT:".length());
}
}
