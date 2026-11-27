
// ========================================
// FINTECH - GESTION DES BUDGETS
// ========================================

console.log("BUDGETS.JS - INITIALISATION");

// ========================================
// 1. ÉLÉMENTS HTML
// ========================================

const budgetAccount = document.getElementById("budgetAccount");
const budgetCategory = document.getElementById("budgetCategory");
const budgetMonth = document.getElementById("budgetMonth");
const budgetLimit = document.getElementById("budgetLimit");

const budgetForm = document.getElementById("budgetForm");
const budgetError = document.getElementById("budgetError");
const budgetSuccess = document.getElementById("budgetSuccess");

const budgetsList = document.getElementById("budgetsList");

const budgetFormTitle = document.getElementById("budgetFormTitle");
const saveBudgetButton = document.getElementById("saveBudgetButton");
const cancelEditButton = document.getElementById("cancelEditButton");

// ========================================
// 2. VARIABLES
// ========================================

let accounts = [];
let categories = [];
let budgets = [];

let editingBudgetId = null;

// ========================================
// 3. FONCTIONS UTILITAIRES
// ========================================

function escapeHtml(value) {
    return String(value ?? "")
        .replaceAll("&", "&amp;")
        .replaceAll("<", "&lt;")
        .replaceAll(">", "&gt;")
        .replaceAll('"', "&quot;")
        .replaceAll("'", "&#039;");
}

function formatBudgetAmount(amount, currency) {
    return new Intl.NumberFormat("pt-BR", {
        style: "currency",
        currency: currency || "BRL"
    }).format(Number(amount) || 0);
}

function formatBudgetMonth(month) {
    const date = new Date(`${month}T00:00:00`);

    return new Intl.DateTimeFormat("fr-FR", {
        month: "long",
        year: "numeric"
    }).format(date);
}

function showBudgetError(message) {
    budgetSuccess.classList.add("d-none");
    budgetError.textContent = message;
    budgetError.classList.remove("d-none");
}

function showBudgetSuccess(message) {
    budgetError.classList.add("d-none");
    budgetSuccess.textContent = message;
    budgetSuccess.classList.remove("d-none");
}

// ========================================
// 4. METTRE À JOUR LES CARTES RÉCAPITULATIVES
// ========================================

function updateBudgetSummary() {

    const totalBudgetsElement = document.getElementById("totalBudgets");
    const totalLimitsElement = document.getElementById("totalBudgetLimits");
    const totalSpentElement = document.getElementById("totalBudgetSpent");
    const totalRemainingElement = document.getElementById("totalBudgetRemaining");

    // Tous les budgets actifs, quelle que soit leur devise
    const activeBudgets = budgets.filter(budget => budget.active === true);

    // Nombre total de budgets actifs
    if (totalBudgetsElement) {
        totalBudgetsElement.textContent = activeBudgets.length;
    }

    // Garder uniquement les budgets en BRL
    const brlBudgets = activeBudgets.filter(
        budget => budget.currency === "BRL"
    );

    // Total des limites en BRL
    const totalLimits = brlBudgets.reduce(
        (total, budget) => total + Number(budget.limitAmount || 0),
        0
    );

    // Total des dépenses en BRL
    const totalSpent = brlBudgets.reduce(
        (total, budget) => total + Number(budget.spentAmount || 0),
        0
    );

    // Total restant en BRL
    const totalRemaining = brlBudgets.reduce(
        (total, budget) => total + Number(budget.remainingAmount || 0),
        0
    );

    // Affichage des montants
    if (totalLimitsElement) {
        totalLimitsElement.textContent = formatBudgetAmount(totalLimits, "BRL");
    }

    if (totalSpentElement) {
        totalSpentElement.textContent = formatBudgetAmount(totalSpent, "BRL");
    }

    if (totalRemainingElement) {
        totalRemainingElement.textContent = formatBudgetAmount(totalRemaining, "BRL");
    }

    console.log("Récapitulatif des budgets :", {
        budgetsActifs: activeBudgets.length,
        budgetsBRL: brlBudgets.length,
        limitesBRL: totalLimits,
        depensesBRL: totalSpent,
        restantBRL: totalRemaining
    });
}

// ========================================
// 5. CHARGER LES COMPTES
// ========================================

async function loadAccounts() {
    try {
        accounts = await apiGet("/accounts");

        console.log("Comptes récupérés :", accounts);

        budgetAccount.innerHTML =
            `<option value="">Sélectionner un compte</option>`;

        const availableAccounts = accounts.filter(account =>
            account.status === "ACTIVE" &&
            account.type !== "CREDIT_CARD"
        );

        availableAccounts.forEach(account => {
            const option = document.createElement("option");

            option.value = account.id;
            option.textContent = `${account.name} (${account.currency})`;

            budgetAccount.appendChild(option);
        });

    } catch (error) {
        console.error("Erreur lors du chargement des comptes :", error.message);

        budgetAccount.innerHTML =
            `<option value="">Impossible de charger les comptes</option>`;
    }
}

