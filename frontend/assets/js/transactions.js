
// ========================================
// FINTECH - GESTION DES TRANSACTIONS
// ========================================

console.log("TRANSACTIONS.JS - VERSION AVEC ENREGISTREMENT");

// ========================================
// 1. RÉCUPÉRATION DES ÉLÉMENTS HTML
// ========================================

const transactionType = document.getElementById("transactionType");
const transactionAccount = document.getElementById("transactionAccount");
const transactionCategory = document.getElementById("transactionCategory");

const transactionForm = document.getElementById("transactionForm");
const transactionAmount = document.getElementById("transactionAmount");
const transactionDescription = document.getElementById("transactionDescription");
const transactionDate = document.getElementById("transactionDate");

const transactionError = document.getElementById("transactionError");
const transactionSuccess = document.getElementById("transactionSuccess");

const transactionsList = document.getElementById("transactionsList");
const saveTransactionButton = document.getElementById("saveTransactionButton");

// ========================================
// 2. VARIABLES
// ========================================

let accounts = [];
let categories = [];
let transactions = [];

// ========================================
// 3. CHARGER LES COMPTES
// ========================================

async function loadAccounts() {

    try {

        accounts = await apiGet("/accounts");

        console.log("Comptes récupérés :", accounts);

        transactionAccount.innerHTML =
            '<option value="">Sélectionner un compte</option>';

        accounts
            .filter(account => account.status === "ACTIVE")
            .forEach(account => {

                const option = document.createElement("option");

                option.value = account.id;

                option.textContent =
                    `${account.name} (${account.currency})`;

                transactionAccount.appendChild(option);

            });

    } catch (error) {

        console.error(
            "Erreur lors du chargement des comptes :",
            error.message
        );

    }

}

// ========================================
// 4. CHARGER LES CATÉGORIES
// ========================================

async function loadCategories() {

    try {

        categories = await apiGet("/categories");

        console.log("Catégories récupérées :", categories);

        filterCategories();

    } catch (error) {

        console.error(
            "Erreur lors du chargement des catégories :",
            error.message
        );

    }

}

// ========================================
// 5. FILTRER LES CATÉGORIES
// ========================================

function filterCategories() {

    const selectedType = transactionType.value;

    console.log("Type sélectionné :", selectedType);

    transactionCategory.innerHTML =
        '<option value="">Sélectionner une catégorie</option>';

    // Ne rien afficher si aucun type n'est sélectionné.
    if (!selectedType) {
        return;
    }

    // Filtrer les catégories selon le type choisi.
    const filteredCategories = categories.filter(category => {

        return category.type === selectedType &&
            category.active === true;

    });

    console.log("Catégories filtrées :", filteredCategories);

    // Ajouter les catégories dans la liste.
    filteredCategories.forEach(category => {

        const option = document.createElement("option");

        option.value = category.id;

        option.textContent = category.name;

        transactionCategory.appendChild(option);

    });

}

// ========================================
// 6. ÉCOUTER LE CHANGEMENT DU TYPE
// ========================================

transactionType.addEventListener("change", function () {

    filterCategories();

});

// ========================================
// 7. INITIALISER LA DATE
// ========================================

function initializeTransactionDate() {

    const today = new Date();

    const year = today.getFullYear();

    const month = String(today.getMonth() + 1).padStart(2, "0");

    const day = String(today.getDate()).padStart(2, "0");

    transactionDate.value = `${year}-${month}-${day}`;

}

// ========================================
// 8. CHARGER LES TRANSACTIONS
// ========================================

async function loadTransactions() {

    try {

        transactions = await apiGet("/transactions");

        console.log("Transactions récupérées :", transactions);

        displayTransactions();

    } catch (error) {

        console.error(
            "Erreur lors du chargement des transactions :",
            error.message
        );

        transactionsList.innerHTML = `
            <tr>
                <td colspan="5" class="text-center text-danger">
                    Impossible de charger les transactions.
                </td>
            </tr>
        `;

    }

}

// ========================================
// 9. AFFICHER LES TRANSACTIONS
// ========================================

function displayTransactions() {

    transactionsList.innerHTML = "";

    if (transactions.length === 0) {

        transactionsList.innerHTML = `
            <tr>
                <td colspan="5" class="text-center">
                    Aucune transaction enregistrée.
                </td>
            </tr>
        `;

        return;

    }

    transactions.forEach(transaction => {

        const row = document.createElement("tr");

        const typeLabel =
            transaction.type === "INCOME" ? "Revenu" : "Dépense";

        const typeClass =
            transaction.type === "INCOME"
                ? "text-success"
                : "text-danger";

        const amount = Number(transaction.amount);

        row.innerHTML = `
            <td>${transaction.transactionDate ?? ""}</td>

            <td>${transaction.description ?? "-"}</td>

            <td>${transaction.categoryName ?? "-"}</td>

            <td class="${typeClass}">
                ${typeLabel}
            </td>

            <td>
                ${Number.isFinite(amount) ? amount.toFixed(2) : "-"}
            </td>
        `;

        transactionsList.appendChild(row);

    });

}

// ========================================
// 10. ENREGISTRER UNE TRANSACTION
// ========================================

transactionForm.addEventListener("submit", async function (event) {

    console.log("ÉVÉNEMENT SUBMIT DÉCLENCHÉ");

    // Empêcher le rechargement automatique de la page.
    event.preventDefault();

    // Réinitialiser les messages.
    transactionError.textContent = "";
    transactionSuccess.textContent = "";

    // Récupérer les données du formulaire.
    const transactionData = {

        accountId: transactionAccount.value,

        categoryId: transactionCategory.value,

        type: transactionType.value,

        amount: Number(transactionAmount.value),

        description: transactionDescription.value.trim(),

        transactionDate: transactionDate.value

    };

    console.log("Données de la transaction :", transactionData);

    // Vérifier le montant.
    if (!Number.isFinite(transactionData.amount) ||
        transactionData.amount <= 0) {

        transactionError.textContent =
            "Veuillez saisir un montant supérieur à zéro.";

        return;

    }

    // Désactiver le bouton pendant l'envoi.
    saveTransactionButton.disabled = true;

    saveTransactionButton.textContent = "Enregistrement...";

    try {

        // Envoyer les données au backend Spring Boot.
        const response = await apiPost(
            "/transactions",
            transactionData
        );

        console.log("Transaction enregistrée :", response);

        // Afficher la confirmation.
        transactionSuccess.textContent =
            "Transaction enregistrée avec succès !";

        // Réinitialiser le formulaire.
        transactionForm.reset();

        // Remettre la date du jour.
        initializeTransactionDate();

        // Réinitialiser les catégories.
        filterCategories();

        // Actualiser l'historique.
        await loadTransactions();

    } catch (error) {

        console.error(
            "Erreur lors de l'enregistrement :",
            error.message
        );

        transactionError.textContent = error.message;

    } finally {

        // Réactiver le bouton.
        saveTransactionButton.disabled = false;

        saveTransactionButton.textContent =
            "Enregistrer la transaction";

    }

});

// ========================================
// 11. INITIALISER LA PAGE
// ========================================

async function initializeTransactionsPage() {

    console.log("Initialisation de la page Transactions...");

    initializeTransactionDate();

    await Promise.all([
        loadAccounts(),
        loadCategories(),
        loadTransactions()
    ]);

    console.log("Page Transactions initialisée.");

}

// ========================================
// 12. DÉMARRAGE
// ========================================

initializeTransactionsPage();
