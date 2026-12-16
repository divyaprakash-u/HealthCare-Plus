
document.addEventListener("DOMContentLoaded", function () {

    const params = new URLSearchParams(window.location.search);
    const qrToken = params.get("token");

    const loadingMessage = document.getElementById("loading-message");
    const errorMessage = document.getElementById("error-message");

    if (!qrToken) {
        loadingMessage.hidden = true;
        errorMessage.textContent = "Invalid QR code. Patient token is missing.";
        errorMessage.hidden = false;
        return;
    }

    loadMedicalProfile(qrToken);

    async function loadMedicalProfile(token) {

        try {

            const response = await fetch(
                `/api/public/medical-profile/${encodeURIComponent(token)}`
            );

            if (!response.ok) {
                throw new Error("Patient medical profile not found.");
            }

            const patient = await response.json();

            displayPersonalDetails(patient);
            displayEmergencyDetails(patient);
            displayMedicalRecords(patient.medicalRecords);
            displayMedicineReminders(patient.medicineReminders);
            displayPrescriptions(patient.prescriptions);
            console.log("Appointments received:", patient.appointments);
            displayAppointments(patient.appointments);

            document.getElementById("patient-name").textContent =
                patient.fullName || "Patient";

            loadingMessage.hidden = true;

        } catch (error) {

            loadingMessage.hidden = true;
            errorMessage.textContent =
                "Unable to load medical profile. Please check the QR code.";
            errorMessage.hidden = false;

            console.error(error);
        }
    }

    function addInfo(container, label, value) {

        const item = document.createElement("div");
        item.className = "info-item";

        const heading = document.createElement("strong");
        heading.textContent = label;

        const content = document.createElement("span");
        content.textContent =
            value !== null && value !== undefined && value !== ""
                ? value
                : "Not available";

        item.appendChild(heading);
        item.appendChild(content);
        container.appendChild(item);
    }

    function displayPersonalDetails(patient) {

        const container = document.getElementById("personal-details");
        container.className = "info-grid";

        addInfo(container, "Full Name", patient.fullName);
        addInfo(container, "Email", patient.email);
        addInfo(container, "Phone Number", patient.phoneNumber);
        addInfo(container, "Date of Birth", patient.dateOfBirth);
        addInfo(container, "Gender", patient.gender);
    }

    function displayEmergencyDetails(patient) {

        const container = document.getElementById("emergency-details");
        container.className = "info-grid";

        addInfo(container, "Blood Group", patient.bloodGroup);
        addInfo(container, "Allergies", patient.allergies);
        addInfo(container, "Medical Conditions", patient.medicalConditions);
        addInfo(container, "Current Medications", patient.currentMedications);
        addInfo(container, "Emergency Contact Name", patient.emergencyContactName);
        addInfo(container, "Emergency Contact Number", patient.emergencyContactNumber);
        addInfo(container, "Additional Information", patient.additionalInformation);
    }

    function displayMedicalRecords(records) {

        const container = document.getElementById("medical-records");

        if (!records || records.length === 0) {
            showEmpty(container, "No medical records available.");
            return;
        }

        records.forEach(record => {

            const card = createCard(record.recordTitle || "Medical Record");

            addParagraph(card, "Type", record.recordType);
            addParagraph(card, "Date", record.recordDate);
            addParagraph(card, "Description", record.description);
            addParagraph(card, "File Name", record.fileName);

            container.appendChild(card);
        });
    }

    function displayMedicineReminders(reminders) {

        const container = document.getElementById("medicine-reminders");

        if (!reminders || reminders.length === 0) {
            showEmpty(container, "No medicine reminders available.");
            return;
        }

        reminders.forEach(reminder => {

            const card = createCard(reminder.medicineName || "Medicine");

            addParagraph(card, "Dosage", reminder.dosage);
            addParagraph(card, "Date", reminder.reminderDate);
            addParagraph(card, "Time", reminder.reminderTime);
            addParagraph(card, "Instructions", reminder.instructions);
            addParagraph(card, "Status", reminder.taken ? "Taken" : "Not Taken");

            container.appendChild(card);
        });
    }

    function displayPrescriptions(prescriptions) {

        const container = document.getElementById("prescriptions");

        if (!prescriptions || prescriptions.length === 0) {
            showEmpty(container, "No prescriptions available.");
            return;
        }

        prescriptions.forEach(prescription => {

            const card = createCard("Doctor Prescription");

            addParagraph(card, "Doctor", prescription.doctorName);
            addParagraph(card, "Medicines", prescription.medicines);
            addParagraph(card, "Instructions", prescription.instructions);
            addParagraph(card, "Prescription Date", prescription.prescriptionDate);
            addParagraph(card, "Follow-up Date", prescription.followUpDate);

            container.appendChild(card);
        });
    }

    function displayAppointments(appointments) {

        const container = document.getElementById("appointments");

        if (!appointments || appointments.length === 0) {
            showEmpty(container, "No appointment history available.");
            return;
        }

        appointments.forEach(appointment => {

            const card = createCard("Appointment Details");

            addParagraph(card, "Doctor", appointment.doctorName);
            addParagraph(card, "Hospital", appointment.hospitalName);
            addParagraph(card, "Date", appointment.appointmentDate);
            addParagraph(card, "Time", appointment.appointmentTime);
            addParagraph(card, "Reason", appointment.reason);
            addParagraph(card, "Status", appointment.status);

            container.appendChild(card);
        });
    }

    function createCard(title) {

        const card = document.createElement("div");
        card.className = "profile-card";

        const heading = document.createElement("h3");
        heading.textContent = title;

        card.appendChild(heading);

        return card;
    }

    function addParagraph(card, label, value) {

        if (value === null || value === undefined || value === "") {
            return;
        }

        const paragraph = document.createElement("p");
        const strong = document.createElement("strong");

        strong.textContent = label + ": ";

        paragraph.appendChild(strong);
        paragraph.appendChild(document.createTextNode(value));

        card.appendChild(paragraph);
    }

    function showEmpty(container, message) {

        const paragraph = document.createElement("p");
        paragraph.className = "empty-message";
        paragraph.textContent = message;

        container.appendChild(paragraph);
    }

});
