
// ======================================
// PATIENT PROFILE MANAGEMENT
// ======================================

const profileForm = document.getElementById("profile-edit-form");

const profileMessage = document.getElementById("profile-message");

let originalProfile = null;


// ======================================
// LOAD PATIENT PROFILE
// ======================================

async function loadPatientProfile() {

    try {

        const response = await fetch("/api/patients/profile", {
            method: "GET",
            credentials: "include"
        });

        if (response.status === 401 || response.status === 403) {
            alert("Please login as a patient to view your profile.");
            window.location.href = "login.html";
            return;
        }

        if (!response.ok) {
            throw new Error("Unable to load patient profile.");
        }

        const patient = await response.json();

        originalProfile = patient;

        // Display personal information

        document.getElementById("profile-name").textContent =
            patient.fullName;

        document.getElementById("profile-dob").textContent =
            patient.dateOfBirth || "Not provided";

        document.getElementById("profile-gender").textContent =
            patient.gender || "Not provided";

        document.getElementById("profile-age").textContent =
            calculateAge(patient.dateOfBirth);

        // Display contact information

        document.getElementById("profile-email").textContent =
            patient.email;

        document.getElementById("profile-phone").textContent =
            patient.phoneNumber;

        // Fill edit form

        document.getElementById("edit-name").value =
            patient.fullName;

        document.getElementById("edit-email").value =
            patient.email;

        document.getElementById("edit-phone").value =
            patient.phoneNumber;

        document.getElementById("edit-dob").value =
            patient.dateOfBirth || "";

        document.getElementById("edit-gender").value =
            patient.gender || "";

        // Account information

        document.getElementById("profile-id").textContent =
            "HC-PAT-" + patient.id;

        document.getElementById("profile-created").textContent =
            new Date(patient.createdAt).toLocaleDateString("en-IN");

    }

    catch (error) {

        console.error("Profile loading error:", error);

        profileMessage.textContent =
            "Unable to load profile. Please try again.";

    }

}


// ======================================
// CALCULATE AGE
// ======================================

function calculateAge(dateOfBirth) {

    if (!dateOfBirth) {
        return "Not provided";
    }

    const birthDate = new Date(dateOfBirth + "T00:00:00");
    const today = new Date();

    let age = today.getFullYear() - birthDate.getFullYear();

    const monthDifference =
        today.getMonth() - birthDate.getMonth();

    if (
        monthDifference < 0 ||
        (monthDifference === 0 &&
         today.getDate() < birthDate.getDate())
    ) {
        age--;
    }

    return age + " Years";

}


// ======================================
// UPDATE PATIENT PROFILE
// ======================================

profileForm.addEventListener("submit", async function(event) {

    event.preventDefault();

    const name =
        document.getElementById("edit-name").value.trim();

    const phone =
        document.getElementById("edit-phone").value.trim();

    const dateOfBirth =
        document.getElementById("edit-dob").value;

    const gender =
        document.getElementById("edit-gender").value;


    // Frontend validation

    if (!name || !phone || !dateOfBirth || !gender) {

        profileMessage.textContent =
            "Please fill in all required fields.";

        return;
    }

    if (!/^[0-9]{10}$/.test(phone)) {

        profileMessage.textContent =
            "Enter a valid 10-digit phone number.";

        return;
    }

    const profileData = {
        fullName: name,
        phoneNumber: phone,
        dateOfBirth: dateOfBirth,
        gender: gender
    };


    try {

        const saveButton =
            document.getElementById("save-profile-btn");

        saveButton.disabled = true;
        saveButton.textContent = "Saving...";

        const response = await fetch("/api/patients/profile", {

            method: "PUT",

            credentials: "include",

            headers: {
                "Content-Type": "application/json"
            },

            body: JSON.stringify(profileData)

        });

        const result = await response.json();

        if (!response.ok) {

            if (response.status === 400) {

                throw new Error(
                    result.message || "Please check your entered details."
                );

            }

            if (response.status === 401 || response.status === 403) {

                throw new Error(
                    "Your session has expired. Please login again."
                );

            }

            throw new Error(
                result.message || "Profile update failed."
            );

        }

        originalProfile = result;

        // Update displayed information

        document.getElementById("profile-name").textContent =
            result.fullName;

        document.getElementById("profile-phone").textContent =
            result.phoneNumber;

        document.getElementById("profile-dob").textContent =
            result.dateOfBirth;

        document.getElementById("profile-gender").textContent =
            result.gender;

        document.getElementById("profile-age").textContent =
            calculateAge(result.dateOfBirth);

        profileMessage.textContent =
            "Profile updated successfully!";

    }

    catch (error) {

        console.error("Profile update error:", error);

        profileMessage.textContent = error.message;

    }

    finally {

        const saveButton =
            document.getElementById("save-profile-btn");

        saveButton.disabled = false;
        saveButton.textContent = "Save Changes";

    }

});


// ======================================
// RESET PROFILE FORM
// ======================================

profileForm.addEventListener("reset", function() {

    setTimeout(function() {

        if (!originalProfile) {
            return;
        }

        document.getElementById("edit-name").value =
            originalProfile.fullName;

        document.getElementById("edit-email").value =
            originalProfile.email;

        document.getElementById("edit-phone").value =
            originalProfile.phoneNumber;

        document.getElementById("edit-dob").value =
            originalProfile.dateOfBirth || "";

        document.getElementById("edit-gender").value =
            originalProfile.gender || "";

        profileMessage.textContent = "";

    }, 0);

});


// ======================================
// PATIENT LOGOUT
// ======================================

const profileLogoutBtn =
    document.getElementById("profile-logout-btn");

if (profileLogoutBtn) {

    profileLogoutBtn.addEventListener("click", async function() {

        const confirmLogout =
            confirm("Are you sure you want to logout?");

        if (!confirmLogout) {
            return;
        }

        try {

            const response = await fetch("/api/auth/logout", {

                method: "POST",

                credentials: "include"

            });

            if (!response.ok) {
                throw new Error("Logout failed.");
            }

            alert("You have been logged out successfully!");

            window.location.href = "login.html";

        }

        catch (error) {

            console.error("Logout error:", error);

            alert("Unable to logout. Please try again.");

        }

    });

}


// ======================================
// LOAD PROFILE WHEN PAGE OPENS
// ======================================

loadPatientProfile();
