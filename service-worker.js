
const CACHE_NAME = "cash-flow-v1";

const STATIC_ASSETS = [
    "./",
    "./login.html",
    "./assets/css/style.css",
    "./assets/css/login.css",
    "./assets/js/api.js",
    "./assets/js/auth.js",
    "./assets/js/app.js",
    "./assets/icons/icon-192.png",
    "./assets/icons/icon-512.png"
];

// Installation du Service Worker
self.addEventListener("install", event => {
    event.waitUntil(
        caches.open(CACHE_NAME).then(cache => {
            return cache.addAll(STATIC_ASSETS);
        })
    );

    self.skipWaiting();
});

// Activation
self.addEventListener("activate", event => {
    event.waitUntil(
        caches.keys().then(keys => {
            return Promise.all(
                keys
                    .filter(key => key !== CACHE_NAME)
                    .map(key => caches.delete(key))
            );
        })
    );

    self.clients.claim();
});

// Gestion des requêtes
self.addEventListener("fetch", event => {
    const request = event.request;
    const url = new URL(request.url);

    // Ne jamais intercepter les API ni les requêtes externes.
    if (
        request.method !== "GET" ||
        url.origin !== self.location.origin ||
        url.pathname.includes("/api/")
    ) {
        return;
    }

    // Cache uniquement les ressources statiques.
    if (
        request.destination === "style" ||
        request.destination === "script" ||
        request.destination === "image" ||
        request.destination === "font"
    ) {
        event.respondWith(
            caches.match(request).then(cached => {
                return cached || fetch(request);
            })
        );
    }
});
