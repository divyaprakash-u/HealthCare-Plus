// ADMIN MANAGE APPOINTMENTS

const appointmentRows = document.querySelectorAll(
    ".admin-appointment-row"
);

const appointmentSearch = document.getElementById(
    "admin-appointment-search"
);

const appointmentStatusFilter = document.getElementById(
    "admin-appointment-status-filter"
);

const appointmentDepartmentFilter = document.getElementById(
    "admin-appointment-department-filter"
);

console.log("Admin Manage Appointments JavaScript Loaded");

console.log("Total Appointment Records:", appointmentRows.length);
// SEARCH AND FILTER APPOINTMENTS

function filterAdminAppointments() {

    const searchValue = appointmentSearch.value.toLowerCase().trim();

    const selectedStatus = appointmentStatusFilter.value;

    const selectedDepartment = appointmentDepartmentFilter.value;

    let visibleCount = 0;

    appointmentRows.forEach(function (row) {

        const rowText = row.textContent.toLowerCase();

        const rowStatus = row.dataset.status;

        const rowDepartment = row.dataset.department;

        const matchesSearch = rowText.includes(searchValue);

        const matchesStatus =
            selectedStatus === "all" || rowStatus === selectedStatus;

        const matchesDepartment =
            selectedDepartment === "all" ||
            rowDepartment === selectedDepartment;

        if (matchesSearch && matchesStatus && matchesDepartment) {

            row.style.display = "";

            visibleCount++;

        } else {

            row.style.display = "none";

        }

    });

    document.getElementById(
        "admin-visible-appointment-count"
    ).textContent = visibleCount;

    document.getElementById(
        "admin-no-appointments-message"
    ).style.display = visibleCount === 0 ? "block" : "none";

}

// EVENT LISTENERS

appointmentSearch.addEventListener(
    "input",
    filterAdminAppointments
);

appointmentStatusFilter.addEventListener(
    "change",
    filterAdminAppointments
);

appointmentDepartmentFilter.addEventListener(
    "change",
    filterAdminAppointments
);
// VIEW APPOINTMENT DETAILS POPUP

const appointmentModal = document.getElementById(
    "admin-appointment-modal"
);

const closeAppointmentModal = document.getElementById(
    "close-admin-appointment-modal"
);

const viewAppointmentButtons = document.querySelectorAll(
    ".admin-view-appointment-btn"
);

viewAppointmentButtons.forEach(function (button) {

    button.addEventListener("click", function () {

        const row = button.closest(".admin-appointment-row");
        const cells = row.querySelectorAll("td");

        document.getElementById("modal-appointment-patient").textContent =
            cells[0].querySelector("strong").textContent;

        document.getElementById("modal-appointment-patient-id").textContent =
            cells[0].querySelector("small").textContent;

        document.getElementById("modal-appointment-id").textContent =
            cells[1].textContent.trim();

        document.getElementById("modal-appointment-doctor").textContent =
            cells[2].textContent.trim();

        document.getElementById("modal-appointment-department").textContent =
            cells[3].textContent.trim();

        document.getElementById("modal-appointment-date").textContent =
            cells[4].childNodes[0].textContent.trim();

        document.getElementById("modal-appointment-time").textContent =
            cells[4].querySelector("small").textContent.trim();

        document.getElementById("modal-appointment-status").textContent =
            cells[5].textContent.trim();

        appointmentModal.style.display = "flex";

    });

});

// CLOSE APPOINTMENT DETAILS POPUP

closeAppointmentModal.addEventListener("click", function () {
    appointmentModal.style.display = "none";
});

appointmentModal.addEventListener("click", function (event) {

    if (event.target === appointmentModal) {
        appointmentModal.style.display = "none";
    }

});
// UPDATE APPOINTMENT STATUS POPUP

let selectedAppointmentRow = null;

const updateAppointmentModal = document.getElementById(
    "admin-update-appointment-modal"
);

const closeUpdateAppointmentModal = document.getElementById(
    "close-update-appointment-modal"
);

const updateAppointmentForm = document.getElementById(
    "admin-update-appointment-form"
);

// OPEN UPDATE STATUS POPUP

document.getElementById("admin-appointment-table-body")
    .addEventListener("click", function (event) {

        if (event.target.classList.contains("admin-update-appointment-btn")) {

            selectedAppointmentRow = event.target.closest(
                ".admin-appointment-row"
            );

            const cells = selectedAppointmentRow.querySelectorAll("td");

            document.getElementById("update-appointment-id").value =
                cells[1].textContent.trim();

            document.getElementById("update-appointment-patient").value =
                cells[0].querySelector("strong").textContent;

            document.getElementById("update-appointment-status").value =
                selectedAppointmentRow.dataset.status;

            updateAppointmentModal.style.display = "flex";
        }

    });
    // SAVE UPDATED APPOINTMENT STATUS

updateAppointmentForm.addEventListener("submit", function (event) {

    event.preventDefault();

    if (!selectedAppointmentRow) return;

    const newStatus = document.getElementById(
        "update-appointment-status"
    ).value;

    selectedAppointmentRow.dataset.status = newStatus;

    const statusBadge = selectedAppointmentRow.querySelector(
        "td:nth-child(6) span"
    );

    statusBadge.textContent =
        newStatus.charAt(0).toUpperCase() + newStatus.slice(1);

    if (newStatus === "upcoming" || newStatus === "completed") {
        statusBadge.className = "patient-active-status";
    } else {
        statusBadge.className = "patient-inactive-status";
    }

    updateAppointmentModal.style.display = "none";

    filterAdminAppointments();

    updateAppointmentStatistics();

    alert("Appointment status updated successfully! (Demo only)");

    selectedAppointmentRow = null;

});
// UPDATE APPOINTMENT STATISTICS

