
/**
 * ========================================
 * GESTION DES COMPTES FINANCIERS
 * ========================================
 */

// ========================================
// 1. RÉCUPÉRER LES ÉLÉMENTS HTML
// ========================================

const accountForm = document.getElementById("accountForm");
const accountsList = document.getElementById("accountsList");

const accountError = document.getElementById("accountError");
const accountSuccess = document.getElementById("accountSuccess");

const saveAccountButton = document.getElementById("saveAccountButton");
const refreshAccountsButton = document.getElementById("refreshAccountsButton");

// Modal de modification.
const editAccountModalElement = document.getElementById("editAccountModal");
const editAccountModal = new bootstrap.Modal(editAccountModalElement);

const editAccountForm = document.getElementById("editAccountForm");
const editAccountName = document.getElementById("editAccountName");
const editAccountError = document.getElementById("editAccountError");
const updateAccountButton = document.getElementById("updateAccountButton");

// Identifiant du compte actuellement modifié.
let selectedAccountId = null;


// ========================================
// 2. TRADUIRE LES TYPES DE COMPTES
// ========================================

function getAccountTypeLabel(type) {

    const types = {
        BANK: "Compte bancaire",
        CASH: "Espèces",
        SAVINGS: "Épargne",
        CREDIT_CARD: "Carte de crédit"
    };

    return types[type] || type;
}


// ========================================
// 3. FORMATER LES MONTANTS
// ========================================

function formatAccountAmount(amount, currency) {

    return new Intl.NumberFormat("pt-BR", {
        style: "currency",
        currency: currency
    }).format(Number(amount));
}


// ========================================
// 4. CHARGER LES COMPTES
// ========================================

async function loadAccounts() {

    accountsList.innerHTML = `
        <p class="text-muted">
            Chargement des comptes...
        </p>
    `;

    try {

        // GET /api/accounts
        const accounts = await apiGet("/accounts");

        if (!Array.isArray(accounts)) {
            throw new Error("Réponse invalide du serveur.");
        }

        // Aucun compte.
        if (accounts.length === 0) {

            accountsList.innerHTML = `
                <div class="text-center py-4">
                    <p class="text-muted mb-0">
                        Aucun compte enregistré pour le moment.
                    </p>
                </div>
            `;

            return;
        }

        // Afficher les comptes.
        accountsList.innerHTML = accounts.map(account => {

            const isActive = account.status === "ACTIVE";

            const statusBadge = isActive
                ? `<span class="badge bg-success">Actif</span>`
                : `<span class="badge bg-secondary">Inactif</span>`;

            const actionButton = isActive
                ? `
                    <button
                        type="button"
                        class="btn btn-outline-danger btn-sm"
                        data-action="deactivate"
                        data-id="${account.id}">
                        Désactiver
                    </button>
                `
                : `
                    <button
                        type="button"
                        class="btn btn-outline-success btn-sm"
                        data-action="activate"
                        data-id="${account.id}">
                        Réactiver
                    </button>
                `;

            return `

                <div class="border rounded p-3 mb-3">

                    <div class="d-flex justify-content-between align-items-start flex-wrap gap-2">

                        <div>

                            <h5 class="mb-1">
                                ${escapeHtml(account.name)}
                            </h5>

                            <p class="text-muted mb-2">
                                ${getAccountTypeLabel(account.type)}
                            </p>

                        </div>

                        <div>
                            ${statusBadge}
                        </div>

                    </div>

                    <hr>

                    <div class="row g-3">

                        <div class="col-md-6">

                            <small class="text-muted">
                                Solde initial
                            </small>

                            <p class="fw-semibold mb-0">
                                ${formatAccountAmount(
                account.initialBalance,
                account.currency
            )}
                            </p>

                        </div>

                        <div class="col-md-6">

                            <small class="text-muted">
                                Solde actuel
                            </small>

                            <p class="fw-semibold mb-0">
                                ${formatAccountAmount(
                account.currentBalance,
                account.currency
            )}
                            </p>

                        </div>

                    </div>

                    <div class="d-flex justify-content-end gap-2 mt-3">

                        <button
                            type="button"
                            class="btn btn-outline-primary btn-sm"
                            data-action="edit"
                            data-id="${account.id}"
                            data-name="${escapeHtml(account.name)}">

                            Modifier

                        </button>

                        ${actionButton}

                    </div>

                </div>

            `;

        }).join("");

    } catch (error) {

        console.error(
            "Erreur lors du chargement des comptes :",
            error
        );

        accountsList.innerHTML = `
            <p class="text-danger">
                Impossible de récupérer les comptes.
                ${escapeHtml(error.message)}
            </p>
        `;
    }
}


