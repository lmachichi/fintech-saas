// ========================================
// CONFIGURATION DE L'API
// ========================================

/**
 * Détection automatique de l'environnement.
 * Local      : Backend Spring Boot sur localhost:8080
 * Production : Backend Spring Boot sur Render
 */
const API_BASE_URL =
    window.location.hostname === "localhost" ||
    window.location.hostname === "127.0.0.1"
        ? "https://saas-ekc6.onrender.com/api"
        : "https://fintech-api-l2bh.onrender.com/api";




// okAdresse de base du backend Spring Boot
//const API_BASE_URL = "https://fintech-api-l2bh.onrender.com/api";

// Adresse de base du backend Spring Boot
//const API_BASE_URL = "http://192.168.15.5:8080/api";

// ========================================
// FONCTION PRINCIPALE DE COMMUNICATION
// ========================================

async function apiRequest(endpoint, options = {}) {

    const response = await fetch(`${API_BASE_URL}${endpoint}`, {
        ...options,
        headers: {
            "Content-Type": "application/json",

            ...(localStorage.getItem("token") && {
                "Authorization": `Bearer ${localStorage.getItem("token")}`
            }),

            ...options.headers
        }
    });

    if (!response.ok) {

        let errorMessage = `Erreur HTTP : ${response.status}`;

        try {
            const errorData = await response.json();

            errorMessage = errorData.message || errorData.error || errorMessage;

        } catch (error) {
            console.error("Impossible de lire le message d'erreur.");
        }

        throw new Error(errorMessage);
    }

// Gérer les réponses sans contenu (HTTP 204)
    if (response.status === 204) {
        return null;
    }

    const responseText = await response.text();

    if (!responseText) {
        return null;
    }

    return JSON.parse(responseText);
}

// ========================================
// MÉTHODES HTTP
// ========================================

// Récupérer des données
async function apiGet(endpoint) {
    return await apiRequest(endpoint, {
        method: "GET"
    });
}

// Créer une ressource
async function apiPost(endpoint, data) {
    return await apiRequest(endpoint, {
        method: "POST",
        body: JSON.stringify(data)
    });
}

// Modifier une ressource
async function apiPut(endpoint, data) {
    return await apiRequest(endpoint, {
        method: "PUT",
        body: JSON.stringify(data)
    });
}

// Supprimer une ressource
async function apiDelete(endpoint) {
    return await apiRequest(endpoint, {
        method: "DELETE"
    });
}