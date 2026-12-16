
document.addEventListener("DOMContentLoaded", function () {

    console.log("Book Appointment JavaScript Loaded Successfully!");

    const confirmButton = document.getElementById("confirm-appointment-btn");


// LOAD DOCTORS INTO THE DROPDOWN
const doctorDropdown = document.getElementById("appointment-doctor");

async function loadDoctors() {

    try {
        const response = await fetch("/api/doctors");

        if (!response.ok) {
            throw new Error("Unable to load doctors");
        }

        const doctors = await response.json();

        doctorDropdown.innerHTML =
            '<option value="">Choose a Doctor</option>';

        doctors.forEach(doctor => {

            const option = document.createElement("option");

            option.value = doctor.id;
            option.textContent =
                doctor.fullName + " - " + doctor.specialization;

            doctorDropdown.appendChild(option);
        });

        // Automatically select the previously chosen doctor
        const savedDoctorId =
            localStorage.getItem("selectedDoctorId");

        if (savedDoctorId) {
            doctorDropdown.value = savedDoctorId;
        }

    } catch (error) {
        console.error("Doctor loading error:", error);
        doctorDropdown.innerHTML =
            '<option value="">Unable to load doctors</option>';
    }
}

loadDoctors();


    // CONFIRM APPOINTMENT
    confirmButton.addEventListener("click", async function () {

        const patientName = document.getElementById("patient-name").value.trim();
        const patientEmail = document.getElementById("patient-email").value.trim();
        const patientPhone = document.getElementById("patient-phone").value.trim();

        const doctorDropdown = document.getElementById("appointment-doctor");

const savedDoctorId = localStorage.getItem("selectedDoctorId");

if (savedDoctorId) {
    doctorDropdown.value = savedDoctorId;
}

const selectedDoctor = doctorDropdown.value;
        const appointmentDate = document.getElementById("appointment-date").value;
        const appointmentTime = document.getElementById("appointment-time").value;
        const time24Hour = new Date(
    "2000-01-01 " + appointmentTime
).toTimeString().slice(0, 5);
        const appointmentType = document.getElementById("appointment-type").value;

        const appointmentReason =
            document.getElementById("appointment-reason").value.trim();

        // PATIENT INFORMATION VALIDATION

        if (patientName === "" || patientEmail === "" || patientPhone === "") {
            alert("Please fill in all patient information fields.");
            return;
        }

        if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(patientEmail)) {
            alert("Please enter a valid email address.");
            return;
        }

        if (!/^[0-9]{10}$/.test(patientPhone)) {
            alert("Please enter a valid 10-digit phone number.");
            return;
        }

        // APPOINTMENT VALIDATION

        if (selectedDoctor === "") {
            alert("Please select a doctor.");
            return;
        }

        if (appointmentDate === "") {
            alert("Please select an appointment date.");
            return;
        }

        const today = new Date();
        today.setHours(0, 0, 0, 0);

        const selectedDate = new Date(appointmentDate + "T00:00:00");

        if (selectedDate <= today) {
    alert("Please select a future date.");
    return;
}

        if (appointmentTime === "") {
            alert("Please select an appointment time.");
            return;
        }

        if (appointmentType === "") {
            alert("Please select an appointment type.");
            return;
        }

        // SEND APPOINTMENT TO SPRING BOOT BACKEND

        try {

            confirmButton.disabled = true;
            confirmButton.textContent = "Booking...";

            const response = await fetch("/api/appointments/book", {
                method: "POST",
                headers: {
                    "Content-Type": "application/json"
                },
                body: JSON.stringify({
    doctorId: Number(selectedDoctor),
    appointmentDate,
    appointmentTime: time24Hour,
    reason: appointmentReason
})
            });

            const result = await response.json().catch(() => null);

            if (!response.ok) {
                const errorMessage = typeof result === "string"
                    ? result
                    : result?.message || "Appointment booking failed.";

                throw new Error(errorMessage);
            }

            // DISPLAY BOOKING CONFIRMATION

            const confirmationSection =
                document.getElementById("appointment-confirmation");

            const confirmationDetails =
                document.getElementById("confirmation-details");

            const bookingReference = "HC-" + result.appointmentId;

            confirmationDetails.innerHTML = `
                <p><strong>Booking Reference:</strong> ${bookingReference}</p>
                <p><strong>Patient Name:</strong> ${patientName}</p>
                <p><strong>Email:</strong> ${patientEmail}</p>
                <p><strong>Phone:</strong> ${patientPhone}</p>
                <p><strong>Doctor:</strong> ${result.doctorName}</p>
                <p><strong>Specialization:</strong> ${result.specialization}</p>
                <p><strong>Hospital:</strong> ${result.hospitalName || "Not available"}</p>
                <p><strong>Consultation Fee:</strong> ₹${Number(result.consultationFee || 0).toFixed(2)}</p>
                <p><strong>Date:</strong> ${appointmentDate}</p>
                <p><strong>Time:</strong> ${appointmentTime}</p>
                <p><strong>Appointment Type:</strong> ${appointmentType}</p>
                <p><strong>Reason:</strong> ${appointmentReason || "Not provided"}</p>
                <p><strong>Status:</strong> ${result.status}</p>
            `;

            confirmationSection.style.display = "block";

            document.querySelector(".appointment-form-container").style.display = "none";

            confirmationSection.scrollIntoView({
                behavior: "smooth"
            });

        } catch (error) {

            alert(error.message);

        } finally {

            confirmButton.disabled = false;
            confirmButton.textContent = "Confirm Appointment";

        }

    });

    // BOOK ANOTHER APPOINTMENT

    const bookAnotherButton =
        document.getElementById("book-another-appointment-btn");

    bookAnotherButton.addEventListener("click", function () {

        document.querySelector(".appointment-form-container").style.display = "block";

        document.querySelector(".appointment-form-container")
            .querySelectorAll("input, select, textarea")
            .forEach(function (field) {
                field.value = "";
            });

        document.getElementById("appointment-confirmation").style.display = "none";

        document.querySelector(".appointment-form-container").scrollIntoView({
            behavior: "smooth"
        });

    });

    // PRINT APPOINTMENT

    const printAppointmentButton =
        document.getElementById("print-appointment-btn");

    printAppointmentButton.addEventListener("click", function () {

        window.print();

    });

});
