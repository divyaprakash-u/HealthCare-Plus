
// ADMIN PATIENT SEARCH AND FILTER FUNCTIONALITY

const patientSearch = document.getElementById("admin-patient-search");

const genderFilter = document.getElementById("admin-patient-gender-filter");

const statusFilter = document.getElementById("admin-patient-status-filter");

const patientRows = document.querySelectorAll(".admin-patient-row");

function filterAdminPatients() {
    let visibleCount = 0;

    const searchValue = patientSearch.value.toLowerCase().trim();

    const selectedGender = genderFilter.value;

    const selectedStatus = statusFilter.value;

    patientRows.forEach(function (row) {

        const patientDetails = row.textContent.toLowerCase();

        const patientGender = row.dataset.gender;

        const patientStatus = row.dataset.status;

        const matchesSearch = patientDetails.includes(searchValue);

        const matchesGender =
            selectedGender === "all" ||
            patientGender === selectedGender;

        const matchesStatus =
            selectedStatus === "all" ||
            patientStatus === selectedStatus;

        if (matchesSearch && matchesGender && matchesStatus) {

            row.style.display = "";
            visibleCount++;

        } else {

            row.style.display = "none";

        }

    });

    // SHOW MESSAGE WHEN NO PATIENTS MATCH

    const visiblePatients = Array.from(patientRows).filter(function (row) {
        return row.style.display !== "none";
    });
    document.getElementById("admin-visible-patient-count").textContent =
    visibleCount + (visibleCount === 1 ? " patient" : " patients");
    const noPatientsMessage = document.getElementById("admin-no-patients-message");

    noPatientsMessage.style.display =
        visiblePatients.length === 0 ? "block" : "none";


}

patientSearch.addEventListener("input", filterAdminPatients);

genderFilter.addEventListener("change", filterAdminPatients);

statusFilter.addEventListener("change", filterAdminPatients);

// ADMIN PATIENT DETAILS POPUP

const adminPatientModal = document.getElementById("admin-patient-modal");

const adminPatientViewButtons = document.querySelectorAll(".admin-view-patient-btn");

const closeAdminPatientModal = document.getElementById("close-admin-patient-modal");

adminPatientViewButtons.forEach(function (button) {

    button.addEventListener("click", function () {

        const row = button.closest(".admin-patient-row");

        const cells = row.querySelectorAll("td");

        document.getElementById("modal-admin-patient-name").textContent = cells[0].textContent;

        document.getElementById("modal-admin-patient-id").textContent = cells[1].textContent;

        document.getElementById("modal-admin-patient-age").textContent = cells[2].textContent;

        document.getElementById("modal-admin-patient-contact").textContent = cells[3].textContent;

        document.getElementById("modal-admin-patient-date").textContent = cells[4].textContent;

        document.getElementById("modal-admin-patient-status").textContent = cells[5].textContent;

        adminPatientModal.style.display = "flex";

    });

});

// CLOSE POPUP

closeAdminPatientModal.addEventListener("click", function () {
    adminPatientModal.style.display = "none";
});

// CLOSE WHEN CLICKING OUTSIDE THE POPUP

adminPatientModal.addEventListener("click", function (event) {

    if (event.target === adminPatientModal) {
        adminPatientModal.style.display = "none";
    }

});

// EXPORT VISIBLE PATIENTS TO CSV

const exportPatientsButton = document.getElementById("admin-export-patients-btn");

