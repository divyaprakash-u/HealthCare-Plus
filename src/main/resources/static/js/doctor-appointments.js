
// DOCTOR APPOINTMENT SEARCH AND FILTER

const appointmentSearch = document.getElementById("appointment-search");

const appointmentStatusFilter = document.getElementById("appointment-status-filter");

const appointmentDateFilter = document.getElementById("appointment-date-filter");

const appointmentRows = document.querySelectorAll(".doctor-appointment-data-row");

// FILTER APPOINTMENTS


function filterAppointments() {

    const searchValue = appointmentSearch.value.toLowerCase();

    const selectedStatus = appointmentStatusFilter.value;

    const selectedDate = appointmentDateFilter.value;

    let visibleCount = 0;
    const visibleAppointmentCount =
    document.getElementById("visible-appointment-count");

    appointmentRows.forEach(function(row) {

        const appointmentDetails = row.textContent.toLowerCase();

        const appointmentStatus = row.dataset.status;

        const dateText = row.children[2].textContent.trim();

        const dateMatch = dateText.match(/(\d{1,2})\s+([A-Za-z]{3})\s+(\d{4})/);

        let rowDate = "";

        if (dateMatch) {

            rowDate = dateMatch[3] + "-" +
                getAppointmentMonthNumber(dateMatch[2]) + "-" +
                dateMatch[1].padStart(2, "0");

        }

        const matchesSearch =
            appointmentDetails.includes(searchValue);

        const matchesStatus =
            selectedStatus === "all" ||
            appointmentStatus === selectedStatus;

        const matchesDate =
            selectedDate === "" ||
            rowDate === selectedDate;

        if (matchesSearch && matchesStatus && matchesDate) {

            row.style.display = "grid";

            visibleCount++;

        } else {

            row.style.display = "none";

        }

    });
    visibleAppointmentCount.textContent = visibleCount;

    const noAppointmentsMessage =
        document.getElementById("no-appointments-message");

    noAppointmentsMessage.style.display =
        visibleCount === 0 ? "block" : "none";

}


// CONVERT MONTH NAME INTO NUMBER

function getAppointmentMonthNumber(monthName) {

    const months = {
        Jan: "01",
        Feb: "02",
        Mar: "03",
        Apr: "04",
        May: "05",
        Jun: "06",
        Jul: "07",
        Aug: "08",
        Sep: "09",
        Oct: "10",
        Nov: "11",
        Dec: "12"
    };

    return months[monthName];
}

// EVENT LISTENERS

appointmentSearch.addEventListener("input", filterAppointments);

appointmentStatusFilter.addEventListener("change", filterAppointments);

appointmentDateFilter.addEventListener("change", filterAppointments);

// APPOINTMENT DETAILS POPUP

const appointmentModal = document.getElementById("appointment-modal");

const closeAppointmentModal = document.getElementById("close-appointment-modal");

const appointmentViewButtons = document.querySelectorAll(".appointment-view-btn");

appointmentViewButtons.forEach(function(button) {

    button.addEventListener("click", function() {

        const row = button.closest(".doctor-appointment-data-row");

        const patientName = row.querySelector(".appointment-patient-details h4").textContent;

        const patientId = row.querySelector(".appointment-patient-details p").textContent;

        const appointmentId = row.children[1].textContent;

        const appointmentDate = row.children[2].textContent;

        const appointmentReason = row.children[3].textContent;

        const appointmentStatus = row.children[4].textContent;

        document.getElementById("modal-appointment-patient").textContent = patientName;

        document.getElementById("modal-appointment-patient-id").textContent = patientId;

        document.getElementById("modal-appointment-id").textContent = appointmentId;

        document.getElementById("modal-appointment-date").textContent = appointmentDate;

        document.getElementById("modal-appointment-reason").textContent = appointmentReason;

        document.getElementById("modal-appointment-status").textContent = appointmentStatus;

        appointmentModal.style.display = "flex";

    });

});

closeAppointmentModal.addEventListener("click", function() {

    appointmentModal.style.display = "none";

});

appointmentModal.addEventListener("click", function(event) {

    if (event.target === appointmentModal) {

        appointmentModal.style.display = "none";

    }

});

// UPDATE APPOINTMENT STATUS POPUP

const updateStatusModal = document.getElementById("update-status-modal");

