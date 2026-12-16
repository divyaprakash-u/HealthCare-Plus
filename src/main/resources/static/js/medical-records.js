
document.addEventListener("DOMContentLoaded", function () {

    console.log("Medical Records JavaScript Loaded Successfully!");

    const viewButtons = document.querySelectorAll(".view-record-btn");

    viewButtons.forEach(function (button) {

        button.addEventListener("click", function () {

            const recordCard = button.closest(".medical-record-card");

            const recordDetails = recordCard.innerText;

            alert(recordDetails);

        });

    });

    // DOWNLOAD MEDICAL REPORT

    viewButtons.forEach(function (button) {

        const downloadButton = document.createElement("button");

        downloadButton.type = "button";
        downloadButton.textContent = "Download Report";
        downloadButton.className = "download-record-btn";

        button.parentElement.appendChild(downloadButton);

        downloadButton.addEventListener("click", function () {

            const recordCard = button.closest(".medical-record-card");

            const reportDetails = recordCard.innerText;

            const file = new Blob(
                [reportDetails],
                { type: "text/plain" }
            );

            const downloadLink = document.createElement("a");

            downloadLink.href = URL.createObjectURL(file);
            downloadLink.download = "Medical-Report.txt";

            downloadLink.click();

            URL.revokeObjectURL(downloadLink.href);

        });

    });


});
