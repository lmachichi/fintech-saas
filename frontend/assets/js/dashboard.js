
// ========================================
// DASHBOARD - GESTION FINANCIÈRE
// ========================================


// ========================================
// 1. DEVISES PRISES EN CHARGE
// ========================================

const SUPPORTED_CURRENCIES = ["BRL", "EUR", "USD"];

let dashboardAccounts = [];
let dashboardTransactions = [];

let financialChart = null;


// ========================================
// 2. FORMATER UN MONTANT
// ========================================

function formatCurrency(amount, currency) {

    return new Intl.NumberFormat("fr-FR", {
        style: "currency",
        currency: currency
    }).format(amount);

}


// ========================================
// 3. CONVERTIR UN MONTANT EN CENTIMES
// ========================================

function toCents(amount) {

    return Math.round(Number(amount) * 100);

}


// ========================================
// 4. INITIALISER LES SOLDES
// ========================================

function initializeBalances() {

    return {
        BRL: 0,
        EUR: 0,
        USD: 0
    };

}


// ========================================
// 5. CALCULER LES SOLDES DES COMPTES
// ========================================

function calculateBalances(accounts) {

    const balances = initializeBalances();

    accounts.forEach(account => {

        if (account.status !== "ACTIVE") {
            return;
        }

        const currency = account.currency;

        if (SUPPORTED_CURRENCIES.includes(currency)) {

            balances[currency] += toCents(account.currentBalance);

        }

    });

    return balances;

}


// ========================================
// 6. AFFICHER LE SOLDE BRL
// ========================================

function displayBalances(balances) {

    const element = document.getElementById("balanceBRL");

    if (!element) {
        return;
    }

    element.textContent = formatCurrency(
        balances.BRL / 100,
        "BRL"
    );

}


// ========================================
// 7. INITIALISER LES DONNÉES FINANCIÈRES
// ========================================

function initializeMonthlyFinancials() {

    return {
        BRL: {
            income: 0,
            expenses: 0,
            savings: 0
        },

        EUR: {
            income: 0,
            expenses: 0,
            savings: 0
        },

        USD: {
            income: 0,
            expenses: 0,
            savings: 0
        }
    };

}


// ========================================
// 8. CALCULER LES REVENUS ET DÉPENSES
// ========================================

function calculateMonthlyFinancials(accounts, transactions) {

    const financials = initializeMonthlyFinancials();

    const now = new Date();

    const currentMonth =
        `${now.getFullYear()}-${String(now.getMonth() + 1).padStart(2, "0")}`;

    const accountsMap = new Map();

    accounts.forEach(account => {

        if (account.status !== "ACTIVE") {
            return;
        }

        accountsMap.set(account.id, account.currency);

    });

    transactions.forEach(transaction => {

        if (!transaction.transactionDate) {
            return;
        }

        if (transaction.transactionDate.slice(0, 7) !== currentMonth) {
            return;
        }

        const currency = accountsMap.get(transaction.accountId);

        if (!SUPPORTED_CURRENCIES.includes(currency)) {
            return;
        }

        const amount = toCents(transaction.amount);

        if (transaction.type === "INCOME") {

            financials[currency].income += amount;

        } else if (transaction.type === "EXPENSE") {

            financials[currency].expenses += amount;

        }

    });

    SUPPORTED_CURRENCIES.forEach(currency => {

        financials[currency].savings =
            financials[currency].income -
            financials[currency].expenses;

    });

    return financials;

}


// ========================================
// 9. AFFICHER LES DONNÉES FINANCIÈRES BRL
// ========================================

function displayMonthlyFinancials(financials) {

    // Revenus BRL.
    const incomeElement = document.getElementById("incomeBRL");

    if (incomeElement) {

        incomeElement.textContent = formatCurrency(
            financials.BRL.income / 100,
            "BRL"
        );

    }

    // Dépenses BRL.
    const expenseElement = document.getElementById("expenseBRL");

    if (expenseElement) {

        expenseElement.textContent = formatCurrency(
            financials.BRL.expenses / 100,
            "BRL"
        );

    }

    // Épargne nette BRL.
    const savingsElement = document.getElementById("savingsBRL");

    if (savingsElement) {

        savingsElement.textContent = formatCurrency(
            financials.BRL.savings / 100,
            "BRL"
        );

    }

}


// ========================================
// 10. PRÉPARER LES SIX OU DOUZE DERNIERS MOIS
// ========================================