const closeUpdateStatusModal = document.getElementById("close-update-status-modal");

const updateStatusButtons = document.querySelectorAll(".appointment-update-btn");

let selectedAppointmentRow = null;

// OPEN UPDATE STATUS POPUP

updateStatusButtons.forEach(function(button) {

    button.addEventListener("click", function() {

        selectedAppointmentRow = button.closest(".doctor-appointment-data-row");

        const patientName = selectedAppointmentRow.querySelector(".appointment-patient-details h4").textContent;

        const appointmentId = selectedAppointmentRow.children[1].textContent;

        const currentStatus = selectedAppointmentRow.dataset.status;

        document.getElementById("update-status-patient").textContent = patientName;

        document.getElementById("update-status-appointment-id").textContent = appointmentId;

        document.getElementById("new-appointment-status").value = currentStatus;

        updateStatusModal.style.display = "flex";

    });

});

// CLOSE UPDATE STATUS POPUP

closeUpdateStatusModal.addEventListener("click", function() {

    updateStatusModal.style.display = "none";

});

updateStatusModal.addEventListener("click", function(event) {

    if (event.target === updateStatusModal) {

        updateStatusModal.style.display = "none";

    }

});

// SAVE UPDATED APPOINTMENT STATUS

const saveAppointmentStatus = document.getElementById("save-appointment-status");

saveAppointmentStatus.addEventListener("click", function() {

    if (selectedAppointmentRow === null) {
        return;
    }

    const newStatus = document.getElementById("new-appointment-status").value;

    // CONFIRM BEFORE CANCELLING

    if (newStatus === "cancelled") {

        const confirmCancellation = confirm(
            "Are you sure you want to cancel this appointment?"
        );

        if (!confirmCancellation) {
            return;
        }

    }


    const statusElement = selectedAppointmentRow.querySelector(".appointment-status");

    selectedAppointmentRow.dataset.status = newStatus;
    updateAppointmentStatistics();

    statusElement.className = "appointment-status status-" + newStatus;

    statusElement.textContent =
        newStatus.charAt(0).toUpperCase() + newStatus.slice(1);

    updateStatusModal.style.display = "none";

    selectedAppointmentRow = null;

    filterAppointments();

    alert("Appointment status updated successfully!");

});

// UPDATE APPOINTMENT STATISTICS

function updateAppointmentStatistics() {

    const allRows = document.querySelectorAll(".doctor-appointment-data-row");

    let upcomingCount = 0;
    let completedCount = 0;
    let cancelledCount = 0;

    allRows.forEach(function(row) {

        const status = row.dataset.status;

        if (status === "upcoming") {
            upcomingCount++;
        }

        else if (status === "completed") {
            completedCount++;
        }

        else if (status === "cancelled") {
            cancelledCount++;
        }

    });

    document.getElementById("total-appointments-count").textContent = allRows.length.toString().padStart(2, "0");

    document.getElementById("upcoming-appointments-count").textContent = upcomingCount.toString().padStart(2, "0");

    document.getElementById("completed-appointments-count").textContent = completedCount.toString().padStart(2, "0");

    document.getElementById("cancelled-appointments-count").textContent = cancelledCount.toString().padStart(2, "0");

}

// INITIAL STATISTICS

updateAppointmentStatistics();

// RESET APPOINTMENT DEMO DATA

const resetAppointmentData = document.getElementById("reset-appointment-data");

resetAppointmentData.addEventListener("click", function() {

    const confirmReset = confirm(
        "Are you sure you want to reset all appointment statuses to their original demo values?"
    );

    if (!confirmReset) {
        return;
    }

    const originalStatuses = [
        "completed",
        "upcoming",
        "upcoming",
        "cancelled"
    ];

    const appointmentRows = document.querySelectorAll(".doctor-appointment-data-row");

    appointmentRows.forEach(function(row, index) {

        const originalStatus = originalStatuses[index];

        row.dataset.status = originalStatus;

        const statusElement = row.querySelector(".appointment-status");

        statusElement.className = "appointment-status status-" + originalStatus;

        statusElement.textContent =
            originalStatus.charAt(0).toUpperCase() + originalStatus.slice(1);

    });

    updateAppointmentStatistics();

    // Clear search and filters

    appointmentSearch.value = "";

    appointmentStatusFilter.value = "all";

    appointmentDateFilter.value = "";

    filterAppointments();

    alert("Appointment demo data has been reset successfully!");

});