// ========================================
// 5. PROTÉGER LES TEXTES AFFICHÉS EN HTML
// ========================================

function escapeHtml(value) {

    return String(value ?? "").replace(/[&<>"']/g, character => {

        const entities = {
            "&": "&amp;",
            "<": "&lt;",
            ">": "&gt;",
            '"': "&quot;",
            "'": "&#39;"
        };

        return entities[character];
    });
}


// ========================================
// 6. CRÉER UN COMPTE
// ========================================

accountForm.addEventListener("submit", async function(event) {

    event.preventDefault();

    accountError.textContent = "";
    accountSuccess.textContent = "";

    const name = document.getElementById("accountName").value.trim();

    const type = document.getElementById("accountType").value;

    const currency = document.getElementById("accountCurrency").value;

    const initialBalance = Number(
        document.getElementById("initialBalance").value
    );

    if (!name || !type || !currency || initialBalance < 0
        || !Number.isFinite(initialBalance)) {

        accountError.textContent =
            "Veuillez vérifier les informations du compte.";

        return;
    }

    saveAccountButton.disabled = true;
    saveAccountButton.textContent = "Création en cours...";

    try {

        // POST /api/accounts
        await apiPost("/accounts", {
            name,
            type,
            currency,
            initialBalance
        });

        accountSuccess.textContent =
            "Compte créé avec succès !";

        accountForm.reset();

        await loadAccounts();

    } catch (error) {

        console.error("Erreur lors de la création :", error);

        accountError.textContent = error.message;

    } finally {

        saveAccountButton.disabled = false;
        saveAccountButton.textContent = "Créer le compte";
    }
});


// ========================================
// 7. OUVRIR LA MODIFICATION
// ========================================

function openEditAccount(accountId, accountName) {

    selectedAccountId = accountId;

    editAccountName.value = accountName;

    editAccountError.textContent = "";

    editAccountModal.show();
}


// ========================================
// 8. ENREGISTRER LA MODIFICATION
// ========================================

editAccountForm.addEventListener("submit", async function(event) {

    event.preventDefault();

    const name = editAccountName.value.trim();

    editAccountError.textContent = "";

    if (!name) {

        editAccountError.textContent =
            "Le nom du compte est obligatoire.";

        return;
    }

    updateAccountButton.disabled = true;
    updateAccountButton.textContent = "Enregistrement...";

    try {

        // PUT /api/accounts/{accountId}
        await apiPut(`/accounts/${selectedAccountId}`, {
            name: name
        });

        editAccountModal.hide();

        await loadAccounts();

    } catch (error) {

        console.error("Erreur lors de la modification :", error);

        editAccountError.textContent = error.message;

    } finally {

        updateAccountButton.disabled = false;
        updateAccountButton.textContent = "Enregistrer";
    }
});


// ========================================
// 9. ACTIVER UN COMPTE
// ========================================

async function activateAccount(accountId) {

    if (!confirm("Voulez-vous réactiver ce compte ?")) {
        return;
    }

    try {

        // PATCH /api/accounts/{accountId}/activate
        await apiRequest(`/accounts/${accountId}/activate`, {
            method: "PATCH"
        });

        await loadAccounts();

    } catch (error) {

        console.error("Erreur lors de la réactivation :", error);

        alert(error.message);
    }
}


// ========================================
// 10. DÉSACTIVER UN COMPTE
// ========================================

async function deactivateAccount(accountId) {

    if (!confirm("Voulez-vous désactiver ce compte ?")) {
        return;
    }

    try {

        // PATCH /api/accounts/{accountId}/deactivate
        await apiRequest(`/accounts/${accountId}/deactivate`, {
            method: "PATCH"
        });

        await loadAccounts();

    } catch (error) {

        console.error("Erreur lors de la désactivation :", error);

        alert(error.message);
    }
}


// ========================================
// 11. GÉRER LES CLICS SUR LES COMPTES
// ========================================

accountsList.addEventListener("click", function(event) {

    const button = event.target.closest("button[data-action]");

    if (!button) {
        return;
    }

    const action = button.dataset.action;
    const accountId = button.dataset.id;

    if (action === "edit") {

        openEditAccount(
            accountId,
            button.dataset.name
        );

    } else if (action === "deactivate") {

        deactivateAccount(accountId);

    } else if (action === "activate") {

        activateAccount(accountId);
    }
});


// ========================================
// 12. ACTUALISER LA LISTE
// ========================================

refreshAccountsButton.addEventListener("click", loadAccounts);


// ========================================
// 13. CHARGEMENT INITIAL
// ========================================

loadAccounts();
