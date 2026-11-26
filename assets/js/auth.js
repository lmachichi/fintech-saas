
// ========================================
// AUTHENTIFICATION - CONNEXION
// ========================================

// Récupérer le formulaire HTML
const loginForm = document.getElementById("loginForm");

// Écouter la soumission du formulaire
loginForm.addEventListener("submit", async function(event) {

    // Empêcher le rechargement automatique de la page
    event.preventDefault();

    // Récupérer les valeurs saisies
    const email = document.getElementById("email").value.trim();
    const password = document.getElementById("password").value;

    // Récupérer les éléments d'affichage
    const loginError = document.getElementById("loginError");
    const loginButton = document.getElementById("loginButton");

    // Réinitialiser le message d'erreur
    loginError.textContent = "";

    // Désactiver le bouton pendant la connexion
    loginButton.disabled = true;
    loginButton.textContent = "Connexion en cours...";

    try {

        // Envoyer les identifiants au backend
        const response = await apiPost("/auth/login", {
            email: email,
            password: password
        });

        // Enregistrer le JWT
        localStorage.setItem("token", response.accessToken);

        // Rediriger vers le Dashboard
        window.location.replace("pages/dashboard.html");

    } catch (error) {

        // Afficher l'erreur retournée par l'API
        loginError.textContent = error.message;

    } finally {

        // Réactiver le bouton
        loginButton.disabled = false;
        loginButton.textContent = "Se connecter";
    }
});
