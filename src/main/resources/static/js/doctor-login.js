
// DOCTOR LOGIN FORM

const doctorLoginForm = document.getElementById("doctor-login-form");

if (doctorLoginForm) {

    doctorLoginForm.addEventListener("submit", async function (event) {

        event.preventDefault();

        const email = document.getElementById("doctor-email").value.trim();
        const password = document.getElementById("doctor-password").value;

        if (email === "" || password === "") {
            alert("Please enter your email and password.");
            return;
        }

        try {

            const response = await fetch("/api/doctors/login", {

                method: "POST",

                headers: {
                    "Content-Type": "application/json"
                },

                body: JSON.stringify({
                    email: email,
                    password: password
                })

            });

            const data = await response.json();

            if (response.ok) {

                sessionStorage.setItem("doctorName", data.fullName);
                sessionStorage.setItem("doctorSpecialization", data.specialization);

                alert(data.message);

                window.location.replace("/doctor/dashboard.html");

            } else {

                alert(data.message || "Invalid email or password.");

            }

        } catch (error) {

            console.error("Doctor Login Error:", error);

            alert("Unable to connect to the server. Please try again.");

        }

    });

}