function getLastMonths(period) {

    const months = [];

    const now = new Date();

    const numberOfMonths = Number(period) === 12 ? 12 : 6;

    for (let i = numberOfMonths - 1; i >= 0; i--) {

        const date = new Date(
            now.getFullYear(),
            now.getMonth() - i,
            1
        );

        const year = date.getFullYear();

        const month = date.getMonth();

        const key =
            `${year}-${String(month + 1).padStart(2, "0")}`;

        const label = date.toLocaleDateString("fr-FR", {
            month: "short",
            year: "numeric"
        });

        months.push({
            key: key,
            label: label,
            income: 0,
            expenses: 0
        });

    }

    return months;

}


// ========================================
// 11. CALCULER LES DONNÉES DU GRAPHIQUE
// ========================================

function calculateChartData(accounts, transactions, period) {

    const months = getLastMonths(period);

    const monthsMap = new Map();

    months.forEach(month => {
        monthsMap.set(month.key, month);
    });

    const accountsMap = new Map();

    accounts.forEach(account => {

        if (account.status !== "ACTIVE") {
            return;
        }

        accountsMap.set(account.id, account.currency);

    });

    transactions.forEach(transaction => {

        if (!transaction.transactionDate) {
            return;
        }

        const currency = accountsMap.get(transaction.accountId);

        // Graphique BRL uniquement.
        if (currency !== "BRL") {
            return;
        }

        const monthKey = transaction.transactionDate.slice(0, 7);

        const month = monthsMap.get(monthKey);

        if (!month) {
            return;
        }

        const amount = toCents(transaction.amount);

        if (transaction.type === "INCOME") {

            month.income += amount;

        } else if (transaction.type === "EXPENSE") {

            month.expenses += amount;

        }

    });

    return {

        labels: months.map(month => month.label),

        incomes: months.map(month => month.income / 100),

        expenses: months.map(month => month.expenses / 100)

    };

}


// ========================================
// 12. AFFICHER LE GRAPHIQUE FINANCIER
// ========================================

function displayFinancialChart(chartData) {

    const canvas = document.getElementById("incomeExpenseChart");

    if (!canvas) {

        console.error("Canvas incomeExpenseChart introuvable.");

        return;

    }

    if (typeof Chart === "undefined") {

        console.error("Chart.js n'est pas chargé.");

        return;

    }

    if (financialChart !== null) {

        financialChart.destroy();

    }

    financialChart = new Chart(canvas, {

        type: "line",

        data: {

            labels: chartData.labels,

            datasets: [

                {
                    label: "Revenus (BRL)",
                    data: chartData.incomes,

                    borderColor: "#16a34a",
                    backgroundColor: "rgba(22, 163, 74, 0.10)",

                    borderWidth: 3,
                    tension: 0.35,
                    fill: true,

                    pointRadius: 4,
                    pointHoverRadius: 6
                },

                {
                    label: "Dépenses (BRL)",
                    data: chartData.expenses,

                    borderColor: "#dc2626",
                    backgroundColor: "rgba(220, 38, 38, 0.10)",

                    borderWidth: 3,
                    tension: 0.35,
                    fill: true,

                    pointRadius: 4,
                    pointHoverRadius: 6
                }

            ]

        },

        options: {

            responsive: true,

            maintainAspectRatio: false,

            interaction: {
                intersect: false,
                mode: "index"
            },

            plugins: {

                legend: {
                    display: true,
                    position: "top"
                },

                tooltip: {

                    callbacks: {

                        label: function (context) {

                            return context.dataset.label + " : " +
                                formatCurrency(context.parsed.y, "BRL");

                        }

                    }

                }

            },

            scales: {

                y: {

                    beginAtZero: true,

                    ticks: {

                        callback: function (value) {

                            return new Intl.NumberFormat("fr-FR", {
                                style: "currency",
                                currency: "BRL",
                                maximumFractionDigits: 0
                            }).format(value);

                        }

                    }

                }

            }

        }

    });

    console.log("Graphique financier créé avec succès.");

}


// ========================================
// 13. ACTUALISER LE GRAPHIQUE
// ========================================

function updateFinancialChart() {

    const chartPeriod = document.getElementById("chartPeriod");

    if (!chartPeriod) {
        console.error("Sélecteur chartPeriod introuvable.");
        return;
    }

    const period = Number(chartPeriod.value);

    if (![6, 12].includes(period)) {

        console.error("Période du graphique invalide :", period);

        return;

    }

    const chartData = calculateChartData(
        dashboardAccounts,
        dashboardTransactions,
        period
    );

    console.log("Données du graphique BRL :", chartData);

    displayFinancialChart(chartData);

}


// ========================================
// 14. AFFICHER LES TRANSACTIONS RÉCENTES
// ========================================

