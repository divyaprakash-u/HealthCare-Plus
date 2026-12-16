
// DOCTOR REGISTRATION FORM

const doctorRegisterForm = document.getElementById("doctor-register-form");
const hospitalDropdown = document.getElementById("hospitalId");

// LOAD ACTIVE HOSPITALS
async function loadHospitals() {

    try {

        const response = await fetch("/api/hospitals");

        if (!response.ok) {
            throw new Error("Unable to load hospitals.");
        }

        const hospitals = await response.json();

        hospitalDropdown.innerHTML =
            '<option value="">Select your hospital</option>';

        const activeHospitals = hospitals.filter(
            hospital => hospital.active === true
        );

        activeHospitals.forEach(hospital => {

            const option = document.createElement("option");

            option.value = hospital.id;
            option.textContent = hospital.hospitalName;

            hospitalDropdown.appendChild(option);

        });

        if (activeHospitals.length === 0) {

            hospitalDropdown.innerHTML =
                '<option value="">No active hospitals available</option>';

        }

    } catch (error) {

        console.error("Hospital Loading Error:", error);

        hospitalDropdown.innerHTML =
            '<option value="">Unable to load hospitals</option>';

    }

}

// LOAD HOSPITALS WHEN PAGE OPENS
loadHospitals();


// DOCTOR REGISTRATION
doctorRegisterForm.addEventListener("submit", async function (event) {

    event.preventDefault();

    const fullName = document.getElementById("fullName").value.trim();
    const email = document.getElementById("email").value.trim();
    const phoneNumber = document.getElementById("phoneNumber").value.trim();
    const specialization = document.getElementById("specialization").value.trim();
    const qualification = document.getElementById("qualification").value.trim();
    const password = document.getElementById("password").value;
    const confirmPassword = document.getElementById("confirmPassword").value;
    const hospitalId = hospitalDropdown.value;

    if (password !== confirmPassword) {
        alert("Passwords do not match.");
        return;
    }

    if (!hospitalId) {
        alert("Please select a hospital.");
        return;
    }

    try {

        const response = await fetch("/api/doctors/register", {

            method: "POST",

            headers: {
                "Content-Type": "application/json"
            },

            body: JSON.stringify({

                fullName: fullName,
                email: email,
                phoneNumber: phoneNumber,
                specialization: specialization,
                qualification: qualification,
                password: password,
                confirmPassword: confirmPassword,
                hospitalId: Number(hospitalId)

            })

        });

        const message = await response.text();

        if (response.ok) {

            alert(message);

            window.location.href = "login.html";

        } else {

            alert(message);

        }

    } catch (error) {

        console.error("Doctor Registration Error:", error);

        alert("Unable to connect to the server. Please try again.");

    }

});