// ========================================
// 6. CHARGER LES CATÉGORIES
// ========================================

async function loadCategories() {
    try {
        categories = await apiGet("/categories");

        console.log("Catégories récupérées :", categories);

        budgetCategory.innerHTML =
            `<option value="">Sélectionner une catégorie</option>`;

        const expenseCategories = categories.filter(category =>
            category.type === "EXPENSE" &&
            category.active === true
        );

        expenseCategories.forEach(category => {
            const option = document.createElement("option");

            option.value = category.id;
            option.textContent = category.name;

            budgetCategory.appendChild(option);
        });

    } catch (error) {
        console.error("Erreur lors du chargement des catégories :", error.message);

        budgetCategory.innerHTML =
            `<option value="">Impossible de charger les catégories</option>`;
    }
}

// ========================================
// 7. CHARGER LES BUDGETS
// ========================================

async function loadBudgets() {
    try {
        budgets = await apiGet("/budgets");

        console.log("Budgets récupérés :", budgets);

        // Actualiser le tableau
        displayBudgets();

        // Actualiser les cartes récapitulatives
        updateBudgetSummary();

    } catch (error) {
        console.error("Erreur lors du chargement des budgets :", error.message);

        budgetsList.innerHTML = `
            <tr>
                <td colspan="9" class="text-center text-danger">
                    Impossible de charger les budgets.
                </td>
            </tr>
        `;
    }
}

// ========================================
// 8. AFFICHER LES BUDGETS
// ========================================

function displayBudgets() {

    if (budgets.length === 0) {
        budgetsList.innerHTML = `
            <tr>
                <td colspan="9" class="text-center">
                    Aucun budget enregistré.
                </td>
            </tr>
        `;

        return;
    }

    budgetsList.innerHTML = "";

    budgets.forEach(budget => {

        const percentage = Number(budget.percentageUsed || 0);
        const progressWidth = Math.min(Math.max(percentage, 0), 100);

        const statusBadge = budget.active
            ? `<span class="badge bg-success">Actif</span>`
            : `<span class="badge bg-secondary">Inactif</span>`;

        const row = document.createElement("tr");

        row.innerHTML = `
            <td>${escapeHtml(formatBudgetMonth(budget.month))}</td>

            <td>${escapeHtml(budget.accountName)}</td>

            <td>${escapeHtml(budget.categoryName)}</td>

            <td>
                ${escapeHtml(formatBudgetAmount(
            budget.limitAmount,
            budget.currency
        ))}
            </td>

            <td>
                ${escapeHtml(formatBudgetAmount(
            budget.spentAmount,
            budget.currency
        ))}
            </td>

            <td>
                ${escapeHtml(formatBudgetAmount(
            budget.remainingAmount,
            budget.currency
        ))}
            </td>

            <td>
                <div class="progress" style="min-width: 90px;">
                    <div
                        class="progress-bar ${percentage >= 100 ? "bg-danger" : "bg-primary"}"
                        role="progressbar"
                        style="width: ${progressWidth}%"
                        aria-valuenow="${percentage}"
                        aria-valuemin="0"
                        aria-valuemax="100">
                    </div>
                </div>

                <small>${percentage.toFixed(2)} %</small>
            </td>

            <td>${statusBadge}</td>

            <td>
                <div class="d-flex gap-2">
                    <button
                        type="button"
                        class="btn btn-sm btn-outline-primary"
                        data-action="edit"
                        data-id="${escapeHtml(budget.id)}">
                        Modifier
                    </button>

                    <button
                        type="button"
                        class="btn btn-sm btn-outline-danger"
                        data-action="delete"
                        data-id="${escapeHtml(budget.id)}">
                        Supprimer
                    </button>
                </div>
            </td>
        `;

        budgetsList.appendChild(row);
    });
}

// ========================================
// 9. RÉINITIALISER LE FORMULAIRE
// ========================================

function resetBudgetForm() {

    budgetForm.reset();

    editingBudgetId = null;

    // Réactiver les champs
    budgetAccount.disabled = false;
    budgetCategory.disabled = false;
    budgetMonth.disabled = false;

    // Restaurer le titre et le bouton
    if (budgetFormTitle) {
        budgetFormTitle.textContent = "Nouveau budget";
    }

    if (saveBudgetButton) {
        saveBudgetButton.textContent = "Créer le budget";
    }

    if (cancelEditButton) {
        cancelEditButton.classList.add("d-none");
    }

    budgetError.classList.add("d-none");
    budgetSuccess.classList.add("d-none");
}

// ========================================
// 10. MODIFIER UN BUDGET
// ========================================

