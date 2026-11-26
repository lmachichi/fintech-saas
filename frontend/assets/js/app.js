// ========================================
// GESTION DU THÈME CLAIR / SOMBRE
// ========================================

const themeToggle = document.getElementById("themeToggle");
const themeIcon = document.getElementById("themeIcon");
const htmlElement = document.documentElement;

// Récupérer le thème enregistré
const savedTheme = localStorage.getItem("theme");

// Appliquer le thème enregistré
if (savedTheme) {
    htmlElement.setAttribute("data-theme", savedTheme);
    updateThemeIcon(savedTheme);
}

// Écouter le clic sur le bouton
themeToggle.addEventListener("click", function () {

    const currentTheme = htmlElement.getAttribute("data-theme");

    const newTheme = currentTheme === "light" ? "dark" : "light";

    htmlElement.setAttribute("data-theme", newTheme);

    localStorage.setItem("theme", newTheme);

    updateThemeIcon(newTheme);
});

// Mettre à jour l'icône
function updateThemeIcon(theme) {

    if (theme === "dark") {
        themeIcon.textContent = "☀️";
    } else {
        themeIcon.textContent = "🌙";
    }
}