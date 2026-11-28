
const CACHE_NAME = "cash-flow-v2";

// Pages HTML et ressources statiques nécessaires à l'application.
const STATIC_ASSETS = [
    // Pages principales
    "./",
    "./index.html",
    "./login.html",

    // Pages de l'application
    "./pages/accounts.html",
    "./pages/budgets.html",
    "./pages/categories.html",
    "./pages/dashboard.html",
    "./pages/reports.html",
    "./pages/transactions.html",

    // Manifest
    "./manifest.json",

    // CSS
    "./assets/css/style.css",
    "./assets/css/login.css",
    "./assets/css/accounts.css",
    "./assets/css/budgets.css",
    "./assets/css/categories.css",
    "./assets/css/dashboard.css",
    "./assets/css/reports.css",
    "./assets/css/transactions.css",

    // JavaScript
    "./assets/js/api.js",
    "./assets/js/auth.js",
    "./assets/js/app.js",
    "./assets/js/accounts.js",
    "./assets/js/budgets.js",
    "./assets/js/categories.js",
    "./assets/js/dashboard.js",
    "./assets/js/reports.js",
    "./assets/js/transactions.js",

    // Icônes
    "./assets/icons/icon-192.png",
    "./assets/icons/icon-512.png",

    // Bootstrap
    "./assets/vendor/bootstrap/css/bootstrap.min.css",
    "./assets/vendor/bootstrap/js/bootstrap.bundle.min.js",

    // Bootstrap Icons
    "./assets/vendor/bootstrap-icons/font/bootstrap-icons.min.css",
    "./assets/vendor/bootstrap-icons/font/fonts/bootstrap-icons.woff",
    "./assets/vendor/bootstrap-icons/font/fonts/bootstrap-icons.woff2",

    // Chart.js
    "./assets/vendor/chart.js/chart.umd.js",

    // Inter
    "./assets/vendor/fonts/inter/inter.css",
    "./assets/vendor/fonts/inter/inter/inter-latin-400-normal.woff2",
    "./assets/vendor/fonts/inter/inter/inter-latin-500-normal.woff2",
    "./assets/vendor/fonts/inter/inter/inter-latin-600-normal.woff2",
    "./assets/vendor/fonts/inter/inter/inter-latin-700-normal.woff2",
    "./assets/vendor/fonts/inter/inter/inter-latin-ext-400-normal.woff2",
    "./assets/vendor/fonts/inter/inter/inter-latin-ext-500-normal.woff2",
    "./assets/vendor/fonts/inter/inter/inter-latin-ext-600-normal.woff2",
    "./assets/vendor/fonts/inter/inter/inter-latin-ext-700-normal.woff2"
];

// INSTALLATION
self.addEventListener("install", event => {
    event.waitUntil(
        caches.open(CACHE_NAME)
            .then(cache => cache.addAll(STATIC_ASSETS))
            .then(() => self.skipWaiting())
    );
});

// ACTIVATION
self.addEventListener("activate", event => {
    event.waitUntil(
        caches.keys()
            .then(keys => Promise.all(
                keys
                    .filter(key =>
                        key.startsWith("cash-flow-") &&
                        key !== CACHE_NAME
                    )
                    .map(key => caches.delete(key))
            ))
            .then(() => self.clients.claim())
    );
});

// INTERCEPTION DES REQUÊTES
self.addEventListener("fetch", event => {
    const request = event.request;
    const url = new URL(request.url);

    // Ne traiter que les requêtes GET du même domaine.
    if (
        request.method !== "GET" ||
        url.origin !== self.location.origin
    ) {
        return;
    }

    // Ne jamais mettre en cache les API ou les données financières.
    if (url.pathname.includes("/api/")) {
        return;
    }

    // Navigation HTML : réseau prioritaire, cache en secours.
    if (request.mode === "navigate") {
        event.respondWith(
            fetch(request).catch(async () => {
                const cachedPage = await caches.match(request);

                if (cachedPage) {
                    return cachedPage;
                }

                return await caches.match("./index.html");
            })
        );

        return;
    }

    // Ressources statiques : cache prioritaire.
    if (
        request.destination === "style" ||
        request.destination === "script" ||
        request.destination === "image" ||
        request.destination === "font"
    ) {
        event.respondWith(
            caches.match(request, { ignoreSearch: true })
                .then(cached => {
                    if (cached) {
                        return cached;
                    }

                    return fetch(request);
                })
        );
    }
});
