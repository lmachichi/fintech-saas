
// ========================================
// PROTECTION DES PAGES PRIVÉES
// ========================================

// Vérifier si l'utilisateur ouvre une page privée
const isProtectedPage = window.location.pathname.includes("/pages/");

// Vérifier si un token existe
const token = localStorage.getItem("token");

// Rediriger vers la connexion si aucun token n'existe
if (isProtectedPage && !token) {
    window.location.replace("../login.html");
}

// ========================================
// GESTION DU THÈME CLAIR / SOMBRE
// ========================================

// Récupérer les éléments HTML.
const themeToggle = document.getElementById("themeToggle");
const themeIcon = document.getElementById("themeIcon");
const htmlElement = document.documentElement;


// ========================================
// 1. RÉCUPÉRER LE THÈME ENREGISTRÉ
// ========================================

const savedTheme = localStorage.getItem("theme");

// Appliquer le thème enregistré.
// Si aucun thème n'est enregistré, utiliser le thème sombre.
const initialTheme = savedTheme || "dark";

htmlElement.setAttribute("data-theme", initialTheme);


// ========================================
// 2. METTRE À JOUR L'ICÔNE
// ========================================

function updateThemeIcon(theme) {

    // Vérifier que l'icône existe sur cette page.
    if (!themeIcon) {
        return;
    }

    if (theme === "dark") {

        themeIcon.textContent = "☀️";

    } else {

        themeIcon.textContent = "🌙";

    }
}


// Mettre à jour l'icône au chargement.
updateThemeIcon(initialTheme);


// ========================================
// 3. ÉCOUTER LE CLIC SUR LE BOUTON
// ========================================

// Certaines pages ne possèdent pas de bouton de thème.
// On ajoute l'événement uniquement si le bouton existe.

if (themeToggle) {

    themeToggle.addEventListener("click", function () {

        const currentTheme =
            htmlElement.getAttribute("data-theme");

        const newTheme =
            currentTheme === "light" ? "dark" : "light";

        // Appliquer le nouveau thème.
        htmlElement.setAttribute("data-theme", newTheme);

        // Enregistrer le choix.
        localStorage.setItem("theme", newTheme);

        // Mettre à jour l'icône.
        updateThemeIcon(newTheme);

    });
}

// ========================================
// PWA - SERVICE WORKER
// ========================================

if ("serviceWorker" in navigator) {
    window.addEventListener("load", () => {
        navigator.serviceWorker
            .register("/service-worker.js")
            .then(registration => {
                console.log(
                    "PWA : Service Worker enregistré",
                    registration.scope
                );
            })
            .catch(error => {
                console.error(
                    "PWA : Erreur Service Worker",
                    error
                );
            });
    });
}


// ========================================
// MOBILE NAVIGATION DRAWER
// ========================================

const drawerToggle = document.getElementById("drawerToggle");
const drawerOverlay = document.getElementById("drawerOverlay");
const sidebar = document.querySelector(".sidebar");

// Ouvrir le menu
function openDrawer() {

    if (!sidebar || !drawerOverlay) return;

    sidebar.classList.add("open");
    drawerOverlay.classList.add("active");

    document.body.classList.add("drawer-open");

    drawerToggle?.setAttribute("aria-expanded", "true");
}

// Fermer le menu
function closeDrawer() {

    if (!sidebar || !drawerOverlay) return;

    sidebar.classList.remove("open");
    drawerOverlay.classList.remove("active");

    document.body.classList.remove("drawer-open");

    drawerToggle?.setAttribute("aria-expanded", "false");
}

// Écouter le bouton ☰
if (drawerToggle) {

    drawerToggle.addEventListener("click", function () {

        if (sidebar.classList.contains("open")) {
            closeDrawer();
        } else {
            openDrawer();
        }

    });

}

// Fermer en cliquant sur le fond sombre
if (drawerOverlay) {

    drawerOverlay.addEventListener("click", closeDrawer);

}

// Fermer avec la touche Échap
document.addEventListener("keydown", function (event) {

    if (event.key === "Escape") {
        closeDrawer();
    }

});