exportPatientsButton.addEventListener("click", function () {

    const visibleRows = Array.from(patientRows).filter(function (row) {
        return row.style.display !== "none";
    });

    if (visibleRows.length === 0) {
        alert("No patient records available to export!");
        return;
    }

    let csvContent = "Patient Name,Patient ID,Age/Gender,Contact,Registration Date,Status\n";

    visibleRows.forEach(function (row) {

        const cells = row.querySelectorAll("td");

        const patientData = [
            cells[0].textContent.trim(),
            cells[1].textContent.trim(),
            cells[2].textContent.trim(),
            cells[3].textContent.trim(),
            cells[4].textContent.trim(),
            cells[5].textContent.trim()
        ];

        const csvRow = patientData.map(function (value) {
            return '"' + value.replace(/"/g, '""') + '"';
        }).join(",");

        csvContent += csvRow + "\n";

    });

    const blob = new Blob([csvContent], {
        type: "text/csv;charset=utf-8;"
    });

    const link = document.createElement("a");

    link.href = URL.createObjectURL(blob);
    link.download = "HealthCare_Patient_Records.csv";

    link.click();

    setTimeout(function () {
    URL.revokeObjectURL(link.href);
}, 1000);

});
// PRINT VISIBLE PATIENT RECORDS

const printPatientsButton = document.getElementById("admin-print-patients-btn");

printPatientsButton.addEventListener("click", function () {

    const visibleRows = Array.from(patientRows).filter(function (row) {
        return row.style.display !== "none";
    });

    if (visibleRows.length === 0) {
        alert("No patient records available to print!");
        return;
    }

    let printContent = `
        <html>
        <head>
            <title>HealthCare+ Patient Records</title>
            <style>
                body {
                    font-family: Arial, sans-serif;
                    padding: 25px;
                    color: #123b68;
                }

                h2 {
                    text-align: center;
                    margin-bottom: 8px;
                }

                p {
                    text-align: center;
                    color: #64748b;
                    margin-bottom: 25px;
                }

                table {
                    width: 100%;
                    border-collapse: collapse;
                }

                th, td {
                    border: 1px solid #cbd5e1;
                    padding: 10px;
                    text-align: left;
                    font-size: 12px;
                }

                th {
                    background: #dbeafe;
                }

                @media print {
                    body {
                        padding: 0;
                    }
                }
            </style>
        </head>
        <body>
            <h2>HealthCare+ Patient Records</h2>
            <p>Patient Directory – Demo Records</p>

            <table>
                <thead>
                    <tr>
                        <th>Patient Name</th>
                        <th>Patient ID</th>
                        <th>Age / Gender</th>
                        <th>Contact</th>
                        <th>Registration Date</th>
                        <th>Status</th>
                    </tr>
                </thead>
                <tbody>
    `;

    visibleRows.forEach(function (row) {

        const cells = row.querySelectorAll("td");

        printContent += "<tr>";

        for (let i = 0; i < 6; i++) {
            printContent += "<td>" + cells[i].textContent.trim() + "</td>";
        }

        printContent += "</tr>";

    });

    printContent += `
                </tbody>
            </table>
        </body>
        </html>
    `;

    const printWindow = window.open("", "_blank");

    if (!printWindow) {
        alert("Please allow pop-ups to print patient records.");
        return;
    }

    printWindow.document.write(printContent);
    printWindow.document.close();

    printWindow.onload = function () {
        printWindow.print();
    };

});
// CHANGE PATIENT ACCOUNT STATUS

const togglePatientStatusButtons = document.querySelectorAll(
    ".admin-toggle-patient-status-btn"
);

togglePatientStatusButtons.forEach(function (button) {

    button.addEventListener("click", function () {

        const row = button.closest(".admin-patient-row");

        const currentStatus = row.dataset.status;

        const newStatus = currentStatus === "active"
            ? "inactive"
            : "active";

        const patientName = row.querySelector("td").textContent.trim();

        const confirmChange = confirm(
            "Change " + patientName + "'s account status to " +
            newStatus.toUpperCase() + "?"
        );

        if (!confirmChange) {
            return;
        }

        row.dataset.status = newStatus;
        // UPDATE PATIENT STATISTICS

        const totalPatients = patientRows.length;

        const activePatients = Array.from(patientRows).filter(function (patient) {
            return patient.dataset.status === "active";
        }).length;

        const inactivePatients = Array.from(patientRows).filter(function (patient) {
            return patient.dataset.status === "inactive";
        }).length;

        document.getElementById("admin-total-patients").textContent = totalPatients;

        document.getElementById("admin-active-patients").textContent = activePatients;

        document.getElementById("admin-inactive-patients").textContent = inactivePatients;

        const statusElement = row.querySelector(
            ".patient-active-status, .patient-inactive-status"
        );

        statusElement.className = newStatus === "active"
            ? "patient-active-status"
            : "patient-inactive-status";

        statusElement.textContent =
            newStatus.charAt(0).toUpperCase() + newStatus.slice(1);

        filterAdminPatients();

        alert("Patient account status updated successfully!");

    });

});
// RESET PATIENT DEMO DATA

const resetPatientsButton = document.getElementById(
    "admin-reset-patients-btn"
);

resetPatientsButton.addEventListener("click", function () {

    const confirmReset = confirm(
        "Are you sure you want to restore all patient records to their original demo status?"
    );

    if (!confirmReset) {
        return;
    }

    const originalStatuses = [
        "active",
        "active",
        "inactive",
        "active"
    ];

    patientRows.forEach(function (row, index) {

        const originalStatus = originalStatuses[index];

        row.dataset.status = originalStatus;

        const statusElement = row.querySelector(
            ".patient-active-status, .patient-inactive-status"
        );

        statusElement.className =
            originalStatus === "active"
                ? "patient-active-status"
                : "patient-inactive-status";

        statusElement.textContent =
            originalStatus.charAt(0).toUpperCase() +
            originalStatus.slice(1);
    });

    // Restore original statistics

    document.getElementById("admin-total-patients").textContent = "4";
    document.getElementById("admin-active-patients").textContent = "3";
    document.getElementById("admin-inactive-patients").textContent = "1";

    // Clear search and filters

    patientSearch.value = "";
    genderFilter.value = "all";
    statusFilter.value = "all";

    filterAdminPatients();

    alert("Patient demo data has been reset successfully!");
});