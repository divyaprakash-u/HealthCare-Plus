
// LIGHT AND DARK THEME SWITCHING

const themeButton = document.getElementById("theme-toggle");

// Load previously selected theme
const savedTheme = localStorage.getItem("healthcare-theme") || "light";

document.body.setAttribute("data-theme", savedTheme);

// Update button text
function updateThemeButton(theme) {
    if (theme === "dark") {
        themeButton.textContent = "☀️ Light";
    } else {
        themeButton.textContent = "🌙 Dark";
    }
}

updateThemeButton(savedTheme);

// Switch theme when button is clicked
themeButton.addEventListener("click", function () {

    const currentTheme = document.body.getAttribute("data-theme");

    const newTheme = currentTheme === "dark" ? "light" : "dark";

    document.body.setAttribute("data-theme", newTheme);

    localStorage.setItem("healthcare-theme", newTheme);

    updateThemeButton(newTheme);

});
