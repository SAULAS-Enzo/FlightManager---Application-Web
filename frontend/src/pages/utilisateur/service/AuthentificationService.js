/**
 * Lit et désérialise la réponse JSON d'un appel HTTP et lève une erreur explicite
 * si le code de statut HTTP n'est pas dans la plage 2xx.
 *
 * @param {Response} response - La réponse brute renvoyée par l'API Fetch.
 * @returns {Promise<Object>} Les données JSON désérialisées.
 * @throws {Error} Si la réponse HTTP indique une erreur métier ou serveur.
 */
async function readResponse(response) {
    const body = await response.json();

    if (!response.ok) {
        throw new Error(body.message || 'Une erreur est survenue.');
    }

    return body;
}

/**
 * Nettoie les métadonnées non sensibles de l'utilisateur stockées dans le `localStorage`
 * (le cookie d'authentification `JSESSIONID` étant `HttpOnly`, il est géré par le navigateur).
 */
export function nettoyerStockageLocal() {
    localStorage.removeItem('token');
    localStorage.removeItem('userId');
    localStorage.removeItem('pseudo');
}

/**
 * Vérifie de manière synchrone si les métadonnées d'affichage (`userId` et `pseudo`)
 * sont présentes localement pour l'initialisation rapide de l'interface.
 *
 * @returns {boolean} `true` si un utilisateur est mémorisé localement, `false` sinon.
 */
export function estSessionValide() {
    localStorage.removeItem('token');
    return Boolean(localStorage.getItem('userId') && localStorage.getItem('pseudo'));
}

/**
 * Interroge le backend (`GET /req/me`) en joignant le cookie `HttpOnly` `JSESSIONID`
 * (`credentials: 'include'`) afin de vérifier si la session HTTP côté serveur Tomcat
 * est toujours active et valide.
 *
 * @returns {Promise<Object|null>} Les informations de l'utilisateur connecté, ou `null` si la session a expiré.
 */
export async function verifierSessionServeur() {
    try {
        const response = await fetch('/req/me', {
            method: 'GET',
            credentials: 'include',
            headers: { 'Accept': 'application/json' }
        });

        if (!response.ok) {
            nettoyerStockageLocal();
            return null;
        }

        const data = await response.json();
        if (data.id != null) {
            localStorage.setItem('userId', data.id);
        }
        if (data.nomUtilisateur) {
            localStorage.setItem('pseudo', data.nomUtilisateur);
        }
        return data;
    } catch {
        return null;
    }
}

/**
 * Ferme la session HTTP côté serveur (`POST /req/deconnexion`), demande la suppression
 * du cookie `JSESSIONID` par le navigateur et purge les métadonnées du `localStorage`.
 *
 * @returns {Promise<void>}
 */
export async function deconnecterUtilisateur() {
    try {
        await fetch('/req/deconnexion', {
            method: 'POST',
            credentials: 'include'
        });
    } finally {
        nettoyerStockageLocal();
    }
}

/**
 * Envoie une demande de création de compte utilisateur au backend (`POST /req/inscription`).
 *
 * @param {Object} parametres - Les informations du compte à créer.
 * @param {string} parametres.nomUtilisateur - Le pseudonyme choisi.
 * @param {string} parametres.adresseMail - L'adresse e-mail de l'utilisateur.
 * @param {string} parametres.motDePasse - Le mot de passe en clair (haché en BCrypt côté serveur).
 * @returns {Promise<Object>} Le résumé JSON du compte créé.
 */
export async function inscrireUtilisateur({ nomUtilisateur, adresseMail, motDePasse }) {
    const response = await fetch('/req/inscription', {
        method: 'POST',
        credentials: 'include',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ nomUtilisateur, adresseMail, motDePasse })
    });

    return readResponse(response);
}

/**
 * Authentifie l'utilisateur auprès du backend (`POST /req/connexion`) avec `credentials: 'include'`
 * pour que le navigateur enregistre le cookie de session `JSESSIONID` reçu dans `Set-Cookie`.
 *
 * @param {Object} identifiants - Les identifiants de connexion.
 * @param {string} identifiants.nomUtilisateur - Le nom d'utilisateur.
 * @param {string} identifiants.motDePasse - Le mot de passe associé.
 * @returns {Promise<Object>} Les métadonnées de connexion (`id`, `nomUtilisateur`, `message`).
 */
export async function connecterUtilisateur({ nomUtilisateur, motDePasse }) {
    const response = await fetch('/req/connexion', {
        method: 'POST',
        credentials: 'include',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ nomUtilisateur, motDePasse })
    });

    const data = await readResponse(response);
    nettoyerStockageLocal();
    if (data.id != null) {
        localStorage.setItem('userId', data.id);
    }
    localStorage.setItem('pseudo', data.nomUtilisateur);
    return data;
}
