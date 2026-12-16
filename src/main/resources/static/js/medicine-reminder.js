
document.addEventListener("DOMContentLoaded", function () {

    console.log("Medicine Reminder JavaScript Loaded Successfully!");

    const medicineCards = document.querySelectorAll(".medicine-card");

    medicineCards.forEach(function (card) {

        const markButton = card.querySelector(".mark-taken-btn");

        markButton.addEventListener("click", function () {

            const status = card.querySelector(".medicine-status");

            if (status.classList.contains("taken-status")) {
                return;
            }

            const confirmTaken = confirm(
                "Have you taken this medicine according to your prescription?"
            );

            if (confirmTaken) {
                // UPDATE MEDICINE SUMMARY COUNTS

                const takenCount = document.getElementById("taken-count");
                const pendingCount = document.getElementById("pending-count");
                const missedCount = document.getElementById("missed-count");

                if (status.classList.contains("pending-status")) {
                    pendingCount.textContent = Number(pendingCount.textContent) - 1;
                }

                if (status.classList.contains("missed-status")) {
                    missedCount.textContent = Number(missedCount.textContent) - 1;
                }

                takenCount.textContent = Number(takenCount.textContent) + 1;

                status.textContent = "Taken";

                status.className = "medicine-status taken-status";

                markButton.textContent = "Already Taken ✔";

                markButton.disabled = true;

                alert("Medicine marked as Taken successfully!");

            }

        });

    });

});
