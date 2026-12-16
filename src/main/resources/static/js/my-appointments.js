
document.addEventListener("DOMContentLoaded", function () {

    // APPOINTMENT LIST CONTAINERS
    const upcomingList = document.getElementById("upcoming-appointments-list");
    const completedList = document.getElementById("completed-appointments-list");
    const cancelledList = document.getElementById("cancelled-appointments-list");

    // SUMMARY COUNTS
    const upcomingCount = document.getElementById("upcoming-count");
    const completedCount = document.getElementById("completed-count");
    const cancelledCount = document.getElementById("cancelled-count");

    // FORMAT PRICE
    function formatPrice(amount) {
        return "₹" + Number(amount || 0).toFixed(2);
    }

    // PREVENT HTML INJECTION
    function escapeHTML(value) {
        return String(value ?? "").replace(/[&<>"']/g, function (char) {
            return {
                "&": "&amp;",
                "<": "&lt;",
                ">": "&gt;",
                '"': "&quot;",
                "'": "&#39;"
            }[char];
        });
    }

    // FORMAT DATE
    function formatDate(date) {
        if (!date) return "Not available";

        const parts = String(date).split("-");

        if (parts.length !== 3) return date;

        return parts[2] + "-" + parts[1] + "-" + parts[0];
    }

    // DISPLAY SELECTED SERVICES
    function displayServices(services) {

        if (!services || services.length === 0) {
            return "<p>No additional services selected.</p>";
        }

        return `
            <div class="selected-services">
                <h4>Selected Hospital Services</h4>
                ${services.map(service => `
                    <p>
                        <strong>${escapeHTML(service.serviceName)}:</strong>
                        ${formatPrice(service.price)}
                    </p>
                `).join("")}
            </div>
        `;
    }

    // CREATE APPOINTMENT CARD
    function createAppointmentCard(appointment) {

        const status = String(appointment.status || "").toUpperCase();

        const isUpcoming = status === "PENDING" || status === "CONFIRMED";

        return `
            <div class="patient-appointment-card">

                <div class="appointment-card-header">
                    <h3>${escapeHTML(appointment.doctorName)}</h3>
                    <span class="appointment-status">
                        ${escapeHTML(appointment.status)}
                    </span>
                </div>

                <p>
                    <strong>Specialization:</strong>
                    ${escapeHTML(appointment.specialization)}
                </p>

                <p>
                    <strong>Hospital:</strong>
                    ${escapeHTML(appointment.hospitalName || "Not available")}
                </p>

                <p>
                    <strong>Date:</strong>
                    ${formatDate(appointment.appointmentDate)}
                </p>

                <p>
                    <strong>Time:</strong>
                    ${escapeHTML(appointment.appointmentTime)}
                </p>

                <hr>

                <div class="appointment-fee-details">

                    <h4>Consultation & Service Charges</h4>

                    <p>
                        <strong>Consultation Fee:</strong>
                        ${formatPrice(appointment.consultationFee)}
                    </p>

                    ${displayServices(appointment.selectedServices)}

                    <p>
                        <strong>Additional Service Charges:</strong>
                        ${formatPrice(appointment.estimatedAdditionalCharges)}
                    </p>

                    <p>
                        <strong>Estimated Total Amount:</strong>
                        ${formatPrice(appointment.estimatedTotalAmount)}
                    </p>

                </div>

                <div class="appointment-card-actions">

                    <button type="button" class="view-appointment-btn">
                        View Details
                    </button>

                    ${isUpcoming ? `
                        <button type="button" class="cancel-appointment-btn">
                            Cancel Appointment
                        </button>

                        <button type="button" class="reschedule-appointment-btn">
                            Reschedule
                        </button>
                    ` : ""}

                </div>

            </div>
        `;
    }

    // LOAD APPOINTMENTS FROM SPRING BOOT
    async function loadAppointments() {

        try {

            const response = await fetch("/api/appointments/my-appointments");

            if (!response.ok) {
                throw new Error("Unable to load appointments. Status: " + response.status);
            }

            const appointments = await response.json();

            const upcoming = [];
            const completed = [];
            const cancelled = [];

            appointments.forEach(function (appointment) {

                const status = String(appointment.status || "").toUpperCase();

                if (status === "COMPLETED") {
                    completed.push(appointment);
                } else if (status === "CANCELLED") {
                    cancelled.push(appointment);
                } else {
                    upcoming.push(appointment);
                }

            });

            // DISPLAY APPOINTMENT CARDS
            upcomingList.innerHTML = upcoming.length
                ? upcoming.map(createAppointmentCard).join("")
                : "<p>No upcoming appointments.</p>";

            completedList.innerHTML = completed.length
                ? completed.map(createAppointmentCard).join("")
                : "<p>No completed appointments.</p>";

            cancelledList.innerHTML = cancelled.length
                ? cancelled.map(createAppointmentCard).join("")
                : "<p>No cancelled appointments.</p>";

            // UPDATE SUMMARY COUNTS
            upcomingCount.textContent = upcoming.length;
            completedCount.textContent = completed.length;
            cancelledCount.textContent = cancelled.length;

        } catch (error) {

            console.error("Appointment loading error:", error);

            upcomingList.innerHTML =
                "<p>Unable to load appointments. Please try again later.</p>";

        }
    }

    // VIEW APPOINTMENT DETAILS
    document.addEventListener("click", function (event) {

        const viewButton = event.target.closest(".view-appointment-btn");

        if (viewButton) {

            const appointmentCard =
                viewButton.closest(".patient-appointment-card");

            alert(appointmentCard.innerText);

        }

    });

    // CANCEL BUTTON - FRONTEND DEMONSTRATION ONLY
    document.addEventListener("click", function (event) {

        const cancelButton = event.target.closest(".cancel-appointment-btn");

        if (!cancelButton) return;

        const confirmCancel = confirm(
            "Are you sure you want to cancel this appointment?"
        );

        if (confirmCancel) {
            alert("Backend cancellation integration is not connected yet.");
        }

    });

    // RESCHEDULE BUTTON - FRONTEND DEMONSTRATION ONLY
    document.addEventListener("click", function (event) {

        const rescheduleButton =
            event.target.closest(".reschedule-appointment-btn");

        if (!rescheduleButton) return;

        alert("Backend rescheduling integration is not connected yet.");

    });

    // START LOADING
    loadAppointments();

});
