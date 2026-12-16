
// PATIENT LOGIN FORM

const patientLoginForm = document.getElementById("patient-login-form");

if (patientLoginForm) {

    patientLoginForm.addEventListener("submit", async function (event) {

        event.preventDefault();

        const email = document.getElementById("email").value.trim();
        const password = document.getElementById("password").value.trim();

        if (email === "" || password === "") {
            alert("Please enter your email and password.");
            return;
        }

        try {

            const response = await fetch("/api/patients/login", {

                method: "POST",

                headers: {
                    "Content-Type": "application/json"
                },

                body: JSON.stringify({
                    email: email,
                    password: password
                })

            });

            const message = await response.text();

            if (response.ok) {

                alert(message);

                window.location.replace("/patient/dashboard.html");

            } else {

                alert(message);

            }

        } catch (error) {

            console.error("Login Error:", error);

            alert("Unable to connect to the server. Please try again.");

        }

    });

}
