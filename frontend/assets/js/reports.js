
// ========================================
// FINTECH - GESTION DES RAPPORTS
// ========================================


// ========================================
// 1. RÉCUPÉRER LES ÉLÉMENTS HTML
// ========================================

const startDateInput = document.getElementById("startDate");
const endDateInput = document.getElementById("endDate");

const accountFilter = document.getElementById("accountFilter");
const currencyFilter = document.getElementById("currencyFilter");

const applyFiltersButton = document.getElementById("applyFilters");
const resetFiltersButton = document.getElementById("resetFilters");

const reportMessage = document.getElementById("reportMessage");

const reportIncome = document.getElementById("reportIncome");
const reportExpenses = document.getElementById("reportExpenses");
const reportNet = document.getElementById("reportNet");

const monthlyChartCanvas =
    document.getElementById("monthlyIncomeExpenseChart");

const categoryChartCanvas =
    document.getElementById("expensesCategoryChart");

const balanceChartCanvas =
    document.getElementById("balanceEvolutionChart");


// ========================================
// 2. VARIABLES
// ========================================

let accounts = [];

let monthlyChart = null;
let categoryChart = null;
let balanceChart = null;


// ========================================
// 3. GESTION DES DATES
// ========================================

function getLocalDateString(date) {

    const year = date.getFullYear();

    const month = String(date.getMonth() + 1).padStart(2, "0");

    const day = String(date.getDate()).padStart(2, "0");

    return `${year}-${month}-${day}`;
}


function initializeReportDates() {

    const today = new Date();

    const firstDay = new Date(
        today.getFullYear(),
        today.getMonth(),
        1
    );

    startDateInput.value = getLocalDateString(firstDay);

    endDateInput.value = getLocalDateString(today);
}


// ========================================
// 4. AFFICHER LES MESSAGES
// ========================================

function showReportMessage(message, type = "info") {

    reportMessage.textContent = message;

    reportMessage.className = "report-message";

    if (type === "error") {
        reportMessage.classList.add("text-danger");
    } else if (type === "success") {
        reportMessage.classList.add("text-success");
    } else {
        reportMessage.classList.add("text-muted");
    }
}


// ========================================
// 5. PROTÉGER LES TEXTES HTML
// ========================================