function updateAppointmentStatistics() {

    const allAppointments = document.querySelectorAll(
        ".admin-appointment-row"
    );

    let completed = 0;
    let pending = 0;
    let cancelled = 0;

    allAppointments.forEach(function (row) {

        const status = row.dataset.status;

        if (status === "completed") {
            completed++;
        }

        if (status === "pending") {
            pending++;
        }

        if (status === "cancelled") {
            cancelled++;
        }

    });

    document.getElementById("admin-total-appointments").textContent =
        allAppointments.length;

    document.getElementById("admin-completed-appointments").textContent =
        completed;

    document.getElementById("admin-pending-appointments").textContent =
        pending;

    document.getElementById("admin-cancelled-appointments").textContent =
        cancelled;

}
// INITIALIZE APPOINTMENT STATISTICS ON PAGE LOAD

updateAppointmentStatistics();
// CLOSE UPDATE APPOINTMENT POPUP

closeUpdateAppointmentModal.addEventListener("click", function () {

    updateAppointmentModal.style.display = "none";

    selectedAppointmentRow = null;

});

// CLOSE POPUP WHEN CLICKING OUTSIDE

updateAppointmentModal.addEventListener("click", function (event) {

    if (event.target === updateAppointmentModal) {

        updateAppointmentModal.style.display = "none";

        selectedAppointmentRow = null;

    }

});
// EXPORT APPOINTMENTS TO CSV

document.getElementById("admin-export-appointments-btn")
    .addEventListener("click", function () {

        const rows = document.querySelectorAll(
            ".admin-appointment-row"
        );

        let csv = "Patient Name,Patient ID,Appointment ID,Doctor,Department,Date & Time,Status\n";

        rows.forEach(function (row) {

            const cells = row.querySelectorAll("td");

            const data = [
                cells[0].innerText,
                cells[1].innerText,
                cells[2].innerText,
                cells[3].innerText,
                cells[4].innerText,
                cells[5].innerText,
                row.dataset.status
            ];

            csv += data.map(value =>
                '"' + value.replace(/"/g, '""') + '"'
            ).join(",") + "\n";
        });

        const blob = new Blob([csv], {
            type: "text/csv;charset=utf-8;"
        });

        const link = document.createElement("a");
        link.href = URL.createObjectURL(blob);
        link.download = "appointments-demo-data.csv";
        link.click();

        URL.revokeObjectURL(link.href);

        alert("Demo appointment records exported successfully!");
    });
    // PRINT APPOINTMENT RECORDS

// PRINT APPOINTMENT RECORDS

document.getElementById("admin-print-appointments-btn")
    .addEventListener("click", function () {

        const rows = document.querySelectorAll(
            ".admin-appointment-row"
        );

        let tableRows = "";

        rows.forEach(function (row) {

            const cells = row.querySelectorAll("td");

            tableRows += `
                <tr>
                    <td>${cells[0].innerText}</td>
                    <td>${cells[1].innerText}</td>
                    <td>${cells[2].innerText}</td>
                    <td>${cells[3].innerText}</td>
                    <td>${cells[4].innerText}</td>
                    <td>${cells[5].innerText}</td>
                    <td>${row.dataset.status}</td>
                </tr>
            `;
        });

        const printWindow = window.open("", "_blank");

        if (!printWindow) {
            alert("Please allow popups to print the appointment report.");
            return;
        }

        printWindow.document.write(`
            <!DOCTYPE html>
            <html>
            <head>
                <title>Appointment Report</title>

                <style>
                    body {
                        font-family: Arial, sans-serif;
                        padding: 25px;
                        color: #222;
                    }

                    h1 {
                        text-align: center;
                        color: #123b68;
                    }

                    p {
                        text-align: center;
                        color: #555;
                    }

                    table {
                        width: 100%;
                        border-collapse: collapse;
                        margin-top: 25px;
                    }

                    th, td {
                        border: 1px solid #ccc;
                        padding: 10px;
                        text-align: left;
                        font-size: 12px;
                    }

                    th {
                        background: #e8f3fc;
                        color: #123b68;
                    }

                    @media print {
                        body {
                            padding: 10px;
                        }
                    }
                </style>
            </head>

            <body>

                <h1>HealthCare+ Appointment Report</h1>

                <p>Admin Appointment Management - Demo Records</p>

                <table>
                    <thead>
                        <tr>
                            <th>Patient</th>
                            <th>Patient ID</th>
                            <th>Appointment ID</th>
                            <th>Doctor</th>
                            <th>Department</th>
                            <th>Date & Time</th>
                            <th>Status</th>
                        </tr>
                    </thead>

                    <tbody>
                        ${tableRows}
                    </tbody>
                </table>

            </body>
            </html>
        `);

        printWindow.document.close();

        printWindow.onload = function () {
            printWindow.focus();
            printWindow.print();
        };

    });
    // RESET APPOINTMENT DEMO DATA

document.getElementById("admin-reset-appointments-btn")
    .addEventListener("click", function () {

        const confirmReset = confirm(
            "Are you sure you want to reset all appointment demo records?"
        );

        if (confirmReset) {

            location.reload();

        }

    });