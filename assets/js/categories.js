
// ======================================================
// FINTECH - GESTION DES CATÉGORIES
// ======================================================

// Catégories récupérées depuis le backend.
let categories = [];

// Instance du modal Bootstrap.
let categoryModal;


// ======================================================
// INITIALISATION
// ======================================================

document.addEventListener("DOMContentLoaded", async () => {

    // Initialisation du modal Bootstrap.
    const modalElement = document.getElementById("categoryModal");

    if (modalElement) {
        categoryModal = new bootstrap.Modal(modalElement);
    }

    // Événements des filtres.
    document.getElementById("categoryTypeFilter")
        ?.addEventListener("change", renderCategories);

    document.getElementById("categoryStatusFilter")
        ?.addEventListener("change", renderCategories);

    // Bouton Ajouter.
    document.getElementById("addCategoryButton")
        ?.addEventListener("click", prepareCreateCategory);

    // Formulaire.
    document.getElementById("categoryForm")
        ?.addEventListener("submit", saveCategory);

    // Chargement initial.
    await loadCategories();
});


// ======================================================
// 1. CHARGER LES CATÉGORIES
// ======================================================

async function loadCategories() {

    const tbody = document.getElementById("categoriesTableBody");

    if (tbody) {
        tbody.innerHTML = `
            <tr>
                <td colspan="5" class="text-center py-4">
                    Chargement...
                </td>
            </tr>
        `;
    }

    try {

        categories = await apiGet("/categories");

        updateStatistics();

        renderCategories();

    } catch (error) {

        console.error("Erreur chargement catégories :", error);

        if (tbody) {
            tbody.innerHTML = `
                <tr>
                    <td colspan="5" class="text-center text-danger py-4">
                        Impossible de charger les catégories.
                    </td>
                </tr>
            `;
        }

        showAlert("Erreur lors du chargement des catégories.", "danger");
    }
}


// ======================================================
// 2. AFFICHER LES STATISTIQUES
// ======================================================

function updateStatistics() {

    const total = document.getElementById("totalCategories");
    const income = document.getElementById("incomeCategories");
    const expense = document.getElementById("expenseCategories");

    if (total) {
        total.textContent = categories.length;
    }

    if (income) {
        income.textContent =
            categories.filter(c => c.type === "INCOME").length;
    }

    if (expense) {
        expense.textContent =
            categories.filter(c => c.type === "EXPENSE").length;
    }
}


// ======================================================
// 3. AFFICHER LE TABLEAU
// ======================================================

function renderCategories() {

    const tbody = document.getElementById("categoriesTableBody");

    if (!tbody) return;

    const typeFilter =
        document.getElementById("categoryTypeFilter")?.value || "ALL";

    const statusFilter =
        document.getElementById("categoryStatusFilter")?.value || "ALL";

    let filteredCategories = [...categories];

    // Filtre par type.
    if (typeFilter !== "ALL") {
        filteredCategories = filteredCategories.filter(
            category => category.type === typeFilter
        );
    }

    // Filtre par statut.
    if (statusFilter === "ACTIVE") {
        filteredCategories = filteredCategories.filter(
            category => category.active
        );
    } else if (statusFilter === "INACTIVE") {
        filteredCategories = filteredCategories.filter(
            category => !category.active
        );
    }

    if (filteredCategories.length === 0) {

        tbody.innerHTML = `
            <tr>
                <td colspan="5" class="text-center text-muted py-4">
                    Aucune catégorie trouvée.
                </td>
            </tr>
        `;

        return;
    }

    tbody.innerHTML = filteredCategories.map(category => {

        const typeBadge = category.type === "INCOME"
            ? '<span class="badge bg-success">Revenu</span>'
            : '<span class="badge bg-danger">Dépense</span>';

        const statusBadge = category.active
            ? '<span class="badge bg-success">Active</span>'
            : '<span class="badge bg-secondary">Désactivée</span>';

        const originBadge = category.system
            ? '<span class="badge bg-info text-dark">Système</span>'
            : '<span class="badge bg-primary">Personnelle</span>';

        // Les catégories système sont protégées.
        const actions = category.system
            ? '<span class="text-muted small">Protégée</span>'
            : `
                <div class="dropdown text-end">

                    <button class="btn btn-sm btn-outline-secondary"
                            type="button"
                            data-bs-toggle="dropdown">
                        <i class="bi bi-three-dots"></i>
                    </button>

                    <ul class="dropdown-menu dropdown-menu-end">

                        <li>
                            <button class="dropdown-item"
                                    onclick="editCategory('${category.id}')">
                                <i class="bi bi-pencil me-2"></i>
                                Modifier
                            </button>
                        </li>

                        <li>
                            <button class="dropdown-item"
                                    onclick="toggleCategory('${category.id}', ${category.active})">
                                <i class="bi bi-power me-2"></i>
                                ${category.active ? "Désactiver" : "Activer"}
                            </button>
                        </li>

                        <li>
                            <hr class="dropdown-divider">
                        </li>

                        <li>
                            <button class="dropdown-item text-danger"
                                    onclick="deleteCategory('${category.id}')">
                                <i class="bi bi-trash me-2"></i>
                                Supprimer
                            </button>
                        </li>

                    </ul>
                </div>
            `;

        return `
            <tr>
                <td class="fw-semibold">
                    ${escapeHtml(category.name)}
                </td>

                <td>${typeBadge}</td>
                <td>${originBadge}</td>
                <td>${statusBadge}</td>

                <td class="text-end">
                    ${actions}
                </td>
            </tr>
        `;

    }).join("");
}


// ======================================================
// 4. PRÉPARER LA CRÉATION
// ======================================================

