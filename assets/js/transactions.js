
// ========================================
// FINTECH - GESTION DES TRANSACTIONS
// ========================================

console.log("TRANSACTIONS.JS - VERSION AVEC SUPPRESSION");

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

const transactionFormTitle = document.getElementById("transactionFormTitle");
const cancelEditButton = document.getElementById("cancelEditButton");

// ========================================
// 2. VARIABLES
// ========================================

let accounts = [];
let categories = [];
let transactions = [];

// null = création
// UUID = modification de la transaction correspondante
let editingTransactionId = null;

// ========================================
// 3. SÉCURISER LE TEXTE HTML
// ========================================

function escapeHtml(value) {

    return String(value ?? "")
        .replaceAll("&", "&amp;")
        .replaceAll("<", "&lt;")
        .replaceAll(">", "&gt;")
        .replaceAll('"', "&quot;")
        .replaceAll("'", "&#039;");

}

// ========================================
// 4. FORMATER LES MONTANTS
// ========================================

function formatTransactionAmount(amount, currency) {

    const value = Number(amount);

    if (!Number.isFinite(value)) {
        return "-";
    }

    try {

        return new Intl.NumberFormat("pt-BR", {
            style: "currency",
            currency: currency || "BRL"
        }).format(value);

    } catch (error) {

        console.error("Erreur de formatage du montant :", error);

        return value.toFixed(2) + " " + (currency || "");

    }

}

// ========================================
// 5. CHARGER LES COMPTES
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
// 6. CHARGER LES CATÉGORIES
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
// 7. FILTRER LES CATÉGORIES
// ========================================

function filterCategories() {

    const selectedType = transactionType.value;

    // Conserver la catégorie sélectionnée si elle
    // appartient toujours au type choisi.
    const previousCategoryId = transactionCategory.value;

    transactionCategory.innerHTML =
        '<option value="">Sélectionner une catégorie</option>';

    if (!selectedType) {
        return;
    }

    const filteredCategories = categories.filter(category => {

        return category.type === selectedType &&
            category.active === true;

    });

    filteredCategories.forEach(category => {

        const option = document.createElement("option");

        option.value = category.id;
        option.textContent = category.name;

        transactionCategory.appendChild(option);

    });

    // Restaurer la sélection si elle existe encore.
    const categoryStillAvailable = filteredCategories.some(category =>
        category.id === previousCategoryId
    );

    if (categoryStillAvailable) {
        transactionCategory.value = previousCategoryId;
    }

}

// ========================================
// 8. ÉCOUTER LE CHANGEMENT DU TYPE
// ========================================

transactionType.addEventListener("change", function () {

    filterCategories();

});

// ========================================
// 9. INITIALISER LA DATE
// ========================================

function initializeTransactionDate() {

    const today = new Date();

    const year = today.getFullYear();
    const month = String(today.getMonth() + 1).padStart(2, "0");
    const day = String(today.getDate()).padStart(2, "0");

    transactionDate.value = `${year}-${month}-${day}`;

}

