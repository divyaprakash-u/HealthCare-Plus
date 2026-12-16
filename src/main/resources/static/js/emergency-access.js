
document.addEventListener("DOMContentLoaded", function () {

    console.log("Emergency Access JavaScript Loaded Successfully!");

    const summaryButton = document.getElementById("view-emergency-summary-btn");

    summaryButton.addEventListener("click", function () {

        alert(
            "PATIENT EMERGENCY SUMMARY\n\n" +
            "Patient Name: Arun Kumar\n" +
            "Age: 25 Years\n" +
            "Blood Group: O Positive (O+)\n" +
            "Allergies: Penicillin (Sample)\n" +
            "Medical Conditions: Asthma (Sample)\n" +
            "Current Medication: Sample medication information\n" +
            "Emergency Contact: 98765 43210 (Sample)"
        );

    });

});
