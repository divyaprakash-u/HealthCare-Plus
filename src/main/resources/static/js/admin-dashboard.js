
// ADMIN DASHBOARD LOGOUT FUNCTIONALITY

const adminLogoutButton = document.getElementById("admin-logout-btn");

if (adminLogoutButton) {

    adminLogoutButton.addEventListener("click", async function() {

        try {

            const response = await fetch("/api/auth/logout", {
                method: "POST"
            });

            if (!response.ok) {
                throw new Error("Logout failed.");
            }

            sessionStorage.clear();

            alert("You have logged out successfully!");

            window.location.replace("/admin/login.html");

        } catch (error) {

            console.error("Admin logout error:", error);
            alert("Unable to logout. Please try again.");

        }

    });

}
// ADMIN SESSION CHECK

document.addEventListener("DOMContentLoaded", async function () {

    try {

        const response = await fetch("/api/auth/me");

        if (!response.ok) {
            window.location.replace("/admin/login.html");
            return;
        }

        const user = await response.json();

        if (user.role !== "ROLE_ADMIN") {

            if (user.role === "ROLE_PATIENT") {
                window.location.replace("/patient/dashboard.html");
            }
            else if (user.role === "ROLE_DOCTOR") {
                window.location.replace("/doctor/dashboard.html");
            }
            else {
                window.location.replace("/admin/login.html");
            }

        }

    } catch (error) {

        console.error("Admin authentication check failed:", error);
        window.location.replace("/admin/login.html");

    }

});