// ========================================
// 10. CHARGER LES TRANSACTIONS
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
                <td colspan="7" class="text-center text-danger">
                    Impossible de charger les transactions.
                </td>
            </tr>
        `;

    }

}

// ========================================
// 11. AFFICHER LES TRANSACTIONS
// ========================================

function displayTransactions() {

    transactionsList.innerHTML = "";

    if (!Array.isArray(transactions) || transactions.length === 0) {

        transactionsList.innerHTML = `
            <tr>
                <td colspan="7" class="text-center">
                    Aucune transaction enregistrée.
                </td>
            </tr>
        `;

        return;

    }

    // Trier les transactions de la plus récente à la plus ancienne.
    const sortedTransactions = [...transactions].sort((a, b) => {

        const dateA = a.transactionDate || "";
        const dateB = b.transactionDate || "";

        if (dateA !== dateB) {
            return dateB.localeCompare(dateA);
        }

        return (b.createdAt || "").localeCompare(a.createdAt || "");

    });

// Afficher les transactions triées.
    sortedTransactions.forEach(transaction => {

        const row = document.createElement("tr");

        // Rechercher le compte associé.
        const account = accounts.find(account =>
            account.id === transaction.accountId
        );

        const accountName = account
            ? account.name
            : "Compte inconnu";

        const currency = account
            ? account.currency
            : "BRL";

        // Traduire le type.
        const typeLabel =
            transaction.type === "INCOME" ? "Revenu" : "Dépense";

        const typeClass =
            transaction.type === "INCOME"
                ? "text-success"
                : "text-danger";

        // Formater le montant.
        const formattedAmount = formatTransactionAmount(
            transaction.amount,
            currency
        );

        row.innerHTML = `
            <td>${escapeHtml(transaction.transactionDate)}</td>

            <td>${escapeHtml(transaction.description || "-")}</td>

            <td>${escapeHtml(accountName)}</td>

            <td>${escapeHtml(transaction.categoryName || "-")}</td>

            <td class="${typeClass}">
                ${typeLabel}
            </td>

            <td class="${typeClass}">
                ${escapeHtml(formattedAmount)}
            </td>

            <td>
                <div class="d-flex gap-2">

                    <button
                        type="button"
                        class="btn btn-sm btn-outline-primary"
                        data-action="edit"
                        data-id="${escapeHtml(transaction.id)}"
                    >
                        Modifier
                    </button>

                    <button
                        type="button"
                        class="btn btn-sm btn-outline-danger"
                        data-action="delete"
                        data-id="${escapeHtml(transaction.id)}"
                    >
                        Supprimer
                    </button>

                </div>
            </td>
        `;

        transactionsList.appendChild(row);

    });

}

// ========================================
// 12. PASSER EN MODE MODIFICATION
// ========================================

function editTransaction(transactionId) {

    // Retrouver la transaction sélectionnée.
    const transaction = transactions.find(item =>
        item.id === transactionId
    );

    if (!transaction) {

        transactionError.textContent =
            "Transaction introuvable.";

        return;

    }

    console.log("Transaction à modifier :", transaction);

    // Enregistrer l'identifiant de la transaction.
    editingTransactionId = transaction.id;

    // Remplir le formulaire.
    transactionType.value = transaction.type;

    // Filtrer les catégories correspondant au type.
    filterCategories();

    transactionAccount.value = transaction.accountId;
    transactionCategory.value = transaction.categoryId;

    transactionAmount.value = transaction.amount;
    transactionDescription.value = transaction.description || "";
    transactionDate.value = transaction.transactionDate;

    // Modifier le titre.
    transactionFormTitle.textContent =
        "Modifier la transaction";

    // Modifier le texte du bouton.
    saveTransactionButton.textContent =
        "Enregistrer les modifications";

    // Afficher le bouton Annuler.
    cancelEditButton.classList.remove("d-none");

    // Nettoyer les messages.
    transactionError.textContent = "";
    transactionSuccess.textContent = "";

    // Remonter vers le formulaire.
    transactionForm.scrollIntoView({
        behavior: "smooth",
        block: "start"
    });

}

// ========================================
// 13. ANNULER LA MODIFICATION
// ========================================

function cancelTransactionEdit() {

    // Revenir au mode création.
    editingTransactionId = null;

    transactionForm.reset();

    initializeTransactionDate();

    filterCategories();

    transactionFormTitle.textContent =
        "Nouvelle transaction";

    saveTransactionButton.textContent =
        "Enregistrer la transaction";

    cancelEditButton.classList.add("d-none");

    transactionError.textContent = "";
    transactionSuccess.textContent = "";

}

// ========================================
// 14. SUPPRIMER UNE TRANSACTION
// ========================================

async function deleteTransaction(transactionId, deleteButton) {

    // Retrouver la transaction sélectionnée.
    const transaction = transactions.find(item =>
        item.id === transactionId
    );

    if (!transaction) {

        transactionError.textContent =
            "Transaction introuvable.";

        return;

    }

    // Demander confirmation avant la suppression.
    const confirmed = window.confirm(
        "Voulez-vous vraiment supprimer cette transaction ?\n\n" +
        "Cette opération modifiera également le solde du compte associé."
    );

    // Si l'utilisateur annule, arrêter ici.
    if (!confirmed) {
        return;
    }

    // Nettoyer les anciens messages.
    transactionError.textContent = "";
    transactionSuccess.textContent = "";

    // Désactiver le bouton pendant la requête.
    deleteButton.disabled = true;
    deleteButton.textContent = "Suppression...";

    try {

        // Appeler le backend DELETE.
        await apiDelete(`/transactions/${transactionId}`);

        console.log(
            "Transaction supprimée :",
            transactionId
        );

        // Si cette transaction était en cours de modification,
        // quitter le mode modification.
        if (editingTransactionId === transactionId) {
            cancelTransactionEdit();
        }

        // Afficher le message de succès.
        transactionSuccess.textContent =
            "Transaction supprimée avec succès ! Le solde du compte a été actualisé.";

        // Actualiser l'historique.
        await loadTransactions();

    } catch (error) {

        console.error(
            "Erreur lors de la suppression :",
            error.message
        );

        transactionError.textContent =
            error.message || "Impossible de supprimer la transaction.";

        // Réactiver le bouton si la suppression a échoué.
        deleteButton.disabled = false;
        deleteButton.textContent = "Supprimer";

    }

}

// ========================================
// 15. ÉCOUTER LES CLICS SUR LE TABLEAU
// ========================================

transactionsList.addEventListener("click", function (event) {

    // Vérifier si le clic concerne un bouton Modifier.
    const editButton = event.target.closest(
        'button[data-action="edit"]'
    );

    if (editButton) {

        const transactionId = editButton.dataset.id;

        editTransaction(transactionId);

        return;

    }

    // Vérifier si le clic concerne un bouton Supprimer.
    const deleteButton = event.target.closest(
        'button[data-action="delete"]'
    );

    if (deleteButton) {

        const transactionId = deleteButton.dataset.id;

        deleteTransaction(transactionId, deleteButton);

    }

});

// ========================================
// 16. ÉCOUTER LE BOUTON ANNULER
// ========================================

cancelEditButton.addEventListener("click", function () {

    cancelTransactionEdit();

});

// ========================================
// 17. ENREGISTRER OU MODIFIER UNE TRANSACTION
// ========================================

transactionForm.addEventListener("submit", async function (event) {

    event.preventDefault();

    transactionError.textContent = "";
    transactionSuccess.textContent = "";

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

    saveTransactionButton.disabled = true;

    saveTransactionButton.textContent =
        editingTransactionId !== null
            ? "Modification en cours..."
            : "Enregistrement...";

    try {

        let response;

        if (editingTransactionId !== null) {

            // ====================================
            // MODIFICATION
            // ====================================

            response = await apiPut(
                `/transactions/${editingTransactionId}`,
                transactionData
            );

            console.log("Transaction modifiée :", response);

            transactionSuccess.textContent =
                "Transaction modifiée avec succès !";

            // Revenir au mode création.
            editingTransactionId = null;

            transactionForm.reset();

            initializeTransactionDate();

            filterCategories();

            transactionFormTitle.textContent =
                "Nouvelle transaction";

            cancelEditButton.classList.add("d-none");

        } else {

            // ====================================
            // CRÉATION
            // ====================================

            response = await apiPost(
                "/transactions",
                transactionData
            );

            console.log("Transaction enregistrée :", response);

            transactionSuccess.textContent =
                "Transaction enregistrée avec succès !";

            transactionForm.reset();

            initializeTransactionDate();

            filterCategories();

        }

        // Actualiser l'historique.
        await loadTransactions();

    } catch (error) {

        console.error(
            "Erreur lors de l'enregistrement :",
            error.message
        );

        transactionError.textContent = error.message;

    } finally {

        saveTransactionButton.disabled = false;

        saveTransactionButton.textContent =
            editingTransactionId !== null
                ? "Enregistrer les modifications"
                : "Enregistrer la transaction";

    }

});

// ========================================
// 18. INITIALISER LA PAGE
// ========================================

async function initializeTransactionsPage() {

    console.log("Initialisation de la page Transactions...");

    initializeTransactionDate();

    await Promise.all([
        loadAccounts(),
        loadCategories(),
        loadTransactions()
    ]);

    // Réafficher après le chargement des comptes.
    displayTransactions();

    console.log("Page Transactions initialisée.");

}

// ========================================
// 19. DÉMARRAGE
// ========================================

initializeTransactionsPage();
