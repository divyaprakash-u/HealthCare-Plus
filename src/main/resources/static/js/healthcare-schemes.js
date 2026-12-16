
document.addEventListener("DOMContentLoaded", function () {

    console.log("Healthcare Schemes JavaScript Loaded Successfully!");

    const schemeButtons = document.querySelectorAll(".scheme-details-btn");

    const schemeDetails = [
        {
            title: "Ayushman Bharat – PM-JAY",
            description:
                "A central government health assurance scheme for eligible families. It provides cashless hospitalisation benefits at empanelled hospitals, subject to scheme rules."
        },
        {
            title: "Chief Minister's Comprehensive Health Insurance Scheme",
            description:
                "A Tamil Nadu government health insurance programme for eligible beneficiaries. Covered treatments and benefits depend on the current scheme guidelines."
        },
        {
            title: "Pradhan Mantri Bhartiya Janaushadhi Pariyojana",
            description:
                "A government initiative that makes quality generic medicines available through dedicated Janaushadhi Kendras."
        }
    ];

    schemeButtons.forEach(function (button, index) {

        button.addEventListener("click", function () {

            const scheme = schemeDetails[index];

            if (scheme) {
                alert(
                    scheme.title + "\n\n" +
                    scheme.description + "\n\n" +
                    "Please check the official government website for current eligibility and benefits."
                );
            }

        });

    });

});