function prepareCreateCategory() {

    const form = document.getElementById("categoryForm");
    const idInput = document.getElementById("categoryId");
    const nameInput = document.getElementById("categoryName");
    const typeInput = document.getElementById("categoryType");
    const title = document.getElementById("categoryModalTitle");

    if (!form || !idInput || !nameInput || !typeInput) {
        console.error("Un ou plusieurs éléments du formulaire sont absents.");
        showAlert("Le formulaire de catégorie est incomplet dans le HTML.", "danger");
        return;
    }

    form.reset();

    idInput.value = "";
    typeInput.value = "EXPENSE";

    if (title) {
        title.textContent = "Ajouter une catégorie";
    }

    hideFormError();

    if (categoryModal) {
        categoryModal.show();
    } else {
        console.error("Le modal Bootstrap categoryModal est introuvable.");
    }
}


// ======================================================
// 5. PRÉPARER LA MODIFICATION
// ======================================================

function editCategory(categoryId) {

    const category = categories.find(
        c => c.id === categoryId
    );

    if (!category || category.system) return;

    const idInput = document.getElementById("categoryId");
    const nameInput = document.getElementById("categoryName");
    const typeInput = document.getElementById("categoryType");
    const title = document.getElementById("categoryModalTitle");

    if (!idInput || !nameInput || !typeInput) {
        showAlert("Le formulaire de modification est incomplet.", "danger");
        return;
    }

    idInput.value = category.id;
    nameInput.value = category.name;
    typeInput.value = category.type;

    if (title) {
        title.textContent = "Modifier une catégorie";
    }

    hideFormError();

    categoryModal?.show();
}


// ======================================================
// 6. CRÉER OU MODIFIER
// ======================================================

async function saveCategory(event) {

    event.preventDefault();

    const categoryId =
        document.getElementById("categoryId")?.value || "";

    const name =
        document.getElementById("categoryName")?.value.trim() || "";

    const type =
        document.getElementById("categoryType")?.value;

    const button =
        document.getElementById("saveCategoryButton");

    if (!name) {
        showFormError("Le nom de la catégorie est obligatoire.");
        return;
    }

    if (!type) {
        showFormError("Veuillez sélectionner un type de catégorie.");
        return;
    }

    const payload = { name, type };

    if (button) {
        button.disabled = true;
        button.textContent = "Enregistrement...";
    }

    try {

        if (categoryId) {

            await apiPut(`/categories/${categoryId}`, payload);

            showAlert("Catégorie modifiée avec succès.", "success");

        } else {

            await apiPost("/categories", payload);

            showAlert("Catégorie créée avec succès.", "success");
        }

        categoryModal?.hide();

        await loadCategories();

    } catch (error) {

        console.error("Erreur sauvegarde catégorie :", error);

        showFormError(
            error.message || "Impossible d'enregistrer la catégorie."
        );

    } finally {

        if (button) {
            button.disabled = false;
            button.textContent = "Enregistrer";
        }
    }
}


// ======================================================
// 7. ACTIVER / DÉSACTIVER
// ======================================================

async function toggleCategory(categoryId, isActive) {

    const action = isActive ? "désactiver" : "activer";

    if (!confirm(`Voulez-vous vraiment ${action} cette catégorie ?`)) {
        return;
    }

    try {

        const endpoint = isActive
            ? `/categories/${categoryId}/deactivate`
            : `/categories/${categoryId}/activate`;

        await apiRequest(endpoint, {
            method: "PATCH"
        });

        showAlert("Statut de la catégorie mis à jour.", "success");

        await loadCategories();

    } catch (error) {

        console.error("Erreur changement statut :", error);

        showAlert(
            error.message || "Impossible de modifier le statut.",
            "danger"
        );
    }
}


// ======================================================
// 8. SUPPRIMER
// ======================================================

async function deleteCategory(categoryId) {

    const category = categories.find(
        c => c.id === categoryId
    );

    if (!category || category.system) return;

    const confirmed = confirm(
        `Voulez-vous vraiment supprimer la catégorie "${category.name}" ?`
    );

    if (!confirmed) return;

    try {

        await apiDelete(`/categories/${categoryId}`);

        showAlert("Catégorie supprimée avec succès.", "success");

        await loadCategories();

    } catch (error) {

        console.error("Erreur suppression catégorie :", error);

        showAlert(
            error.message || "Impossible de supprimer cette catégorie.",
            "danger"
        );
    }
}


// ======================================================
// 9. AFFICHER LES MESSAGES
// ======================================================

function showAlert(message, type) {

    const alertElement = document.getElementById("categoryAlert");

    if (!alertElement) {
        console.error(message);
        return;
    }

    alertElement.className = `alert alert-${type}`;
    alertElement.textContent = message;
    alertElement.classList.remove("d-none");

    window.setTimeout(() => {
        alertElement.classList.add("d-none");
    }, 4000);
}


function showFormError(message) {

    const error = document.getElementById("categoryFormError");

    if (!error) {
        console.error(message);
        return;
    }

    error.textContent = message;
    error.classList.remove("d-none");
}


function hideFormError() {

    const error = document.getElementById("categoryFormError");

    if (!error) return;

    error.textContent = "";
    error.classList.add("d-none");
}


// ======================================================
// 10. SÉCURISER L'AFFICHAGE HTML
// ======================================================

function escapeHtml(value) {

    return String(value).replace(/[&<>"']/g, character => {

        const entities = {
            "&": "&amp;",
            "<": "&lt;",
            ">": "&gt;",
            '"': "&quot;",
            "'": "&#039;"
        };

        return entities[character];
    });
}
