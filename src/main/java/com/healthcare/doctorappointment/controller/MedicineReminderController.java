
package com.healthcare.doctorappointment.controller;

import com.healthcare.doctorappointment.dto.MedicineReminderRequest;
import com.healthcare.doctorappointment.dto.MedicineReminderResponse;

import com.healthcare.doctorappointment.service.MedicineReminderService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/medicine-reminders")
public class MedicineReminderController {

    private final MedicineReminderService reminderService;

    public MedicineReminderController(
            MedicineReminderService reminderService) {

        this.reminderService = reminderService;
    }

    // ADD MEDICINE REMINDER
    @PostMapping
    public ResponseEntity<MedicineReminderResponse> addReminder(
            @Valid @RequestBody MedicineReminderRequest request,
            HttpServletRequest httpRequest) {

        String email = getPatientEmail(httpRequest);

        return ResponseEntity.ok(
                reminderService.addReminder(email, request)
        );
    }

    // VIEW ALL MEDICINE REMINDERS
    @GetMapping
    public ResponseEntity<List<MedicineReminderResponse>>
            getPatientReminders(HttpServletRequest request) {

        String email = getPatientEmail(request);

        return ResponseEntity.ok(
                reminderService.getPatientReminders(email)
        );
    }

    // MARK MEDICINE AS TAKEN
    @PutMapping("/{reminderId}/taken")
    public ResponseEntity<MedicineReminderResponse> markAsTaken(
            @PathVariable Long reminderId,
            HttpServletRequest request) {

        String email = getPatientEmail(request);

        return ResponseEntity.ok(
                reminderService.markAsTaken(reminderId, email)
        );
    }

    // UPDATE MEDICINE REMINDER
    @PutMapping("/{reminderId}")
    public ResponseEntity<MedicineReminderResponse> updateReminder(
            @PathVariable Long reminderId,
            @Valid @RequestBody MedicineReminderRequest reminderRequest,
            HttpServletRequest request) {

        String email = getPatientEmail(request);

        return ResponseEntity.ok(
                reminderService.updateReminder(
                        reminderId, email, reminderRequest)
        );
    }

    // DELETE MEDICINE REMINDER
    @DeleteMapping("/{reminderId}")
    public ResponseEntity<String> deleteReminder(
            @PathVariable Long reminderId,
            HttpServletRequest request) {

        String email = getPatientEmail(request);

        reminderService.deleteReminder(reminderId, email);

        return ResponseEntity.ok(
                "Medicine reminder deleted successfully."
        );
    }

    // GET AUTHENTICATED PATIENT EMAIL
    private String getPatientEmail(HttpServletRequest request) {

        if (request.getUserPrincipal() == null) {
            throw new RuntimeException("Authentication required.");
        }

        String username = request.getUserPrincipal().getName();

        if (!username.startsWith("PATIENT:")) {
            throw new RuntimeException(
                    "Only patients can access medicine reminders."
            );
        }

        return username.substring("PATIENT:".length());
    }
}
