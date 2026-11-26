
// ========================================
// AUTHENTIFICATION - CONNEXION
// ========================================

// Vérifier si le formulaire de connexion existe
const loginForm = document.getElementById("loginForm");

if (loginForm) {

    // Écouter la soumission du formulaire
    loginForm.addEventListener("submit", async function(event) {

        // Empêcher le rechargement automatique
        event.preventDefault();

        // Récupérer les identifiants
        const email = document.getElementById("email").value.trim();
        const password = document.getElementById("password").value;

        // Récupérer les éléments HTML
        const loginError = document.getElementById("loginError");
        const loginButton = document.getElementById("loginButton");

        // Réinitialiser le message
        loginError.textContent = "";

        // Désactiver le bouton
        loginButton.disabled = true;
        loginButton.textContent = "Connexion en cours...";

        try {

            // Appeler le backend
            const response = await apiPost("/auth/login", {
                email: email,
                password: password
            });

            // Enregistrer le JWT
            localStorage.setItem("token", response.accessToken);

            // Rediriger vers le Dashboard
            window.location.replace("pages/dashboard.html");

        } catch (error) {

            // Afficher l'erreur
            loginError.textContent = error.message;

        } finally {

            // Réactiver le bouton
            loginButton.disabled = false;
            loginButton.textContent = "Se connecter";
        }
    });
}
