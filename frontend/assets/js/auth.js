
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







// ========================================
// AUTHENTIFICATION - INSCRIPTION
// ========================================

// Vérifier si le formulaire d'inscription existe
const signupForm = document.getElementById("signupForm");

if (signupForm) {

    signupForm.addEventListener("submit", async function(event) {

        // Empêcher le rechargement automatique
        event.preventDefault();

        // Récupérer les informations du formulaire
        const companyName = document.getElementById("companyName").value.trim();
        const ownerName = document.getElementById("name").value.trim();
        const ownerEmail = document.getElementById("email").value.trim();
        const password = document.getElementById("password").value;
        const confirmPassword = document.getElementById("confirmPassword").value;

        // Récupérer les éléments HTML
        const signupError = document.getElementById("signupError");
        const signupButton = document.getElementById("signupButton");

        // Réinitialiser le message
        signupError.textContent = "";
        signupError.style.color = "";

        // Vérifier la confirmation du mot de passe
        if (password !== confirmPassword) {
            signupError.textContent = "Les mots de passe ne correspondent pas.";
            return;
        }

        // Vérifier la longueur du mot de passe
        if (password.length < 8 || password.length > 72) {
            signupError.textContent = "Le mot de passe doit contenir entre 8 et 72 caractères.";
            return;
        }

        // Désactiver le bouton
        const originalButtonContent = signupButton.innerHTML;

        signupButton.disabled = true;
        signupButton.textContent = "Création du compte...";

        try {

            // Appeler le backend Spring Boot
            const response = await apiPost("/tenants", {

                name: companyName,
                ownerName: ownerName,
                ownerEmail: ownerEmail,
                ownerPassword: password

            });

            // Afficher la confirmation
            signupError.style.color = "#16a34a";

            signupError.textContent =
                "Votre compte a été créé avec succès ! Vous pouvez maintenant vous connecter.";

            // Rediriger vers la connexion après confirmation
            signupButton.textContent = "Compte créé !";
            signupButton.disabled = true;

        } catch (error) {

            // Afficher l'erreur retournée par le backend
            signupError.style.color = "#dc2626";
            signupError.textContent = error.message;

            // Réactiver le bouton
            signupButton.disabled = false;
            signupButton.innerHTML = originalButtonContent;
        }
    });
}

