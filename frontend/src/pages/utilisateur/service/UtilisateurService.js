import { deconnecterUtilisateur } from './AuthentificationService';

async function readResponse(response) {
    if (response.status === 401 || response.status === 403) {
        deconnecterUtilisateur();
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

export async function getUserDetails(id) {
    const token = localStorage.getItem('token');

    const response = await fetch(`/api/utilisateur/${id}`, {
        method: 'GET',
        headers: {
            'Accept': 'application/json',
            'Authorization': `Bearer ${token}`
        }
    });

    if (response.status === 204) {
        throw new Error('Aucun utilisateur trouvé.');
    }

    return readResponse(response);
}
