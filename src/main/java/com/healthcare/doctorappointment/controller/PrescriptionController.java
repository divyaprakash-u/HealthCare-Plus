
package com.healthcare.doctorappointment.controller;

import com.healthcare.doctorappointment.dto.PrescriptionRequest;
import com.healthcare.doctorappointment.dto.PrescriptionResponse;

import com.healthcare.doctorappointment.service.PrescriptionService;
import com.healthcare.doctorappointment.service.PrescriptionPdfService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/prescriptions")
public class PrescriptionController {

    private final PrescriptionService prescriptionService;
    private final PrescriptionPdfService prescriptionPdfService;

    // CONSTRUCTOR
    public PrescriptionController(
            PrescriptionService prescriptionService,
            PrescriptionPdfService prescriptionPdfService) {

        this.prescriptionService = prescriptionService;
        this.prescriptionPdfService = prescriptionPdfService;
    }

    // DOCTOR CREATES PRESCRIPTION
    @PostMapping
    public ResponseEntity<PrescriptionResponse> createPrescription(
            @Valid @RequestBody PrescriptionRequest request,
            HttpServletRequest httpRequest) {

        String email = getAuthenticatedEmail(
                httpRequest, "DOCTOR:"
        );

        return ResponseEntity.ok(
                prescriptionService.createPrescription(email, request)
        );
    }

    // PATIENT VIEWS THEIR PRESCRIPTIONS
    @GetMapping("/patient/my-prescriptions")
    public ResponseEntity<List<PrescriptionResponse>>
            getPatientPrescriptions(HttpServletRequest request) {

        String email = getAuthenticatedEmail(request, "PATIENT:");

        return ResponseEntity.ok(
                prescriptionService.getPatientPrescriptions(email)
        );
    }

    // DOCTOR VIEWS PRESCRIPTIONS THEY ISSUED
    @GetMapping("/doctor/my-prescriptions")
    public ResponseEntity<List<PrescriptionResponse>>
            getDoctorPrescriptions(HttpServletRequest request) {

        String email = getAuthenticatedEmail(request, "DOCTOR:");

        return ResponseEntity.ok(
                prescriptionService.getDoctorPrescriptions(email)
        );
    }

    // PATIENT VIEWS ONE PRESCRIPTION
    @GetMapping("/patient/{prescriptionId}")
    public ResponseEntity<PrescriptionResponse> getPatientPrescription(
            @PathVariable Long prescriptionId,
            HttpServletRequest request) {

        String email = getAuthenticatedEmail(request, "PATIENT:");

        return ResponseEntity.ok(
                prescriptionService.getPatientPrescription(
                        prescriptionId, email
                )
        );
    }

    // DOCTOR VIEWS ONE PRESCRIPTION
    @GetMapping("/doctor/{prescriptionId}")
    public ResponseEntity<PrescriptionResponse> getDoctorPrescription(
            @PathVariable Long prescriptionId,
            HttpServletRequest request) {

        String email = getAuthenticatedEmail(request, "DOCTOR:");

        return ResponseEntity.ok(
                prescriptionService.getDoctorPrescription(
                        prescriptionId, email
                )
        );
    }

    // PATIENT DOWNLOADS PRESCRIPTION PDF
    @GetMapping("/patient/{prescriptionId}/pdf")
    public ResponseEntity<byte[]> downloadPatientPrescriptionPdf(
            @PathVariable Long prescriptionId,
            HttpServletRequest request) throws IOException {

        String email = getAuthenticatedEmail(request, "PATIENT:");

        PrescriptionResponse prescription =
                prescriptionService.getPatientPrescription(
                        prescriptionId, email
                );

        byte[] pdf = prescriptionPdfService
                .generatePrescriptionPdf(prescription);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=prescription-"
                                + prescriptionId + ".pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdf);
    }

    // DOCTOR DOWNLOADS PRESCRIPTION PDF
    @GetMapping("/doctor/{prescriptionId}/pdf")
    public ResponseEntity<byte[]> downloadDoctorPrescriptionPdf(
            @PathVariable Long prescriptionId,
            HttpServletRequest request) throws IOException {

        String email = getAuthenticatedEmail(request, "DOCTOR:");

        PrescriptionResponse prescription =
                prescriptionService.getDoctorPrescription(
                        prescriptionId, email
                );

        byte[] pdf = prescriptionPdfService
                .generatePrescriptionPdf(prescription);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=prescription-"
                                + prescriptionId + ".pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdf);
    }

    // GET AUTHENTICATED USER EMAIL
    private String getAuthenticatedEmail(
            HttpServletRequest request,
            String requiredPrefix) {

        if (request.getUserPrincipal() == null) {
            throw new RuntimeException("Authentication required.");
        }

        String username = request.getUserPrincipal().getName();

        if (!username.startsWith(requiredPrefix)) {
            throw new RuntimeException(
                    "You are not authorized to access this resource."
            );
        }

        return username.substring(requiredPrefix.length());
    }
}
