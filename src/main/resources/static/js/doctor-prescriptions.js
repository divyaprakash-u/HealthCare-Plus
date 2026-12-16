
// DOCTOR PRESCRIPTION SEARCH AND FILTER

const prescriptionSearch = document.getElementById("prescription-search");
const prescriptionStatusFilter = document.getElementById("prescription-status-filter");
const prescriptionDateFilter = document.getElementById("prescription-date-filter");

const prescriptionRows = document.querySelectorAll(".prescription-table-row");

// FILTER PRESCRIPTIONS

function filterPrescriptions() {

    const searchValue = prescriptionSearch.value.toLowerCase();
    const selectedStatus = prescriptionStatusFilter.value;
    const selectedDate = prescriptionDateFilter.value;

    prescriptionRows.forEach(function(row) {

        const prescriptionDetails = row.textContent.toLowerCase();

        const prescriptionStatus = row.dataset.status;

        const dateText = row.children[2].textContent.trim();

        const dateParts = dateText.split(" ");

        const rowDate = dateParts[2] + "-" +
                        getMonthNumber(dateParts[1]) + "-" +
                        dateParts[0].padStart(2, "0");

        const matchesSearch =
            prescriptionDetails.includes(searchValue);

        const matchesStatus =
            selectedStatus === "all" ||
            prescriptionStatus === selectedStatus;

        const matchesDate =
            selectedDate === "" ||
            rowDate === selectedDate;

        if (matchesSearch && matchesStatus && matchesDate) {
            row.style.display = "grid";
        } else {
            row.style.display = "none";
        }

    });

}

// CONVERT MONTH NAME INTO NUMBER

function getMonthNumber(monthName) {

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

prescriptionSearch.addEventListener("input", filterPrescriptions);

prescriptionStatusFilter.addEventListener("change", filterPrescriptions);

prescriptionDateFilter.addEventListener("change", filterPrescriptions);

// PRESCRIPTION DETAILS POPUP

const prescriptionModal = document.getElementById("prescription-modal");

const closePrescriptionModal = document.getElementById("close-prescription-modal");

const prescriptionViewButtons = document.querySelectorAll(".prescription-view-btn");

// OPEN POPUP

prescriptionViewButtons.forEach(function(button) {

    button.addEventListener("click", function() {

        const row = button.closest(".prescription-table-row");

        const patientName = row.querySelector(".prescription-patient-info h4").textContent;

        const patientId = row.querySelector(".prescription-patient-info p").textContent;

        const prescriptionId = row.children[1].textContent;

        const prescriptionDate = row.children[2].textContent;

        const medication = row.children[3].textContent;

        const prescriptionStatus = row.children[4].textContent;

        document.getElementById("modal-patient-name").textContent = patientName;

        document.getElementById("modal-patient-id").textContent = patientId;

        document.getElementById("modal-prescription-id").textContent = prescriptionId;

        document.getElementById("modal-prescription-date").textContent = prescriptionDate;

        document.getElementById("modal-medication").textContent = medication;

        document.getElementById("modal-prescription-status").textContent = prescriptionStatus;

        prescriptionModal.style.display = "flex";

    });

});

// CLOSE POPUP

closePrescriptionModal.addEventListener("click", function() {

    prescriptionModal.style.display = "none";

});

// CLOSE WHEN CLICKING OUTSIDE

prescriptionModal.addEventListener("click", function(event) {

    if (event.target === prescriptionModal) {
        prescriptionModal.style.display = "none";
    }

});
