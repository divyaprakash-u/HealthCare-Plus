
// ADMIN LOGIN FORM

const adminLoginForm = document.getElementById("admin-login-form");

if (adminLoginForm) {

    adminLoginForm.addEventListener("submit", async function(event) {

        event.preventDefault();

        const adminEmail = document.getElementById("admin-email").value.trim();
        const adminPassword = document.getElementById("admin-password").value;

        if (!adminEmail || !adminPassword) {
            alert("Please enter your email and password.");
            return;
        }

        try {

            const response = await fetch("/api/admin/login", {
                method: "POST",
                headers: {
                    "Content-Type": "application/json"
                },
                body: JSON.stringify({
                    email: adminEmail,
                    password: adminPassword
                })
            });

            const message = await response.text();

            if (!response.ok) {
                throw new Error(message || "Invalid admin email or password.");
            }

            alert("Admin login successful!");

            window.location.replace("/admin/dashboard.html");

        } catch (error) {

            console.error("Admin login error:", error);

            alert(error.message || "Unable to login. Please try again.");

        }

    });

}


// ADMIN FORGOT PASSWORD

const adminForgotPassword =
    document.getElementById("admin-forgot-password");

if (adminForgotPassword) {

    adminForgotPassword.addEventListener("click", function(event) {

        event.preventDefault();

        const adminEmail =
            document.getElementById("admin-email").value.trim();

        if (!adminEmail) {

            alert("Please enter your administrator email address first.");
            return;

        }

        alert(
            "Password recovery is not available yet.\n\n" +
            "Please contact the system administrator."
        );

    });

}