function displayRecentTransactions(accounts, transactions) {

    const tableBody = document.getElementById("recentTransactionsTable");

    if (!tableBody) {

        console.error("Tableau recentTransactionsTable introuvable.");

        return;

    }

    tableBody.innerHTML = "";

    if (!transactions || transactions.length === 0) {

        const row = document.createElement("tr");

        const cell = document.createElement("td");

        cell.colSpan = 5;

        cell.textContent = "Aucune transaction disponible.";

        cell.className = "text-center";

        row.appendChild(cell);

        tableBody.appendChild(row);

        return;

    }

    // Associer les comptes à leurs identifiants.
    const accountsMap = new Map();

    accounts.forEach(account => {

        accountsMap.set(account.id, account);

    });

    // Trier les transactions de la plus récente à la plus ancienne.
    const recentTransactions = [...transactions]
        .sort((a, b) => {

            const dateA = a.transactionDate || "";

            const dateB = b.transactionDate || "";

            if (dateA !== dateB) {
                return dateB.localeCompare(dateA);
            }

            return (b.createdAt || "").localeCompare(a.createdAt || "");

        })
        .slice(0, 100);

    recentTransactions.forEach(transaction => {

        const row = document.createElement("tr");

        const account = accountsMap.get(transaction.accountId);

        // Formater la date.
        let formattedDate = "-";

        if (transaction.transactionDate) {

            const [year, month, day] =
                transaction.transactionDate.slice(0, 10).split("-");

            formattedDate = `${day}/${month}/${year}`;

        }

        const accountName = account
            ? account.name
            : "Compte inconnu";

        const currency = account
            ? account.currency
            : "BRL";

        const amount = Number(transaction.amount);

        const isIncome = transaction.type === "INCOME";

        const isExpense = transaction.type === "EXPENSE";

        let formattedAmount = "-";

        if (Number.isFinite(amount)) {

            const sign = isIncome ? "+" : isExpense ? "−" : "";

            formattedAmount =
                sign + formatCurrency(Math.abs(amount), currency);

        }

        // Créer les cellules.
        const dateCell = document.createElement("td");

        const descriptionCell = document.createElement("td");

        const categoryCell = document.createElement("td");

        const accountCell = document.createElement("td");

        const amountCell = document.createElement("td");

        dateCell.textContent = formattedDate;

        descriptionCell.textContent =
            transaction.description || "-";

        categoryCell.textContent =
            transaction.categoryName || "-";

        accountCell.textContent = accountName;

        amountCell.textContent = formattedAmount;

        if (isIncome) {

            amountCell.classList.add("text-success");

        } else if (isExpense) {

            amountCell.classList.add("text-danger");

        }

        amountCell.classList.add("fw-semibold");

        row.appendChild(dateCell);

        row.appendChild(descriptionCell);

        row.appendChild(categoryCell);

        row.appendChild(accountCell);

        row.appendChild(amountCell);

        tableBody.appendChild(row);

    });

    console.log(
        "Transactions récentes affichées :",
        recentTransactions
    );

}


// ========================================
// 15. ÉCOUTER LE CHANGEMENT DE PÉRIODE
// ========================================

const chartPeriodElement = document.getElementById("chartPeriod");

if (chartPeriodElement) {

    chartPeriodElement.addEventListener("change", function () {

        updateFinancialChart();

    });

}


// ========================================
// 16. CHARGER LES DONNÉES DU DASHBOARD
// ========================================

async function loadDashboardData() {

    try {

        const [accounts, transactions] = await Promise.all([

            apiGet("/accounts"),

            apiGet("/transactions")

        ]);

        console.log("Comptes récupérés :", accounts);

        console.log("Transactions récupérées :", transactions);

        // Conserver les données.
        dashboardAccounts = accounts;

        dashboardTransactions = transactions;

        // Calculer les soldes.
        const balances = calculateBalances(accounts);

        console.log("Soldes calculés :", balances);

        displayBalances(balances);

        // Calculer les revenus et dépenses.
        const financials = calculateMonthlyFinancials(
            accounts,
            transactions
        );

        console.log("Données financières :", financials);

        displayMonthlyFinancials(financials);

        // Actualiser le graphique.
        updateFinancialChart();

        // Afficher les transactions récentes.
        displayRecentTransactions(accounts, transactions);

    } catch (error) {

        console.error(
            "Erreur lors du chargement du dashboard :",
            error.message
        );

    }

}


// ========================================
// 17. INITIALISER LE DASHBOARD
// ========================================

loadDashboardData();


// ========================================
// FINTECH - FIN DU DASHBOARD
// ========================================
