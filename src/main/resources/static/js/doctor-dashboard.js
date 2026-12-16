
// DOCTOR DASHBOARD PROFILE

const doctorName = sessionStorage.getItem("doctorName");
const doctorSpecialization = sessionStorage.getItem("doctorSpecialization");

const doctorNameElement = document.getElementById("logged-doctor-name");
const doctorSpecializationElement = document.getElementById("logged-doctor-specialization");

if (doctorNameElement && doctorName) {
    doctorNameElement.textContent = doctorName;
}

if (doctorSpecializationElement && doctorSpecialization) {
    doctorSpecializationElement.textContent = doctorSpecialization;
}
// UPDATE DOCTOR WELCOME MESSAGE

const welcomeNameElement = document.getElementById(
    "logged-doctor-welcome-name"
);

if (welcomeNameElement && doctorName) {
    welcomeNameElement.textContent = doctorName;
}


// DOCTOR LOGOUT FUNCTIONALITY

const doctorLogoutButton = document.getElementById("doctor-logout-btn");

if (doctorLogoutButton) {

    doctorLogoutButton.addEventListener("click", async function() {

        try {

            const response = await fetch("/api/auth/logout", {
                method: "POST"
            });

            if (!response.ok) {
                throw new Error("Logout failed.");
            }

            // Clear doctor browser session data
            sessionStorage.clear();

            alert("You have logged out successfully!");

            window.location.replace("/doctor/login.html");

        } catch (error) {

            console.error("Doctor logout error:", error);
            alert("Unable to logout. Please try again.");

        }

    });

}
// DOCTOR SESSION CHECK

document.addEventListener("DOMContentLoaded", async function () {

    try {

        const response = await fetch("/api/auth/me");

        if (!response.ok) {
            window.location.replace("/doctor/login.html");
            return;
        }

        const user = await response.json();

        if (user.role !== "ROLE_DOCTOR") {

            if (user.role === "ROLE_PATIENT") {
                window.location.replace("/patient/dashboard.html");
            } 
            else if (user.role === "ROLE_ADMIN") {
                window.location.replace("/admin/dashboard.html");
            } 
            else {
                window.location.replace("/doctor/login.html");
            }

        }

    } catch (error) {

        console.error("Doctor authentication check failed:", error);
        window.location.replace("/doctor/login.html");

    }

});