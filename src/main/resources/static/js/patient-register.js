
console.log("Patient Registration JavaScript Loaded");

const patientRegisterForm = document.getElementById(
    "patient-register-form"
);

if (patientRegisterForm) {

    patientRegisterForm.addEventListener("submit", async function (event) {

        event.preventDefault();

        const fullName = document.getElementById("fullName").value.trim();
        const email = document.getElementById("registerEmail").value.trim();
        const phone = document.getElementById("phone").value.trim();
        const dob = document.getElementById("dob").value;
        const gender = document.getElementById("gender").value;
        const password = document.getElementById("registerPassword").value;
        const confirmPassword = document.getElementById("confirmPassword").value;

        if (!fullName || !email || !phone || !dob || !gender || !password || !confirmPassword) {
            alert("Please fill in all required fields.");
            return;
        }

        if (!/^[0-9]{10}$/.test(phone)) {
            alert("Please enter a valid 10-digit phone number.");
            return;
        }

        if (password !== confirmPassword) {
            alert("Passwords do not match!");
            return;
        }

        try {

            const response = await fetch("/api/patients/register", {
                method: "POST",
                headers: {
                    "Content-Type": "application/json"
                },
                body: JSON.stringify({
                    fullName: fullName,
                    email: email,
                    phoneNumber: phone,
                    dateOfBirth: dob,
                    gender: gender,
                    password: password,
                    confirmPassword: confirmPassword
                })
            });

            const message = await response.text();

            if (!response.ok) {
                throw new Error(message || "Registration failed.");
            }

            alert(message + " Please login.");

            window.location.assign("/patient/login.html");

        } catch (error) {

            console.error("Registration error:", error);
            alert(error.message || "Unable to register. Please try again.");

        }

    });

}
