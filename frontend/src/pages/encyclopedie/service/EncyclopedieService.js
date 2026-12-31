/**
 * Désérialise la réponse JSON d'un appel à l'API Encyclopédie et lève une erreur explicite
 * si le code HTTP n'indique pas un succès.
 *
 * @param {Response} response - L'objet réponse Fetch.
 * @returns {Promise<any>} Les données JSON désérialisées.
 * @throws {Error} Si la requête a échoué côté serveur.
 */
async function lireReponse(response) {
    const body = await response.json().catch(() => ({}));

    if (!response.ok) {
        throw new Error(body.message || 'Impossible de charger les données de la fiche.');
    }

    return body;
}

/**
 * Récupère une fiche encyclopédique précise à partir de son identifiant (`GET /api/encyclopedie/fiches/{id}`).
 *
 * @param {number|string} id - L'identifiant unique de la fiche (ex. `1`).
 * @returns {Promise<Object>} L'objet fiche contenant `idFiche`, `titre`, `description`, `cheminPDF`, `dateAjout`, `auteur`.
 */
export async function getFicheById(id) {
    const response = await fetch(`/api/encyclopedie/fiches/${id}`, {
        method: 'GET',
        credentials: 'include',
        headers: { 'Accept': 'application/json' }
    });

    return lireReponse(response);
}

/**
 * Récupère la liste de toutes les fiches publiques de l'encyclopédie (`GET /api/encyclopedie/fiches`).
 *
 * @returns {Promise<Array<Object>>} La liste des fiches publiques.
 */
export async function getFichesPubliques() {
    const response = await fetch('/api/encyclopedie/fiches', {
        method: 'GET',
        credentials: 'include',
        headers: { 'Accept': 'application/json' }
    });

    return lireReponse(response);
}
