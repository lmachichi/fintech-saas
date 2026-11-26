
/**
 * ========================================
 * GESTION DES COMPTES
 * ========================================
 */

// ========================================
// 1. RÉCUPÉRER LES COMPTES DEPUIS LE BACKEND
// ========================================

async function loadAccounts() {

    const accountsList = document.getElementById("accountsList");

    try {

        // Appeler GET /api/accounts.
        const accounts = await apiGet("/accounts");

        // Vérifier si aucun compte n'existe.
        if (accounts.length === 0) {

            accountsList.innerHTML = `
                <p class="text-muted">
                    Aucun compte enregistré pour le moment.
                </p>
            `;

            return;
        }

        // Construire l'affichage des comptes.
        accountsList.innerHTML = accounts.map(account => `

            <div class="border rounded p-3 mb-3">

                <h6>${account.name}</h6>

                <p class="mb-1">
                    Type : ${account.type}
                </p>

                <p class="mb-1">
                    Devise : ${account.currency}
                </p>

                <p class="mb-1">
                    Solde initial : ${account.initialBalance}
                </p>

                <p class="mb-1">
                    Solde actuel : ${account.currentBalance}
                </p>

                <span class="badge bg-success">
                    ${account.status}
                </span>

            </div>

        `).join("");

    } catch (error) {

        console.error("Erreur lors du chargement des comptes :", error);

        accountsList.innerHTML = `
            <p class="text-danger">
                Impossible de récupérer les comptes.
            </p>
        `;
    }
}


// ========================================
// 2. CHARGER LES COMPTES AU DÉMARRAGE
// ========================================

loadAccounts();


/**
 * ========================================
 * 3. CRÉER UN NOUVEAU COMPTE
 * ========================================
 */

const accountForm = document.getElementById("accountForm");

accountForm.addEventListener("submit", async function(event) {

    // Empêcher le rechargement automatique de la page.
    event.preventDefault();

    // Récupérer les éléments HTML.
    const accountError = document.getElementById("accountError");
    const accountSuccess = document.getElementById("accountSuccess");
    const saveAccountButton = document.getElementById("saveAccountButton");

    // Récupérer les valeurs du formulaire.
    const name = document.getElementById("accountName").value.trim();
    const type = document.getElementById("accountType").value;
    const currency = document.getElementById("accountCurrency").value;
    const initialBalance = Number(document.getElementById("initialBalance").value);

    // Préparer les messages.
    accountError.textContent = "";
    accountSuccess.textContent = "";

    // Désactiver le bouton pendant la requête.
    saveAccountButton.disabled = true;
    saveAccountButton.textContent = "Création en cours...";

    try {

        // Envoyer les données au backend.
        const response = await apiPost("/accounts", {
            name: name,
            type: type,
            currency: currency,
            initialBalance: initialBalance
        });

        console.log("Compte créé :", response);

        // Afficher le succès.
        accountSuccess.textContent = "Compte créé avec succès !";

        // Réinitialiser le formulaire.
        accountForm.reset();

        // Recharger la liste des comptes.
        await loadAccounts();

    } catch (error) {

        console.error("Erreur lors de la création :", error);

        accountError.textContent = error.message;

    } finally {

        // Réactiver le bouton.
        saveAccountButton.disabled = false;
        saveAccountButton.textContent = "Créer le compte";

    }

});

