// ADMIN MANAGE DOCTORS PAGE

const doctorRows = document.querySelectorAll(".admin-doctor-row");

const doctorSearch = document.getElementById("admin-doctor-search");

const specializationFilter = document.getElementById(
    "admin-doctor-specialization-filter"
);

const doctorStatusFilter = document.getElementById(
    "admin-doctor-status-filter"
);

console.log("Admin Manage Doctors JavaScript Loaded");

console.log("Total Doctor Records:", doctorRows.length);
// FILTER AND SEARCH DOCTORS

function filterAdminDoctors() {

    let visibleCount = 0;

    const searchValue = doctorSearch.value.toLowerCase().trim();

    const selectedSpecialization = specializationFilter.value;

    const selectedStatus = doctorStatusFilter.value;

    doctorRows.forEach(function (row) {

        const doctorDetails = row.textContent.toLowerCase();

        const doctorSpecialization = row.dataset.specialization;

        const doctorStatus = row.dataset.status;

        const matchesSearch = doctorDetails.includes(searchValue);

        const matchesSpecialization =
            selectedSpecialization === "all" ||
            doctorSpecialization === selectedSpecialization;

        const matchesStatus =
            selectedStatus === "all" ||
            doctorStatus === selectedStatus;

        if (
            matchesSearch &&
            matchesSpecialization &&
            matchesStatus
        ) {

            row.style.display = "";

            visibleCount++;

        } else {

            row.style.display = "none";

        }

    });

    document.getElementById("admin-visible-doctor-count").textContent =
        visibleCount + (visibleCount === 1 ? " doctor" : " doctors");

    const noDoctorsMessage = document.getElementById(
        "admin-no-doctors-message"
    );

    noDoctorsMessage.style.display =
        visibleCount === 0 ? "block" : "none";

}


// SEARCH EVENT

doctorSearch.addEventListener("input", filterAdminDoctors);


// SPECIALIZATION FILTER EVENT

specializationFilter.addEventListener("change", filterAdminDoctors);


// STATUS FILTER EVENT

doctorStatusFilter.addEventListener("change", filterAdminDoctors);
// VIEW DOCTOR DETAILS POPUP

const doctorModal = document.getElementById("admin-doctor-modal");

const closeDoctorModal = document.getElementById(
    "close-admin-doctor-modal"
);

const viewDoctorButtons = document.querySelectorAll(
    ".admin-view-doctor-btn"
);

viewDoctorButtons.forEach(function (button) {

    button.addEventListener("click", function () {

        const row = button.closest(".admin-doctor-row");
        const cells = row.querySelectorAll("td");

        document.getElementById("modal-admin-doctor-name").textContent =
            cells[0].querySelector("strong").textContent;

        document.getElementById("modal-admin-doctor-id").textContent =
            cells[1].textContent.trim();

        document.getElementById("modal-admin-doctor-email").textContent =
            cells[0].querySelector("small").textContent;

        document.getElementById("modal-admin-doctor-specialization").textContent =
            cells[2].textContent.trim();

        document.getElementById("modal-admin-doctor-contact").textContent =
            cells[3].textContent.trim();

        document.getElementById("modal-admin-doctor-experience").textContent =
            cells[4].textContent.trim();

        document.getElementById("modal-admin-doctor-status").textContent =
            cells[5].textContent.trim();

        doctorModal.style.display = "flex";

    });

});

closeDoctorModal.addEventListener("click", function () {
    doctorModal.style.display = "none";
});

doctorModal.addEventListener("click", function (event) {

    if (event.target === doctorModal) {
        doctorModal.style.display = "none";
    }

});
// CHANGE DOCTOR ACCOUNT STATUS

const toggleDoctorStatusButtons = document.querySelectorAll(
    ".admin-toggle-doctor-status-btn"
);

