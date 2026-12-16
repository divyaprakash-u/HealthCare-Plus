
document.addEventListener("DOMContentLoaded", function () {


    console.log("HealthCare+ Dashboard JavaScript Loaded Successfully!");

    // MEDICINE REMINDER COUNT

    const reminderCount = document.getElementById("reminder-count");
    const allReminderCards = document.querySelectorAll(".reminder-card");

    function updateReminderCount() {
        let activeCount = 0;

        allReminderCards.forEach(function(card) {
            const status = card.querySelector(".reminder-status");

            if (status && !status.classList.contains("taken")) {
                activeCount++;
            }
        });

        if (reminderCount) {
            reminderCount.textContent = String(activeCount).padStart(2, "0");
        }
    }

    updateReminderCount();


    // MEDICINE REMINDER FUNCTIONALITY

    document.querySelectorAll(".reminder-action-btn").forEach(function(button) {
        button.addEventListener("click", function() {
            const card = button.closest(".reminder-card");
            const status = card.querySelector(".reminder-status");

            status.textContent = "Taken";
            status.classList.remove("pending", "missed");
            status.classList.add("taken");

            updateReminderCount();

            button.textContent = "Completed";
            button.disabled = true;

            alert("Medicine marked as Taken successfully!");
        });
    });


    
// APPOINTMENT DETAILS AND DATABASE INTEGRATION

const appointmentContainer = document.querySelector(".appointment-container");

async function loadPatientAppointments() {

    if (!appointmentContainer) return;

    try {

        const response = await fetch("/api/appointments/my-appointments");

        if (!response.ok) {
            throw new Error("Unable to load appointments.");
        }

        const appointments = await response.json();

        appointmentContainer.innerHTML = "";

        if (appointments.length === 0) {

            appointmentContainer.textContent = "No appointments found. Book your first appointment!";

            return;
        }

        appointments.forEach(function(appointment) {

            const doctorName = appointment.doctorName || "Doctor";

            const specialization =
                appointment.specialization || "Specialist";

            const date = new Date(
                appointment.appointmentDate + "T00:00:00"
            ).toLocaleDateString("en-IN", {
                day: "2-digit",
                month: "long",
                year: "numeric"
            });

            const time = new Date(
                "1970-01-01T" + appointment.appointmentTime
            ).toLocaleTimeString("en-IN", {
                hour: "2-digit",
                minute: "2-digit"
            });

            const status = appointment.status || "PENDING";

            const card = document.createElement("div");
            card.className = "appointment-card";

            const details = document.createElement("div");
            details.className = "appointment-details";

            const statusElement = document.createElement("span");
            statusElement.className = "appointment-status";

            if (status.toUpperCase() === "COMPLETED") {
                statusElement.classList.add("completed");
            }

            statusElement.textContent = status;

            const heading = document.createElement("h3");
            heading.textContent = doctorName;

            const specializationElement = document.createElement("p");
            specializationElement.textContent = specialization;

            const info = document.createElement("div");
            info.className = "appointment-info";

            const dateElement = document.createElement("span");
            dateElement.textContent = "📅 " + date;

            const timeElement = document.createElement("span");
            timeElement.textContent = "⏰ " + time;

            info.append(dateElement, timeElement);

            details.append(
                statusElement,
                heading,
                specializationElement,
                info
            );

            const action = document.createElement("div");
            action.className = "appointment-action";

            const button = document.createElement("button");
            button.type = "button";
            button.className = "appointment-btn";
            button.textContent = "View Details";

            button.addEventListener("click", function() {

                alert(
                    "Appointment Details\n\n" +
                    "Doctor: " + doctorName + "\n" +
                    "Specialization: " + specialization + "\n" +
                    "Status: " + status + "\n" +
                    "Date: " + date + "\n" +
                    "Time: " + time + "\n" +
                    "Reason: " + (appointment.reason || "Not provided")
                );

            });

            action.appendChild(button);
            card.append(details, action);

            appointmentContainer.appendChild(card);

        });

    } catch (error) {

        console.error("Appointment loading error:", error);

        appointmentContainer.textContent =
            "Unable to load appointments. Please try again.";

    }

}

loadPatientAppointments();

    // OPEN APPOINTMENT BOOKING FORM

    const openBookingButton = document.getElementById("open-booking");
    const bookingForm = document.getElementById("booking-form");

    if (openBookingButton && bookingForm) {
        openBookingButton.addEventListener("click", function() {
            bookingForm.style.display = "block";

            bookingForm.scrollIntoView({
                behavior: "smooth"
            });
        });
    }


    // APPOINTMENT BOOKING FORM SUBMISSION

    const appointmentForm = document.getElementById("appointment-booking-form");

    if (appointmentForm) {
        appointmentForm.addEventListener("submit", function(event) {
            event.preventDefault();

            const patientName = document.getElementById("patient-name").value;
            const doctorName = document.getElementById("doctor-select").value;
            const appointmentDate = document.getElementById("appointment-date").value;
            const appointmentTime = document.getElementById("appointment-time").value;

            alert(
                "Appointment Request Submitted Successfully! 🎉\n\n" +
                "Patient: " + patientName + "\n" +
                "Doctor: " + doctorName + "\n" +
                "Date: " + appointmentDate + "\n" +
                "Time: " + appointmentTime
            );

            appointmentForm.reset();
        });
    }


    // MEDICAL RECORDS FUNCTIONALITY

    document.querySelectorAll(".record-btn").forEach(function(button) {
        button.addEventListener("click", function() {
            const card = button.closest(".record-card");

            const recordName = card.querySelector("h3").textContent;
            const recordType = card.querySelector(".record-details p").textContent;
            const uploadDate = card.querySelector(".record-details span").textContent;

            alert(
                "Medical Record Details\n\n" +
                "Record: " + recordName + "\n" +
                "Type: " + recordType + "\n" +
                uploadDate
            );
        });
    });


 
// EMERGENCY MEDICAL QR CODE GENERATION

const emergencyButton = document.getElementById("view-emergency-qr");

if (emergencyButton) {

    emergencyButton.addEventListener("click", async function () {

        try {

            emergencyButton.textContent = "Generating QR Code...";

            // Get the logged-in patient's unique QR token
            const response = await fetch("/api/patients/qr-token");

            if (!response.ok) {
                throw new Error("Unable to retrieve patient QR token.");
            }

            const data = await response.json();

            // Build the public medical profile URL
            const profileUrl =
                `${window.location.origin}/public/medical-profile.html?token=${encodeURIComponent(data.qrToken)}`;

            // Find the QR code container
            const qrContainer = document.getElementById("patient-qr-code");

            if (!qrContainer) {
                throw new Error("QR code container not found.");
            }

            // Remove previous QR code
            qrContainer.innerHTML = "";

            // Generate actual QR code
            new QRCode(qrContainer, {
                text: profileUrl,
                width: 200,
                height: 200,
                correctLevel: QRCode.CorrectLevel.H
            });

            emergencyButton.textContent = "QR Code Generated";

        } catch (error) {

            console.error("QR Code Error:", error);

            alert("Unable to generate QR code. Please try again.");

            emergencyButton.textContent = "View Emergency QR";

        }

    });

}

    // GOVERNMENT HEALTHCARE SCHEME FUNCTIONALITY

    document.querySelectorAll(".scheme-btn").forEach(function(button) {
        button.addEventListener("click", function() {
            const card = button.closest(".scheme-card");

            const schemeName = card.querySelector("h3").textContent;
            const description = card.querySelector("p").textContent;

            alert(
                "Healthcare Scheme Information\n\n" +
                "Scheme: " + schemeName + "\n\n" +
                description +
                "\n\nPlease visit the official government website to verify your eligibility."
            );
        });
    });
        // HOSPITAL COST COMPARISON FUNCTIONALITY

  
    // DYNAMIC HOSPITAL FINDER

    const hospitalContainer = document.getElementById("hospital-container");
    const hospitalSearch = document.getElementById("hospital-search");
    const hospitalCityFilter = document.getElementById("hospital-city-filter");
    const hospitalSearchButton = document.getElementById("search-hospital-btn");
    const hospitalFeeSort = document.getElementById("hospital-fee-sort");

    let allHospitals = [];

// STORE HOSPITAL SERVICES

let allHospitalServices = [];
// HOSPITAL SERVICE RESULTS CONTAINER

const hospitalServiceResults =
    document.getElementById("hospital-service-results");

// COMPARE TREATMENT BUTTON

const compareTreatmentButton =
    document.getElementById("compare-treatment-costs");

if (compareTreatmentButton) {

    compareTreatmentButton.addEventListener("click", function() {
        compareTreatmentCosts();
    });

}


// LOAD SERVICES FOR A SELECTED HOSPITAL

async function loadHospitalServices(hospitalId) {

    if (!hospitalServiceResults) return;

    hospitalServiceResults.innerHTML = "<p>Loading treatments...</p>";

    try {

        const response = await fetch(
            `/api/hospitals/${hospitalId}/services`
        );

        if (!response.ok) {
            throw new Error("Unable to load hospital services.");
        }

        const services = await response.json();

        allHospitalServices = services;

        displayHospitalServices(services);

    } catch (error) {

        console.error("Hospital service loading error:", error);

        hospitalServiceResults.textContent =
            "Unable to load treatments. Please try again later.";

    }

}

// DISPLAY HOSPITAL SERVICES

function displayHospitalServices(services) {

    hospitalServiceResults.innerHTML = "";

    if (!services || services.length === 0) {

        hospitalServiceResults.textContent =
            "No treatments available for this hospital.";

        return;

    }

    const heading = document.createElement("h3");
    heading.textContent = "Available Treatments & Service Costs";

    hospitalServiceResults.appendChild(heading);

    services.forEach(function(service) {

        const card = document.createElement("div");
        card.className = "comparison-card";

        const name = document.createElement("h3");
        name.textContent = service.serviceName || "Treatment";

        const description = document.createElement("p");
        description.textContent =
            service.description || "No description available.";

        const price = document.createElement("h2");
        price.className = "comparison-price";
        price.textContent =
            "₹" + Number(service.price).toFixed(2);

        card.append(name, description, price);

        hospitalServiceResults.appendChild(card);

    });

}

// COMPARE TREATMENT COSTS ACROSS ALL HOSPITALS

async function compareTreatmentCosts() {

    if (!hospitalServiceResults) return;

    if (allHospitals.length === 0) {
        hospitalServiceResults.textContent = "No hospitals available.";
        return;
    }

    hospitalServiceResults.innerHTML = "<p>Comparing treatment costs...</p>";

    try {

        const serviceLists = await Promise.all(
            allHospitals.map(async function(hospital) {

                const response = await fetch(
                    `/api/hospitals/${hospital.id}/services`
                );

                if (!response.ok) {
                    throw new Error("Unable to load hospital services.");
                }

                const services = await response.json();

                return {
                    hospitalName: hospital.hospitalName,
                    services: services
                };

            })
        );

        const treatmentMap = new Map();

        serviceLists.forEach(function(item) {

            item.services.forEach(function(service) {

                const key = service.serviceName.toLowerCase().trim();

                if (!treatmentMap.has(key)) {
                    treatmentMap.set(key, []);
                }

                treatmentMap.get(key).push({
                    hospitalName: item.hospitalName,
                    price: Number(service.price)
                });

            });

        });

        hospitalServiceResults.innerHTML = "";

        const heading = document.createElement("h3");
        heading.textContent = "Treatment Cost Comparison";
        hospitalServiceResults.appendChild(heading);

        treatmentMap.forEach(function(prices, treatmentName) {

            const cheapest = Math.min(
                ...prices.map(function(item) {
                    return item.price;
                })
            );

            const card = document.createElement("div");
            card.className = "comparison-card";

            const title = document.createElement("h3");
            title.textContent = treatmentName;

            card.appendChild(title);

            prices.forEach(function(item) {

                const priceLine = document.createElement("p");

                priceLine.textContent =
                    item.hospitalName + " - ₹" +
                    item.price.toFixed(2);

                if (item.price === cheapest) {
    priceLine.textContent += " 🏆 Lowest Price";
    priceLine.classList.add("lowest-treatment-price");
}

                card.appendChild(priceLine);

            });

            hospitalServiceResults.appendChild(card);

        });

        if (treatmentMap.size === 0) {
            hospitalServiceResults.textContent =
                "No treatment prices are available for comparison.";
        }

    } catch (error) {

        console.error("Treatment comparison error:", error);

        hospitalServiceResults.textContent =
            "Unable to compare treatment costs.";

    }

}





    async function loadHospitals() {

        if (!hospitalContainer) return;

        try {

            const response = await fetch("/api/hospitals");

            if (!response.ok) {
                throw new Error("Unable to load hospitals.");
            }

            allHospitals = await response.json();

            displayHospitals(allHospitals);

        } catch (error) {

            console.error("Hospital loading error:", error);

            hospitalContainer.textContent =
                "Unable to load hospitals. Please try again later.";

        }

    }

    function displayHospitals(hospitals) {

        hospitalContainer.innerHTML = "";

        if (hospitals.length === 0) {

            hospitalContainer.textContent =
                "No hospitals found matching your search.";

            return;

        }

        hospitals.forEach(function(hospital) {

            const card = document.createElement("div");
            card.className = "comparison-card";

            const icon = document.createElement("div");
            icon.className = "hospital-icon";
            icon.textContent = "🏥";

            const heading = document.createElement("h3");
            heading.textContent = hospital.hospitalName || "Hospital";

            const location = document.createElement("p");
            location.textContent =
                (hospital.city || "") + ", " + (hospital.state || "");

            const address = document.createElement("p");
            address.textContent = hospital.address || "Address not available";

            const phone = document.createElement("p");
            phone.textContent =
                "Phone: " + (hospital.phoneNumber || "Not available");

            const treatmentInfo = document.createElement("div");
            treatmentInfo.className = "treatment-info";

            const treatment = document.createElement("span");
            treatment.textContent = "General Consultation";

            const fee = document.createElement("h2");
            fee.textContent =
                hospital.consultationFee != null
                    ? "₹" + Number(hospital.consultationFee).toFixed(2)
                    : "Not available";

            const note = document.createElement("small");
            note.textContent = "Consultation fee";

            treatmentInfo.append(treatment, fee, note);

            const detailsButton = document.createElement("button");
            detailsButton.type = "button";
            detailsButton.className = "comparison-btn";
            detailsButton.textContent = "View Details";

            detailsButton.addEventListener("click", function() {

                alert(
                    "Hospital Details\n\n" +
                    "Name: " + (hospital.hospitalName || "Not available") + "\n" +
                    "Address: " + (hospital.address || "Not available") + "\n" +
                    "City: " + (hospital.city || "Not available") + "\n" +
                    "State: " + (hospital.state || "Not available") + "\n" +
                    "Phone: " + (hospital.phoneNumber || "Not available") + "\n" +
                    "Consultation Fee: " + fee.textContent + "\n" +
                    "Website: " + (hospital.website || "Not available")
                );

            });

const servicesButton = document.createElement("button");

servicesButton.type = "button";
servicesButton.className = "comparison-btn";
servicesButton.textContent = "View Treatments";

servicesButton.addEventListener("click", function() {
    loadHospitalServices(hospital.id);
});


           card.append(
    icon,
    heading,
    location,
    address,
    phone,
    treatmentInfo,
    detailsButton,
    servicesButton
);
            hospitalContainer.appendChild(card);

        });

    }

  

    
    // HOSPITAL SEARCH, CITY FILTER AND FEE SORTING

    function filterAndSortHospitals() {

        const searchName = hospitalSearch.value.toLowerCase().trim();
        const searchCity = hospitalCityFilter.value.toLowerCase().trim();

        let filteredHospitals = allHospitals.filter(function(hospital) {

            const name = (hospital.hospitalName || "").toLowerCase();
            const city = (hospital.city || "").toLowerCase();

            return name.includes(searchName) &&
                   city.includes(searchCity);

        });

        if (hospitalFeeSort.value === "low-to-high") {

            filteredHospitals.sort(function(a, b) {
                return Number(a.consultationFee) - Number(b.consultationFee);
            });

        } else if (hospitalFeeSort.value === "high-to-low") {

            filteredHospitals.sort(function(a, b) {
                return Number(b.consultationFee) - Number(a.consultationFee);
            });

        }

        displayHospitals(filteredHospitals);

    }

    hospitalSearchButton.addEventListener("click", filterAndSortHospitals);

    hospitalSearch.addEventListener("input", filterAndSortHospitals);

    hospitalCityFilter.addEventListener("input", filterAndSortHospitals);

    hospitalFeeSort.addEventListener("change", filterAndSortHospitals);

    // LOAD HOSPITALS FROM DATABASE

    loadHospitals();

    // MEDICAL DONATION AND FINANCIAL ASSISTANCE

    const assistanceButtons = document.querySelectorAll(".assistance-btn");

    assistanceButtons.forEach(function(button) {

        button.addEventListener("click", function() {

            const card = button.closest(".assistance-card");
            const title = card.querySelector("h3").textContent;

            if (button.id === "request-assistance-btn") {

                alert(
                    "Request Financial Assistance\n\n" +
                    "You can apply for financial support for your medical treatment expenses.\n\n" +
                    "Please contact the hospital or relevant government office for application details."
                );

            } else if (button.id === "medical-donation-btn") {

                alert(
                    "Medical Donation ❤️\n\n" +
                    "You can support patients who need financial help for medical treatment.\n\n" +
                    "Please use a verified charitable organization for donations."
                );

            } else if (button.id === "my-requests-btn") {

                alert(
                    "My Assistance Requests\n\n" +
                    "No assistance requests have been submitted yet.\n\n" +
                    "This is a frontend demonstration."
                );

            }

        });

    });

    
// PATIENT LOGOUT FUNCTIONALITY

const logoutButton = document.getElementById("patient-logout-btn");

if (logoutButton) {

    logoutButton.addEventListener("click", async function() {

        try {

            const response = await fetch("/api/auth/logout", {
                method: "POST"
            });

            if (!response.ok) {
                throw new Error("Logout failed.");
            }

            // Clear patient browser session data
            sessionStorage.clear();

            // Clear browser history access to previous page
            alert("You have logged out successfully!");

            window.location.replace("/patient/login.html");

        } catch (error) {

            console.error("Logout error:", error);
            alert("Unable to logout. Please try again.");

        }

    });

}




});

// PATIENT SESSION CHECK

document.addEventListener("DOMContentLoaded", async function () {

    try {
        const response = await fetch("/api/auth/me");

        if (!response.ok) {
            window.location.replace("/patient/login.html");
            return;
        }

        const user = await response.json();

        if (user.role !== "ROLE_PATIENT") {
    if (user.role === "ROLE_DOCTOR") {
        window.location.replace("/doctor/dashboard.html");
    } else if (user.role === "ROLE_ADMIN") {
        window.location.replace("/admin/dashboard.html");
    } else {
        window.location.replace("/patient/login.html");
    }
}

    } catch (error) {
        console.error("Authentication check failed:", error);
        window.location.replace("/patient/login.html");
    }

});