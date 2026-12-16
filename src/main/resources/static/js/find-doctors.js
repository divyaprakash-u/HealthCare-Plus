
console.log("Find Doctors JavaScript Loaded Successfully!");

document.addEventListener("DOMContentLoaded", function () {

    const searchInput = document.getElementById("doctor-search");
    const specializationFilter = document.getElementById("specialization-filter");
    const searchButton = document.getElementById("search-doctor-btn");
    const doctorContainer = document.getElementById("doctor-container");

    let allDoctors = [];

    // LOAD DOCTORS FROM SPRING BOOT
    function loadDoctors() {

        fetch("http://localhost:8080/api/doctors")
            .then(response => {
                if (!response.ok) {
                    throw new Error("Unable to fetch doctors");
                }
                return response.json();
            })
            .then(doctors => {

                allDoctors = doctors;

                doctorContainer.innerHTML = "";

                if (allDoctors.length === 0) {
                    doctorContainer.innerHTML = "<p>No doctors available currently.</p>";
                    return;
                }

                displayDoctors(allDoctors);
            })
            .catch(error => {
                console.error("Error loading doctors:", error);
                doctorContainer.innerHTML =
                    "<p>Unable to load doctors. Please try again later.</p>";
            });
    }

    // DISPLAY DOCTOR CARDS
    function displayDoctors(doctors) {

        doctorContainer.innerHTML = "";

        doctors.forEach(doctor => {

            const card = document.createElement("div");
            card.className = "doctor-card";

            const hospitalName = doctor.hospitalName || "Hospital not assigned";

            const consultationFee =
                doctor.consultationFee != null
                    ? Number(doctor.consultationFee).toFixed(2)
                    : "Not available";

            card.innerHTML = `
                <div class="doctor-image">👨‍⚕️</div>

                <h3>${doctor.fullName || "Doctor"}</h3>

                <p class="doctor-specialization">
                    ${doctor.specialization || "Specialization not available"}
                </p>

                <p>Hospital: ${hospitalName}</p>

                <p>Consultation Fee: ₹${consultationFee}</p>

                <button type="button" class="doctor-book-btn">
                    Book Appointment
                </button>
            `;

            card.querySelector(".doctor-book-btn").addEventListener("click", function () {

                // Save selected doctor ID for the booking page
                localStorage.setItem("selectedDoctorId", doctor.id);

                window.location.href = "book-appointment.html";
            });

            doctorContainer.appendChild(card);
        });
    }

    // SEARCH DOCTORS
    searchButton.addEventListener("click", function () {

        const searchName = searchInput.value.toLowerCase().trim();
        const selectedSpecialization =
            specializationFilter.value.toLowerCase();

        const filteredDoctors = allDoctors.filter(doctor => {

            const doctorName = (doctor.fullName || "").toLowerCase();
            const specialization = (doctor.specialization || "").toLowerCase();

            const nameMatch = doctorName.includes(searchName);

            const specializationMatch =
                selectedSpecialization === "" ||
                specialization === selectedSpecialization;

            return nameMatch && specializationMatch;
        });

        displayDoctors(filteredDoctors);
    });

    // LOAD DOCTORS WHEN PAGE OPENS
    loadDoctors();

});