toggleDoctorStatusButtons.forEach(function (button) {

    button.addEventListener("click", function () {

        const row = button.closest(".admin-doctor-row");

        const currentStatus = row.dataset.status;

        const newStatus =
            currentStatus === "active" ? "inactive" : "active";

        const doctorName = row.querySelector("strong").textContent;

        const confirmChange = confirm(
            "Change " + doctorName + "'s account status to " +
            newStatus.toUpperCase() + "?"
        );

        if (!confirmChange) {
            return;
        }

        row.dataset.status = newStatus;
        // UPDATE DOCTOR STATISTICS

        const totalDoctors = doctorRows.length;

        const activeDoctors = Array.from(doctorRows).filter(function (doctor) {
            return doctor.dataset.status === "active";
        }).length;

        const inactiveDoctors = Array.from(doctorRows).filter(function (doctor) {
            return doctor.dataset.status === "inactive";
        }).length;

        document.getElementById("admin-total-doctors").textContent = totalDoctors;

        document.getElementById("admin-active-doctors").textContent = activeDoctors;

        document.getElementById("admin-inactive-doctors").textContent = inactiveDoctors;

        const statusElement = row.querySelector(
            ".patient-active-status, .patient-inactive-status"
        );

        statusElement.className =
            newStatus === "active"
                ? "patient-active-status"
                : "patient-inactive-status";

        statusElement.textContent =
            newStatus.charAt(0).toUpperCase() + newStatus.slice(1);

        filterAdminDoctors();

        alert("Doctor account status updated successfully!");

    });

});
// EXPORT DOCTOR RECORDS TO CSV

const exportDoctorsBtn = document.getElementById("admin-export-doctors-btn");

