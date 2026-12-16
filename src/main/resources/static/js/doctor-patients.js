
// DOCTOR PATIENT SEARCH AND FILTER

const patientSearch = document.getElementById("patient-search");
const genderFilter = document.getElementById("patient-gender-filter");
const statusFilter = document.getElementById("patient-status-filter");

const patientRows = document.querySelectorAll(".patient-directory-row");

// FILTER PATIENTS

function filterPatients() {

    const searchValue = patientSearch.value.toLowerCase();
    const selectedGender = genderFilter.value;
    const selectedStatus = statusFilter.value;

    patientRows.forEach(function(row) {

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
            row.style.display = "grid";
        } else {
            row.style.display = "none";
        }

    });

}

// EVENT LISTENERS

patientSearch.addEventListener("input", filterPatients);

genderFilter.addEventListener("change", filterPatients);

statusFilter.addEventListener("change", filterPatients);