function escapeReportHtml(value) {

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
// 6. FORMATER LES MONTANTS
// ========================================

function formatReportAmount(amount, currency) {

    const value = Number(amount ?? 0);

    return new Intl.NumberFormat("pt-BR", {
        style: "currency",
        currency: currency
    }).format(value);
}


// ========================================
// 7. CHARGER LES COMPTES
// ========================================

async function loadReportAccounts() {

    try {

        const response = await apiGet("/accounts");

        if (!Array.isArray(response)) {
            throw new Error("Réponse invalide lors du chargement des comptes.");
        }

        // Conserver uniquement les comptes actifs.
        accounts = response.filter(account =>
            account.status === "ACTIVE"
        );

        accountFilter.innerHTML = `
            <option value="">Tous les comptes</option>
        `;

        accounts.forEach(account => {

            const option = document.createElement("option");

            option.value = account.id;

            option.textContent =
                `${account.name} (${account.currency})`;

            accountFilter.appendChild(option);
        });

    } catch (error) {

        console.error(
            "Erreur lors du chargement des comptes :",
            error
        );

        showReportMessage(
            "Impossible de charger les comptes : " + error.message,
            "error"
        );
    }
}


// ========================================
// 8. RÉCUPÉRER LES FILTRES
// ========================================

function getReportFilters() {

    const startDate = startDateInput.value;

    const endDate = endDateInput.value;

    const accountId = accountFilter.value;

    const currency = currencyFilter.value;

    if (!startDate || !endDate) {
        throw new Error("Veuillez sélectionner les deux dates.");
    }

    if (startDate > endDate) {
        throw new Error(
            "La date de début doit être antérieure à la date de fin."
        );
    }

    if (!currency) {
        throw new Error("Veuillez sélectionner une devise.");
    }

    return {
        startDate,
        endDate,
        accountId,
        currency
    };
}


// ========================================
// 9. CHARGER LE RAPPORT FINANCIER
// ========================================

async function loadFinancialReport() {

    try {

        showReportMessage(
            "Chargement des données financières..."
        );

        const filters = getReportFilters();

        const params = new URLSearchParams();

        params.append("startDate", filters.startDate);

        params.append("endDate", filters.endDate);

        if (filters.accountId) {
            params.append("accountId", filters.accountId);
        }

        // GET /api/reports/financial
        const report = await apiGet(
            `/reports/financial?${params.toString()}`
        );

        if (!report) {
            throw new Error("Le serveur a retourné un rapport vide.");
        }

        // Mettre à jour les indicateurs.
        updateReportSummary(report, filters.currency);

        // Mettre à jour les graphiques.
        updateMonthlyChart(report, filters.currency);

        updateCategoryChart(report, filters.currency);

        updateBalanceChart(report, filters.currency);

        showReportMessage(
            "Rapport chargé avec succès.",
            "success"
        );

    } catch (error) {

        console.error(
            "Erreur lors du chargement du rapport :",
            error
        );

        showReportMessage(error.message, "error");

        resetReportSummary();

        destroyReportCharts();
    }
}


// ========================================
// 10. CALCULER LES INDICATEURS
// ========================================

function updateReportSummary(report, currency) {

    const totals = Array.isArray(report.totals)
        ? report.totals
        : [];

    let income = 0;

    let expenses = 0;

    totals.forEach(item => {

        if (item.currency !== currency) {
            return;
        }

        const amount = Number(item.totalAmount ?? 0);

        if (item.type === "INCOME") {
            income += amount;
        }

        if (item.type === "EXPENSE") {
            expenses += amount;
        }
    });

    const net = income - expenses;

    reportIncome.textContent =
        formatReportAmount(income, currency);

    reportExpenses.textContent =
        formatReportAmount(expenses, currency);

    reportNet.textContent =
        formatReportAmount(net, currency);
}


// ========================================
// 11. RÉINITIALISER LES INDICATEURS
// ========================================

function resetReportSummary() {

    const currency = currencyFilter.value || "BRL";

    reportIncome.textContent =
        formatReportAmount(0, currency);

    reportExpenses.textContent =
        formatReportAmount(0, currency);

    reportNet.textContent =
        formatReportAmount(0, currency);
}


// ========================================
// 12. GRAPHIQUE REVENUS ET DÉPENSES
// ========================================

function updateMonthlyChart(report, currency) {

    const monthly = Array.isArray(report.monthly)
        ? report.monthly
        : [];

    const monthlyData = {};

    monthly.forEach(item => {

        if (item.currency !== currency) {
            return;
        }

        const key =
            `${item.year}-${String(item.month).padStart(2, "0")}`;

        if (!monthlyData[key]) {

            monthlyData[key] = {
                income: 0,
                expenses: 0
            };
        }

        const amount = Number(item.totalAmount ?? 0);

        if (item.type === "INCOME") {
            monthlyData[key].income += amount;
        }

        if (item.type === "EXPENSE") {
            monthlyData[key].expenses += amount;
        }
    });

    const labels = Object.keys(monthlyData).sort();

    const incomeData = labels.map(key =>
        monthlyData[key].income
    );

    const expensesData = labels.map(key =>
        monthlyData[key].expenses
    );

    const formattedLabels = labels.map(key => {

        const [year, month] = key.split("-");

        return new Intl.DateTimeFormat("fr-FR", {
            month: "short",
            year: "numeric"
        }).format(new Date(Number(year), Number(month) - 1, 1));
    });

    if (monthlyChart) {
        monthlyChart.destroy();
    }

    monthlyChart = new Chart(monthlyChartCanvas, {

        type: "bar",

        data: {
            labels: formattedLabels,

            datasets: [
                {
                    label: "Revenus",

                    data: incomeData,

                    backgroundColor: "#22c55e",

                    borderRadius: 6
                },
                {
                    label: "Dépenses",

                    data: expensesData,

                    backgroundColor: "#ef4444",

                    borderRadius: 6
                }
            ]
        },

        options: {
            responsive: true,

            maintainAspectRatio: false,

            plugins: {
                legend: {
                    position: "bottom"
                },

                tooltip: {
                    callbacks: {
                        label: context =>
                            `${context.dataset.label} : ${
                                formatReportAmount(
                                    context.raw,
                                    currency
                                )
                            }`
                    }
                }
            },

            scales: {
                y: {
                    beginAtZero: true,

                    ticks: {
                        callback: value =>
                            formatReportAmount(value, currency)
                    }
                }
            }
        }
    });
}


// ========================================
// 13. GRAPHIQUE DÉPENSES PAR CATÉGORIE
// ========================================

function updateCategoryChart(report, currency) {

    const categories = Array.isArray(report.categories)
        ? report.categories
        : [];

    const categoryData = {};

    categories.forEach(item => {

        if (
            item.currency !== currency ||
            item.type !== "EXPENSE"
        ) {
            return;
        }

        const categoryName =
            item.categoryName || "Sans catégorie";

        categoryData[categoryName] =
            (categoryData[categoryName] || 0) +
            Number(item.totalAmount ?? 0);
    });

    const labels = Object.keys(categoryData);

    const values = labels.map(name =>
        categoryData[name]
    );

    if (categoryChart) {
        categoryChart.destroy();
    }

    categoryChart = new Chart(categoryChartCanvas, {

        type: "doughnut",

        data: {
            labels: labels,

            datasets: [
                {
                    data: values,

                    backgroundColor: [
                        "#3b82f6",
                        "#22c55e",
                        "#f59e0b",
                        "#ef4444",
                        "#8b5cf6",
                        "#06b6d4",
                        "#ec4899",
                        "#64748b"
                    ],

                    borderWidth: 2
                }
            ]
        },

        options: {
            responsive: true,

            maintainAspectRatio: false,

            plugins: {
                legend: {
                    position: "bottom"
                },

                tooltip: {
                    callbacks: {
                        label: context =>
                            `${context.label} : ${
                                formatReportAmount(
                                    context.raw,
                                    currency
                                )
                            }`
                    }
                }
            }
        }
    });
}


// ========================================
// 14. ÉVOLUTION CUMULÉE DES FLUX NETS
// ========================================

function updateBalanceChart(report, currency) {

    const monthly = Array.isArray(report.monthly)
        ? report.monthly
        : [];

    const monthlyData = {};

    monthly.forEach(item => {

        if (item.currency !== currency) {
            return;
        }

        const key =
            `${item.year}-${String(item.month).padStart(2, "0")}`;

        if (!monthlyData[key]) {

            monthlyData[key] = {
                income: 0,
                expenses: 0
            };
        }

        const amount = Number(item.totalAmount ?? 0);

        if (item.type === "INCOME") {
            monthlyData[key].income += amount;
        }

        if (item.type === "EXPENSE") {
            monthlyData[key].expenses += amount;
        }
    });

    const labels = Object.keys(monthlyData).sort();

    let cumulativeNet = 0;

    const balanceData = labels.map(key => {

        const monthlyNet =
            monthlyData[key].income -
            monthlyData[key].expenses;

        cumulativeNet += monthlyNet;

        return cumulativeNet;
    });

    const formattedLabels = labels.map(key => {

        const [year, month] = key.split("-");

        return new Intl.DateTimeFormat("fr-FR", {
            month: "short",
            year: "numeric"
        }).format(new Date(Number(year), Number(month) - 1, 1));
    });

    if (balanceChart) {
        balanceChart.destroy();
    }

    balanceChart = new Chart(balanceChartCanvas, {

        type: "line",

        data: {
            labels: formattedLabels,

            datasets: [
                {
                    label: "Flux net cumulé",

                    data: balanceData,

                    borderColor: "#3b82f6",

                    backgroundColor: "rgba(59, 130, 246, 0.15)",

                    fill: true,

                    tension: 0.3,

                    pointRadius: 4
                }
            ]
        },

        options: {
            responsive: true,

            maintainAspectRatio: false,

            plugins: {
                legend: {
                    position: "bottom"
                },

                tooltip: {
                    callbacks: {
                        label: context =>
                            formatReportAmount(
                                context.raw,
                                currency
                            )
                    }
                }
            },

            scales: {
                y: {
                    ticks: {
                        callback: value =>
                            formatReportAmount(value, currency)
                    }
                }
            }
        }
    });
}


// ========================================
// 15. DÉTRUIRE LES GRAPHIQUES
// ========================================

function destroyReportCharts() {

    if (monthlyChart) {
        monthlyChart.destroy();
        monthlyChart = null;
    }

    if (categoryChart) {
        categoryChart.destroy();
        categoryChart = null;
    }

    if (balanceChart) {
        balanceChart.destroy();
        balanceChart = null;
    }
}


// ========================================
// 16. APPLIQUER LES FILTRES
// ========================================

applyFiltersButton.addEventListener("click", async function() {

    await loadFinancialReport();

});


// ========================================
// 17. CHANGEMENT DE COMPTE
// ========================================

accountFilter.addEventListener("change", async function() {

    const selectedAccount = accounts.find(account =>
        account.id === accountFilter.value
    );

    // Adapter automatiquement la devise au compte sélectionné.
    if (selectedAccount && selectedAccount.currency) {
        currencyFilter.value = selectedAccount.currency;
    }

    await loadFinancialReport();

});


// ========================================
// 18. CHANGEMENT DE DEVISE
// ========================================

currencyFilter.addEventListener("change", async function() {

    await loadFinancialReport();

});


// ========================================
// 19. RÉINITIALISER LES FILTRES
// ========================================

resetFiltersButton.addEventListener("click", async function() {

    initializeReportDates();

    accountFilter.value = "";

    currencyFilter.value = "BRL";

    await loadFinancialReport();

});


// ========================================
// 20. INITIALISATION
// ========================================

async function initializeReports() {

    initializeReportDates();

    currencyFilter.value = "BRL";

    await loadReportAccounts();

    await loadFinancialReport();
}

initializeReports();


// ========================================
// 21. COMPARAISON DE DEUX PÉRIODES
// ========================================

const comparisonStartDate =
    document.getElementById("comparisonStartDate");

const comparisonEndDate =
    document.getElementById("comparisonEndDate");

const secondStartDate =
    document.getElementById("secondStartDate");

const secondEndDate =
    document.getElementById("secondEndDate");

const comparePeriodsButton =
    document.getElementById("comparePeriods");

const comparisonResult =
    document.getElementById("comparisonResult");


// ========================================
// 22. RÉCUPÉRER LES DONNÉES D'UNE PÉRIODE
// ========================================

async function getPeriodReport(startDate, endDate) {

    const params = new URLSearchParams();

    params.append("startDate", startDate);
    params.append("endDate", endDate);

    if (accountFilter.value) {
        params.append("accountId", accountFilter.value);
    }

    return await apiGet(
        `/reports/financial?${params.toString()}`
    );
}


// ========================================
// 23. CALCULER LES TOTAUX D'UNE PÉRIODE
// ========================================

function calculatePeriodTotals(report, currency) {

    let income = 0;
    let expenses = 0;

    const totals = Array.isArray(report.totals)
        ? report.totals
        : [];

    totals.forEach(item => {

        if (item.currency !== currency) {
            return;
        }

        const amount = Number(item.totalAmount ?? 0);

        if (item.type === "INCOME") {
            income += amount;
        }

        if (item.type === "EXPENSE") {
            expenses += amount;
        }
    });

    return {
        income,
        expenses,
        net: income - expenses
    };
}


// ========================================
// 24. CALCULER LA VARIATION EN POURCENTAGE
// ========================================


function calculatePercentageChange(first, second) {

    if (first === 0 && second === 0) {
        return "0,00 %";
    }

    if (first === 0 && second > 0) {
        return "Nouveau";
    }

    if (first === 0 && second < 0) {
        return "Nouveau";
    }

    const percentage =
        ((second - first) / Math.abs(first)) * 100;

    return `${percentage > 0 ? "+" : ""}${percentage.toFixed(2).replace(".", ",")} %`;
}



// ========================================
// 25. AFFICHER LA COMPARAISON
// ========================================

function displayPeriodComparison(first, second, currency) {

    const rows = [
        {
            label: "Revenus",
            first: first.income,
            second: second.income
        },
        {
            label: "Dépenses",
            first: first.expenses,
            second: second.expenses
        },
        {
            label: "Solde net",
            first: first.net,
            second: second.net
        }
    ];

    comparisonResult.innerHTML = `
        <h5 class="mb-3">Résultat de la comparaison</h5>

        <div class="table-responsive">
            <table class="table">
                <thead>
                    <tr>
                        <th>Indicateur</th>
                        <th>Période 1</th>
                        <th>Période 2</th>
                        <th>Variation</th>
                    </tr>
                </thead>

                <tbody>
                    ${rows.map(row => `
                        <tr>
                            <td>${row.label}</td>

                            <td>
                                ${formatReportAmount(row.first, currency)}
                            </td>

                            <td>
                                ${formatReportAmount(row.second, currency)}
                            </td>

                            <td>
                                ${calculatePercentageChange(
        row.first,
        row.second
    )}
                            </td>
                        </tr>
                    `).join("")}
                </tbody>
            </table>
        </div>
    `;
}


// ========================================
// 26. BOUTON COMPARER LES PÉRIODES
// ========================================

comparePeriodsButton.addEventListener("click", async function() {

    const firstStart = comparisonStartDate.value;
    const firstEnd = comparisonEndDate.value;

    const secondStart = secondStartDate.value;
    const secondEnd = secondEndDate.value;

    const currency = currencyFilter.value;

    // Vérifier les dates.

    if (!firstStart || !firstEnd || !secondStart || !secondEnd) {

        comparisonResult.textContent =
            "Veuillez renseigner les quatre dates.";

        return;
    }

    if (firstStart > firstEnd || secondStart > secondEnd) {

        comparisonResult.textContent =
            "Chaque date de début doit être antérieure à sa date de fin.";

        return;
    }

    comparePeriodsButton.disabled = true;

    comparePeriodsButton.textContent = "Comparaison en cours...";

    comparisonResult.textContent =
        "Chargement des deux périodes...";

    try {

        // Charger les deux rapports.
        const [firstReport, secondReport] = await Promise.all([

            getPeriodReport(firstStart, firstEnd),

            getPeriodReport(secondStart, secondEnd)

        ]);

        // Calculer les totaux.
        const firstTotals = calculatePeriodTotals(
            firstReport,
            currency
        );

        const secondTotals = calculatePeriodTotals(
            secondReport,
            currency
        );

        // Afficher le résultat.
        displayPeriodComparison(
            firstTotals,
            secondTotals,
            currency
        );

    } catch (error) {

        console.error(
            "Erreur lors de la comparaison :",
            error
        );

        comparisonResult.textContent =
            "Impossible de comparer les périodes : " + error.message;

    } finally {

        comparePeriodsButton.disabled = false;

        comparePeriodsButton.textContent =
            "Comparer les périodes";
    }
});