exportDoctorsBtn.addEventListener("click", function () {

    const rows = Array.from(doctorRows).filter(function (row) {
        return row.style.display !== "none";
    });

    const headers = [
        "Doctor Name",
        "Email",
        "Doctor ID",
        "Specialization",
        "Contact",
        "Experience",
        "Status"
    ];

    let csvContent = headers.join(",") + "\n";

    rows.forEach(function (row) {

        const cells = row.querySelectorAll("td");

        const doctorData = [
            cells[0].innerText.trim(),
            cells[0].querySelector("small")?.innerText.trim() || "",
            cells[1].innerText.trim(),
            cells[2].innerText.trim(),
            cells[3].innerText.trim(),
            cells[4].innerText.trim(),
            cells[5].innerText.trim()
        ];

        const escapedData = doctorData.map(function (value) {
            return '"' + value.replace(/"/g, '""') + '"';
        });

        csvContent += escapedData.join(",") + "\n";

    });

    const blob = new Blob([csvContent], {
        type: "text/csv;charset=utf-8;"
    });

    const link = document.createElement("a");

    link.href = URL.createObjectURL(blob);
    link.download = "HealthCare_Doctor_Records.csv";

    link.click();

    URL.revokeObjectURL(link.href);

    alert("Doctor records exported successfully!");

});
// PRINT VISIBLE DOCTOR RECORDS

const printDoctorsBtn = document.getElementById("admin-print-doctors-btn");

printDoctorsBtn.addEventListener("click", function () {

    const visibleRows = Array.from(doctorRows).filter(function (row) {
        return row.style.display !== "none";
    });

    if (visibleRows.length === 0) {
        alert("No doctor records available to print.");
        return;
    }

    const printWindow = window.open("", "_blank");

    printWindow.document.write(`
        <html>
        <head>
            <title>Doctor Records</title>
            <style>
                body {
                    font-family: Arial, sans-serif;
                    padding: 25px;
                }

                h2 {
                    text-align: center;
                    color: #123b68;
                }

                table {
                    width: 100%;
                    border-collapse: collapse;
                    margin-top: 20px;
                }

                th, td {
                    border: 1px solid #ccc;
                    padding: 10px;
                    text-align: left;
                }

                th {
                    background: #eaf4ff;
                }
            </style>
        </head>
        <body>
            <h2>HealthCare+ - Doctor Records</h2>
            <p>Demo records for display only.</p>
            <table>
                <thead>
                    <tr>
                        <th>Doctor Details</th>
                        <th>Doctor ID</th>
                        <th>Specialization</th>
                        <th>Contact</th>
                        <th>Experience</th>
                        <th>Status</th>
                    </tr>
                </thead>
                <tbody>
                    ${visibleRows.map(function (row) {
                        return `<tr>${Array.from(row.querySelectorAll("td"))
                            .slice(0, 6)
                            .map(function (cell) {
                                return `<td>${cell.innerText.trim()}</td>`;
                            }).join("")}</tr>`;
                    }).join("")}
                </tbody>
            </table>
        </body>
        </html>
    `);

    printWindow.document.close();
    printWindow.focus();
    printWindow.print();
    printWindow.close();

});

// RESET DOCTOR DEMO DATA

const resetDoctorsBtn = document.getElementById("admin-reset-doctors-btn");

resetDoctorsBtn.addEventListener("click", function () {

    const confirmReset = confirm(
        "Are you sure you want to reset all doctor demo records?"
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

    doctorRows.forEach(function (row, index) {

        row.dataset.status = originalStatuses[index];

        const statusBadge = row.querySelector(
            ".patient-active-status, .patient-inactive-status"
        );

        const statusButton = row.querySelector(
            ".admin-toggle-doctor-status-btn"
        );

        if (originalStatuses[index] === "active") {
            statusBadge.className = "patient-active-status";
            statusBadge.textContent = "Active";
            statusButton.textContent = "Change Status";
        } else {
            statusBadge.className = "patient-inactive-status";
            statusBadge.textContent = "Inactive";
            statusButton.textContent = "Change Status";
        }

    });

    // CLEAR SEARCH AND FILTERS
    doctorSearch.value = "";
    specializationFilter.value = "all";
    doctorStatusFilter.value = "all";

    // UPDATE DOCTOR STATISTICS
    document.getElementById("admin-total-doctors").textContent = 4;
    document.getElementById("admin-active-doctors").textContent = 3;
    document.getElementById("admin-inactive-doctors").textContent = 1;

    filterAdminDoctors();

    alert("Doctor demo records have been reset successfully!");

});
// OPEN ADD DOCTOR MODAL

const addDoctorBtn = document.getElementById("admin-add-doctor-btn");
const addDoctorModal = document.getElementById("admin-add-doctor-modal");
const closeAddDoctorModal = document.getElementById("close-add-doctor-modal");

addDoctorBtn.addEventListener("click", function () {
    addDoctorModal.style.display = "flex";
});

closeAddDoctorModal.addEventListener("click", function () {
    addDoctorModal.style.display = "none";
});

addDoctorModal.addEventListener("click", function (event) {
    if (event.target === addDoctorModal) {
        addDoctorModal.style.display = "none";
    }
});
// ADD NEW DOCTOR TO TABLE

const addDoctorForm = document.getElementById("admin-add-doctor-form");

addDoctorForm.addEventListener("submit", function (event) {

    event.preventDefault();

    const name = document.getElementById("new-doctor-name").value.trim();
    const email = document.getElementById("new-doctor-email").value.trim();
    const doctorId = document.getElementById("new-doctor-id").value.trim();
    const specialization = document.getElementById("new-doctor-specialization").value;
    const contact = document.getElementById("new-doctor-contact").value.trim();
    const experience = document.getElementById("new-doctor-experience").value;
    const status = document.getElementById("new-doctor-status").value;

    // CHECK DUPLICATE DOCTOR ID
    const duplicateId = Array.from(
        document.querySelectorAll(".admin-doctor-row")
    ).some(function (row) {
        return row.cells[1].textContent.trim().toLowerCase() === doctorId.toLowerCase();
    });

    if (duplicateId) {
        alert("This Doctor ID already exists!");
        return;
    }

    // CREATE NEW DOCTOR ROW
    const newRow = document.createElement("tr");

    newRow.className = "admin-doctor-row";
    newRow.dataset.specialization = specialization;
    newRow.dataset.status = status;

    const safe = function (value) {
        return value.replace(/[&<>"']/g, function (character) {
            return {
                "&": "&amp;",
                "<": "&lt;",
                ">": "&gt;",
                '"': "&quot;",
                "'": "&#39;"
            }[character];
        });
    };

    newRow.innerHTML = `
        <td>
            <strong>${safe(name)}</strong><br>
            <small>${safe(email)}</small>
        </td>
        <td>${safe(doctorId)}</td>
        <td>${safe(specialization.charAt(0).toUpperCase() + specialization.slice(1))}</td>
        <td>${safe(contact)}</td>
        <td>${safe(experience)} Years</td>
        <td>
            <span class="${status === "active" ? "patient-active-status" : "patient-inactive-status"}">
                ${status === "active" ? "Active" : "Inactive"}
            </span>
        </td>
        <td>
            <button class="admin-view-doctor-btn">View</button>
            <button class="admin-edit-doctor-btn">Edit</button>
            <button class="admin-toggle-doctor-status-btn">Change Status</button>
        </td>
    `;

    document.getElementById("admin-doctor-table-body").appendChild(newRow);

    // UPDATE STATISTICS
    const allDoctors = document.querySelectorAll(".admin-doctor-row");

    document.getElementById("admin-total-doctors").textContent = allDoctors.length;

    document.getElementById("admin-active-doctors").textContent =
        Array.from(allDoctors).filter(row => row.dataset.status === "active").length;

    document.getElementById("admin-inactive-doctors").textContent =
        Array.from(allDoctors).filter(row => row.dataset.status === "inactive").length;

    // REFRESH SEARCH AND FILTER RESULTS
    doctorSearch.value = "";
    specializationFilter.value = "all";
    doctorStatusFilter.value = "all";

    filterAdminDoctors();

    addDoctorForm.reset();
    addDoctorModal.style.display = "none";

    alert("New doctor added successfully! (Demo only)");

});
// EDIT DOCTOR MODAL ELEMENTS

let selectedDoctorRow = null;

const editDoctorModal = document.getElementById("admin-edit-doctor-modal");

const closeEditDoctorModal = document.getElementById("close-edit-doctor-modal");

const editDoctorForm = document.getElementById("admin-edit-doctor-form");
// OPEN EDIT DOCTOR MODAL

document.getElementById("admin-doctor-table-body").addEventListener("click", function (event) {

    if (event.target.classList.contains("admin-edit-doctor-btn")) {

        selectedDoctorRow = event.target.closest(".admin-doctor-row");

        const cells = selectedDoctorRow.cells;

        document.getElementById("edit-doctor-name").value =
            cells[0].querySelector("strong").textContent.replace("Dr. ", "");

        document.getElementById("edit-doctor-email").value =
            cells[0].querySelector("small").textContent;

        document.getElementById("edit-doctor-id").value =
            cells[1].textContent.trim();

        document.getElementById("edit-doctor-specialization").value =
            selectedDoctorRow.dataset.specialization;

        document.getElementById("edit-doctor-contact").value =
            cells[3].textContent.trim();

        document.getElementById("edit-doctor-experience").value =
            parseInt(cells[4].textContent);

        document.getElementById("edit-doctor-status").value =
            selectedDoctorRow.dataset.status;

        editDoctorModal.style.display = "flex";
    }

});
// SAVE EDITED DOCTOR DETAILS

editDoctorForm.addEventListener("submit", function (event) {

    event.preventDefault();

    if (!selectedDoctorRow) return;

    const name = document.getElementById("edit-doctor-name").value.trim();
    const email = document.getElementById("edit-doctor-email").value.trim();
    const specialization = document.getElementById("edit-doctor-specialization").value;
    const contact = document.getElementById("edit-doctor-contact").value.trim();
    const experience = document.getElementById("edit-doctor-experience").value;
    const status = document.getElementById("edit-doctor-status").value;

    const cells = selectedDoctorRow.cells;

    cells[0].querySelector("strong").textContent = "Dr. " + name;
    cells[0].querySelector("small").textContent = email;
    cells[2].textContent = specialization.charAt(0).toUpperCase() + specialization.slice(1);
    cells[3].textContent = contact;
    cells[4].textContent = experience + " Years";

    selectedDoctorRow.dataset.specialization = specialization;
    selectedDoctorRow.dataset.status = status;

    const statusBadge = cells[5].querySelector("span");

    statusBadge.className = status === "active"
        ? "patient-active-status"
        : "patient-inactive-status";

    statusBadge.textContent = status === "active" ? "Active" : "Inactive";

    editDoctorModal.style.display = "none";

    filterAdminDoctors();

    alert("Doctor details updated successfully! (Demo only)");

    selectedDoctorRow = null;

});
// CLOSE EDIT DOCTOR MODAL

closeEditDoctorModal.addEventListener("click", function () {
    editDoctorModal.style.display = "none";
    selectedDoctorRow = null;
});

// CLOSE WHEN CLICKING OUTSIDE THE POPUP

editDoctorModal.addEventListener("click", function (event) {

    if (event.target === editDoctorModal) {
        editDoctorModal.style.display = "none";
        selectedDoctorRow = null;
    }

});