import { nettoyerStockageLocal } from './AuthentificationService';

/**
 * Analyse la réponse HTTP d'un endpoint protégé par session :
 * si le serveur répond `401` ou `403` (session expirée ou absente), purge le stockage local
 * et lève une erreur marquée `sessionExpiree = true` pour déclencher la redirection vers `/connexion`.
 *
 * @param {Response} response - L'objet réponse Fetch.
 * @returns {Promise<Object>} Le corps JSON désérialisé en cas de succès.
 * @throws {Error} Une erreur enrichie si la session est invalide ou si la requête échoue.
 */
async function readResponse(response) {
    if (response.status === 401 || response.status === 403) {
        nettoyerStockageLocal();
        const erreurAuth = new Error('Votre session a expiré, veuillez vous reconnecter.');
        erreurAuth.sessionExpiree = true;
        throw erreurAuth;
    }

    const body = await response.json();

    if (!response.ok) {
        throw new Error(body.message || 'Une erreur est survenue.');
    }

    return body;
}

/**
 * Récupère les informations détaillées du profil d'un utilisateur (`GET /api/utilisateur/{id}`)
 * en transmettant automatiquement le cookie de session `JSESSIONID` via `credentials: 'include'`.
 *
 * @param {number|string} id - L'identifiant unique de l'utilisateur à consulter.
 * @returns {Promise<Object>} Les données du profil (`id`, `nomUtilisateur`, `adresseMail`, `dateCreationCompte`).
 * @throws {Error} Si aucun utilisateur ne correspond (`204`) ou si la session n'est plus authentifiée (`401`).
 */
export async function getUserDetails(id) {
    const response = await fetch(`/api/utilisateur/${id}`, {
        method: 'GET',
        credentials: 'include',
        headers: {
            'Accept': 'application/json'
        }
    });

    if (response.status === 204) {
        throw new Error('Aucun utilisateur trouvé.');
    }

    return readResponse(response);
}