// EXPORT APPOINTMENTS AS CSV

const exportAppointmentsButton =
    document.getElementById("export-appointments-btn");

exportAppointmentsButton.addEventListener("click", function() {

    const visibleRows = Array.from(appointmentRows).filter(function(row) {
        return row.style.display !== "none";
    });

    if (visibleRows.length === 0) {
        alert("No appointments available to export!");
        return;
    }

    let csvContent = "Patient Name,Patient ID,Appointment ID,Date & Time,Reason,Status\n";

    visibleRows.forEach(function(row) {

        const patientName =
            row.querySelector(".appointment-patient-details h4").textContent.trim();

        const patientId = row.children[0].textContent.trim();
        const appointmentId = row.children[1].textContent.trim();
        const dateTime = row.children[2].textContent.trim().replace(/\s+/g, " ");
        const reason = row.children[3].textContent.trim();
        const status = row.dataset.status;

        const values = [
            patientName,
            patientId,
            appointmentId,
            dateTime,
            reason,
            status
        ];

        const csvRow = values.map(function(value) {
            return '"' + value.replace(/"/g, '""') + '"';
        }).join(",");

        csvContent += csvRow + "\n";

    });

    const blob = new Blob([csvContent], {
        type: "text/csv;charset=utf-8;"
    });

    const downloadLink = document.createElement("a");

    const fileURL = URL.createObjectURL(blob);

    downloadLink.href = fileURL;
    downloadLink.download = "HealthCare_Appointments.csv";

    downloadLink.click();

    URL.revokeObjectURL(fileURL);

    alert("Appointments exported successfully!");

});

// PRINT VISIBLE APPOINTMENTS

const printAppointmentsButton =
    document.getElementById("print-appointments-btn");

printAppointmentsButton.addEventListener("click", function() {

    const visibleRows = Array.from(appointmentRows).filter(function(row) {
        return row.style.display !== "none";
    });

    if (visibleRows.length === 0) {
        alert("No appointments available to print!");
        return;
    }

    const printWindow = window.open("", "_blank");

    if (!printWindow) {
        alert("Please allow pop-ups to print appointments.");
        return;
    }

    let printContent = `
        <html>
        <head>
            <title>HealthCare+ Appointment List</title>
            <style>
                body {
                    font-family: Arial, sans-serif;
                    padding: 25px;
                    color: #1e293b;
                }

                h1 {
                    color: #1d4ed8;
                    text-align: center;
                }

                p {
                    text-align: center;
                    color: #64748b;
                }

                table {
                    width: 100%;
                    border-collapse: collapse;
                    margin-top: 25px;
                }

                th, td {
                    border: 1px solid #cbd5e1;
                    padding: 12px;
                    text-align: left;
                }

                th {
                    background: #dbeafe;
                }

                @media print {
                    body {
                        padding: 10px;
                    }
                }
            </style>
        </head>
        <body>
            <h1>HealthCare+</h1>
            <p>Doctor Appointment List</p>

            <table>
                <thead>
                    <tr>
                        <th>Patient Name</th>
                        <th>Patient ID</th>
                        <th>Appointment ID</th>
                        <th>Date & Time</th>
                        <th>Reason</th>
                        <th>Status</th>
                    </tr>
                </thead>
                <tbody>
    `;

    visibleRows.forEach(function(row) {

        const patientName =
            row.querySelector(".appointment-patient-details h4").textContent.trim();

        const patientId = row.children[0].textContent.trim();
        const appointmentId = row.children[1].textContent.trim();
        const dateTime = row.children[2].textContent.trim().replace(/\s+/g, " ");
        const reason = row.children[3].textContent.trim();
        const status = row.dataset.status;

        printContent += `
            <tr>
                <td>${patientName}</td>
                <td>${patientId}</td>
                <td>${appointmentId}</td>
                <td>${dateTime}</td>
                <td>${reason}</td>
                <td>${status}</td>
            </tr>
        `;
    });

    printContent += `
                </tbody>
            </table>
        </body>
        </html>
    `;

    printWindow.document.write(printContent);
    printWindow.document.close();

    printWindow.onload = function() {
        printWindow.print();
    };

});