function editBudget(budgetId) {

    const budget = budgets.find(item => item.id === budgetId);

    if (!budget) {
        showBudgetError("Budget introuvable.");
        return;
    }

    editingBudgetId = budget.id;

    // Remplir les champs avec les données existantes
    budgetAccount.value = budget.accountId;
    budgetCategory.value = budget.categoryId;

    budgetMonth.value = budget.month.substring(0, 7);

    budgetLimit.value = budget.limitAmount;

    // Le backend PUT accepte uniquement limitAmount.
    // Ces champs ne peuvent donc pas être modifiés ici.
    budgetAccount.disabled = true;
    budgetCategory.disabled = true;
    budgetMonth.disabled = true;

    // Modifier le titre et le bouton
    if (budgetFormTitle) {
        budgetFormTitle.textContent = "Modifier le budget";
    }

    if (saveBudgetButton) {
        saveBudgetButton.textContent = "Enregistrer les modifications";
    }

    if (cancelEditButton) {
        cancelEditButton.classList.remove("d-none");
    }

    budgetError.classList.add("d-none");
    budgetSuccess.classList.add("d-none");

    // Remonter vers le formulaire
    budgetForm.scrollIntoView({
        behavior: "smooth",
        block: "center"
    });
}

// ========================================
// 11. CRÉER OU MODIFIER UN BUDGET
// ========================================

async function createBudget(event) {

    event.preventDefault();

    console.log("ENREGISTREMENT DU BUDGET");

    budgetError.classList.add("d-none");
    budgetSuccess.classList.add("d-none");

    const accountId = budgetAccount.value;
    const categoryId = budgetCategory.value;
    const monthValue = budgetMonth.value;
    const limitAmount = Number(budgetLimit.value);

    console.log("Valeurs du formulaire :", {
        accountId,
        categoryId,
        monthValue,
        limitAmount,
        editingBudgetId
    });

    // Vérification des champs
    if (
        !accountId ||
        !categoryId ||
        !monthValue ||
        !Number.isFinite(limitAmount) ||
        limitAmount <= 0
    ) {
        showBudgetError("Veuillez remplir tous les champs avec des valeurs valides.");
        return;
    }

    try {

        // ========================================
        // MODIFICATION
        // ========================================

        if (editingBudgetId) {

            const budgetId = editingBudgetId;

            const updateData = {
                limitAmount: limitAmount
            };

            console.log("Modification du budget :", updateData);

            await apiPut(`/budgets/${budgetId}`, updateData);

            showBudgetSuccess("Budget modifié avec succès !");

        }

            // ========================================
            // CRÉATION
        // ========================================

        else {

            const month = monthValue.substring(0, 7) + "-01";

            const budgetData = {
                accountId: accountId,
                categoryId: categoryId,
                month: month,
                limitAmount: limitAmount
            };

            console.log("Création du budget :", budgetData);

            await apiPost("/budgets", budgetData);

            showBudgetSuccess("Budget créé avec succès !");
        }

        // Réinitialiser le formulaire
        resetBudgetForm();

        // Actualiser le tableau et les cartes
        await loadBudgets();

    } catch (error) {

        console.error("Erreur lors de l'enregistrement du budget :", error.message);

        showBudgetError(
            error.message || "Une erreur est survenue lors de l'enregistrement du budget."
        );
    }
}

// ========================================
// 12. SUPPRIMER UN BUDGET
// ========================================

async function deleteBudget(budgetId) {

    const budget = budgets.find(item => item.id === budgetId);

    if (!budget) {
        showBudgetError("Budget introuvable.");
        return;
    }

    const confirmation = confirm(
        `Voulez-vous vraiment supprimer le budget "${budget.categoryName}" du mois de ${formatBudgetMonth(budget.month)} ?`
    );

    if (!confirmation) {
        return;
    }

    try {

        console.log("Suppression du budget :", budgetId);

        await apiDelete(`/budgets/${budgetId}`);

        if (editingBudgetId === budgetId) {
            resetBudgetForm();
        }

        showBudgetSuccess("Budget supprimé avec succès !");

        // Actualiser le tableau et les cartes
        await loadBudgets();

    } catch (error) {

        console.error("Erreur lors de la suppression :", error.message);

        showBudgetError(
            error.message || "Une erreur est survenue lors de la suppression du budget."
        );
    }
}

// ========================================
// 13. INITIALISATION
// ========================================

async function initializeBudgetsPage() {

    console.log("Chargement des comptes, catégories et budgets...");

    await Promise.all([
        loadAccounts(),
        loadCategories(),
        loadBudgets()
    ]);

    console.log("Page Budgets initialisée.");
}

// ========================================
// 14. ÉVÉNEMENTS
// ========================================

// Soumission du formulaire
budgetForm.addEventListener("submit", createBudget);

// Annuler la modification
if (cancelEditButton) {
    cancelEditButton.addEventListener("click", resetBudgetForm);
}

// Gestion des boutons Modifier et Supprimer
budgetsList.addEventListener("click", function(event) {

    const button = event.target.closest("button[data-action]");

    if (!button) {
        return;
    }

    const action = button.dataset.action;
    const budgetId = button.dataset.id;

    if (action === "edit") {
        editBudget(budgetId);
    }

    if (action === "delete") {
        deleteBudget(budgetId);
    }
});

// ========================================
// 15. DÉMARRAGE
// ========================================

initializeBudgetsPage();
